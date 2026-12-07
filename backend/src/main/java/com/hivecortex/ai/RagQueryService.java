package com.hivecortex.ai;

import com.hivecortex.ai.EmbeddingService.RetrievedChunk;
import com.hivecortex.dto.RagQueryResponse;
import com.hivecortex.dto.RagQueryResponse.SourceCitation;
import com.hivecortex.entity.*;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Retrieval-Augmented Generation (RAG) service for Project Brain Q&A.
 * Prompt 036: Strictly grounded answering with citations and honest decline when ungrounded.
 */
@Service
public class RagQueryService {

    private static final Logger log = LoggerFactory.getLogger(RagQueryService.class);
    private static final int DEFAULT_TOP_K = 5;
    private static final double MIN_SIMILARITY_THRESHOLD = 0.25;

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final UserRepository userRepository;
    private final GeminiClient geminiClient;
    private final StructuredOutputService structuredOutputService;
    private final EmbeddingService embeddingService;

    public static class AiRagAnswerPayload {
        private boolean sufficientContext;
        private String answer;
        private List<Integer> citedSourceIndices;

        public boolean isSufficientContext() {
            return sufficientContext;
        }

        public void setSufficientContext(boolean sufficientContext) {
            this.sufficientContext = sufficientContext;
        }

        public String getAnswer() {
            return answer;
        }

        public void setAnswer(String answer) {
            this.answer = answer;
        }

        public List<Integer> getCitedSourceIndices() {
            return citedSourceIndices;
        }

        public void setCitedSourceIndices(List<Integer> citedSourceIndices) {
            this.citedSourceIndices = citedSourceIndices;
        }
    }

    public RagQueryService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            DocumentRepository documentRepository,
            DocumentChunkRepository documentChunkRepository,
            UserRepository userRepository,
            GeminiClient geminiClient,
            StructuredOutputService structuredOutputService,
            EmbeddingService embeddingService
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.documentRepository = documentRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.userRepository = userRepository;
        this.geminiClient = geminiClient;
        this.structuredOutputService = structuredOutputService;
        this.embeddingService = embeddingService;
    }

    @Transactional(readOnly = true)
    public RagQueryResponse queryProjectBrain(UUID projectId, String question, Integer requestedTopK, String userEmail) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        validateQueryPermission(projectId, currentUser);

        List<Document> projectDocs = documentRepository.findByProjectIdOrderByUploadedAtDesc(projectId);
        boolean hasExtractedDocs = projectDocs.stream()
                .anyMatch(d -> d.getProcessingStatus() == DocumentProcessingStatus.EXTRACTED);

        if (projectDocs.isEmpty() || !hasExtractedDocs) {
            return new RagQueryResponse(
                    projectId,
                    question,
                    "There are no processed documents to search in this project. Upload PDF, TXT, or Markdown documents first.",
                    false,
                    geminiClient.isConfigured(),
                    Collections.emptyList()
            );
        }

        if (!geminiClient.isConfigured()) {
            return new RagQueryResponse(
                    projectId,
                    question,
                    "AI service is currently unavailable (GEMINI_API_KEY is not configured), so semantic retrieval cannot be performed.",
                    false,
                    false,
                    Collections.emptyList()
            );
        }

        int topK = (requestedTopK != null && requestedTopK > 0 && requestedTopK <= 15)
                ? requestedTopK
                : DEFAULT_TOP_K;

        List<Double> queryVector = geminiClient.embedText(question, "RETRIEVAL_QUERY");
        List<RetrievedChunk> candidates = embeddingService.findSimilarChunks(projectId, queryVector, topK);

        List<RetrievedChunk> relevant = candidates.stream()
                .filter(c -> c.similarity() >= MIN_SIMILARITY_THRESHOLD)
                .collect(Collectors.toList());

        if (relevant.isEmpty()) {
            return new RagQueryResponse(
                    projectId,
                    question,
                    "I could not find relevant information in the uploaded project documents to answer that question.",
                    false,
                    true,
                    Collections.emptyList()
            );
        }

        AiRagAnswerPayload aiResult = generateGroundedAnswer(question, relevant);

        if (!aiResult.isSufficientContext()) {
            return new RagQueryResponse(
                    projectId,
                    question,
                    aiResult.getAnswer() != null && !aiResult.getAnswer().isBlank()
                            ? aiResult.getAnswer()
                            : "I could not find enough supporting evidence in the project documents to answer that reliably.",
                    false,
                    true,
                    Collections.emptyList()
            );
        }

        List<SourceCitation> citations = buildCitations(relevant, aiResult.getCitedSourceIndices());

        return new RagQueryResponse(
                projectId,
                question,
                aiResult.getAnswer(),
                true,
                true,
                citations
        );
    }

    private AiRagAnswerPayload generateGroundedAnswer(String question, List<RetrievedChunk> chunks) {
        String systemInstruction = """
                You are Hive-Cortex Project Brain, a strictly document-grounded assistant.
                
                STRICT GROUNDING RULES:
                1. Answer the user's question ONLY using facts explicitly stated in the numbered [Source N] excerpts below.
                2. NEVER use outside/general knowledge, assumptions, or extrapolations not supported by the excerpts.
                3. If the excerpts do NOT contain enough information to answer the question accurately, set "sufficientContext" to false and politely state that the project documents do not contain relevant information to answer the question.
                4. When "sufficientContext" is true, include the 1-based source numbers (e.g. [1, 2]) in "citedSourceIndices" and mention the source filename(s) in your answer.
                
                Return ONLY valid JSON matching:
                {
                  "sufficientContext": true,
                  "answer": "Grounded answer referencing source document(s)...",
                  "citedSourceIndices": [1]
                }
                """;

        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("Question: ").append(question).append("\n\nProject Document Excerpts:\n");
        for (int i = 0; i < chunks.size(); i++) {
            RetrievedChunk c = chunks.get(i);
            promptBuilder.append(String.format(
                    "[Source %d] File: %s (Chunk #%d, Similarity: %.2f)\n%s\n\n",
                    i + 1,
                    c.fileName(),
                    c.chunkIndex() + 1,
                    c.similarity(),
                    c.content()
            ));
        }

        return structuredOutputService.execute(
                systemInstruction,
                promptBuilder.toString(),
                AiRagAnswerPayload.class,
                res -> res.getAnswer() != null && !res.getAnswer().isBlank()
        );
    }

    private List<SourceCitation> buildCitations(List<RetrievedChunk> relevant, List<Integer> citedIndices) {
        Set<Integer> indicesToInclude = new LinkedHashSet<>();
        if (citedIndices != null && !citedIndices.isEmpty()) {
            for (Integer idx : citedIndices) {
                if (idx != null && idx >= 1 && idx <= relevant.size()) {
                    indicesToInclude.add(idx - 1);
                }
            }
        }
        if (indicesToInclude.isEmpty()) {
            // Fallback to top retrieved chunk if LLM omitted explicit index array
            indicesToInclude.add(0);
        }

        List<SourceCitation> citations = new ArrayList<>();
        for (Integer idx : indicesToInclude) {
            RetrievedChunk chunk = relevant.get(idx);
            String excerpt = chunk.content().length() > 260
                    ? chunk.content().substring(0, 260) + "..."
                    : chunk.content();
            citations.add(new SourceCitation(
                    chunk.documentId(),
                    chunk.fileName(),
                    chunk.chunkId(),
                    chunk.chunkIndex(),
                    excerpt,
                    Math.round(chunk.similarity() * 1000.0) / 1000.0
            ));
        }
        return citations;
    }

    private void validateQueryPermission(UUID projectId, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }
        boolean isMember = projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId()).isPresent();
        if (!isMember) {
            throw new AccessDeniedException("User is not a member of project " + projectId);
        }
    }
}
