package com.hivecortex.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.ai.GeminiClient;
import com.hivecortex.ai.exception.AiResponseException;
import com.hivecortex.config.JwtService;
import com.hivecortex.dto.RagQueryRequest;
import com.hivecortex.entity.*;
import com.hivecortex.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "storage.documents.dir=${java.io.tmpdir}/hivecortex-brain-test-docs"
})
class ProjectBrainControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DocumentChunkRepository documentChunkRepository;

    @MockitoBean
    private GeminiClient geminiClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private User pmUser;
    private User devUser;
    private User outsiderUser;
    private Project project;
    private String pmToken;
    private String devToken;
    private String outsiderToken;

    @BeforeEach
    void setUp() {
        documentChunkRepository.deleteAll();
        documentRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm-brain@test.com", "hash", "PM Brain", Role.PROJECT_MANAGER));
        devUser = userRepository.save(new User("dev-brain@test.com", "hash", "Dev Brain", Role.DEVELOPER));
        outsiderUser = userRepository.save(new User("outsider-brain@test.com", "hash", "Outsider", Role.DEVELOPER));

        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());
        devToken = jwtService.generateToken(devUser.getEmail(), devUser.getId(), devUser.getRole());
        outsiderToken = jwtService.generateToken(outsiderUser.getEmail(), outsiderUser.getId(), outsiderUser.getRole());

        project = projectRepository.save(new Project(
                "Project Brain Alpha",
                "Testing RAG grounded answers and citations",
                ProjectStatus.ACTIVE,
                LocalDate.now(),
                LocalDate.now().plusMonths(1),
                pmUser
        ));
        projectMemberRepository.save(new ProjectMember(project, pmUser, "PROJECT_MANAGER"));
        projectMemberRepository.save(new ProjectMember(project, devUser, "DEVELOPER"));
    }

    @AfterEach
    void tearDown() throws Exception {
        documentChunkRepository.deleteAll();
        documentRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        Path dir = Path.of(System.getProperty("java.io.tmpdir"), "hivecortex-brain-test-docs");
        if (Files.exists(dir)) {
            Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (Exception ignored) {
                }
            });
        }
    }

    private List<Double> unitVectorAt(int activeIndex) {
        List<Double> vec = new ArrayList<>(Collections.nCopies(GeminiClient.EMBEDDING_DIMENSIONS, 0.0));
        vec.set(activeIndex, 1.0);
        return vec;
    }

    @Test
    @DisplayName("Empty document collection returns clear ungrounded response without hallucinating")
    void emptyDocumentsReturnsNoDocumentsMessage() throws Exception {
        when(geminiClient.isConfigured()).thenReturn(true);

        mockMvc.perform(post("/api/v1/projects/{id}/brain/query", project.getId())
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RagQueryRequest("What is the fallback port?", 5))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grounded", is(false)))
                .andExpect(jsonPath("$.citations", hasSize(0)))
                .andExpect(jsonPath("$.answer", containsString("no processed documents")));
    }

    @Test
    @DisplayName("RAG query returns grounded answer with accurate citation, and honestly declines unrelated questions")
    void groundedQueryAndHonestDecline() throws Exception {
        when(geminiClient.isConfigured()).thenReturn(true);
        List<Double> specVector = unitVectorAt(0);
        List<Double> unrelatedVector = unitVectorAt(1);

        when(geminiClient.embedBatch(anyList(), eq("RETRIEVAL_DOCUMENT")))
                .thenReturn(List.of(specVector));

        String uniqueDoc = "Project Nightingale internal runbook: The secret emergency fallback port is 9443 "
                + "and production deployment sign-off is owned exclusively by Ananya Rao.";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "nightingale-runbook.txt",
                "text/plain",
                uniqueDoc.getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/projects/{id}/documents", project.getId())
                        .file(file)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.processingStatus", is("EXTRACTED")));

        // Verify chunk was marked EMBEDDED
        List<DocumentChunk> chunks = documentChunkRepository.findByDocumentProjectIdOrderByCreatedAtAsc(project.getId());
        assertEquals(1, chunks.size());
        assertEquals("EMBEDDED", chunks.get(0).getEmbeddingStatus());

        // 1. Grounded query matching specVector
        when(geminiClient.embedText(eq("What is Nightingale's fallback port?"), eq("RETRIEVAL_QUERY")))
                .thenReturn(specVector);
        when(geminiClient.generateJson(anyString(), contains("9443")))
                .thenReturn("""
                        {
                          "sufficientContext": true,
                          "answer": "According to nightingale-runbook.txt, the emergency fallback port is 9443.",
                          "citedSourceIndices": [1]
                        }
                        """);

        mockMvc.perform(post("/api/v1/projects/{id}/brain/query", project.getId())
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RagQueryRequest("What is Nightingale's fallback port?", 5))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grounded", is(true)))
                .andExpect(jsonPath("$.answer", containsString("9443")))
                .andExpect(jsonPath("$.citations", hasSize(1)))
                .andExpect(jsonPath("$.citations[0].fileName", is("nightingale-runbook.txt")));

        // 2. Unrelated query (orthogonal vector -> similarity 0.0 < threshold)
        when(geminiClient.embedText(eq("What is the weather in Tokyo?"), eq("RETRIEVAL_QUERY")))
                .thenReturn(unrelatedVector);

        mockMvc.perform(post("/api/v1/projects/{id}/brain/query", project.getId())
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RagQueryRequest("What is the weather in Tokyo?", 5))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grounded", is(false)))
                .andExpect(jsonPath("$.citations", hasSize(0)))
                .andExpect(jsonPath("$.answer", containsString("could not find relevant information")));
    }

    @Test
    @DisplayName("Embedding failure marks chunk RETRY_PENDING and retry endpoint recovers cleanly")
    void embeddingFailureMarksRetryPendingAndRecovers() throws Exception {
        when(geminiClient.isConfigured()).thenReturn(true);
        when(geminiClient.embedBatch(anyList(), eq("RETRIEVAL_DOCUMENT")))
                .thenThrow(new AiResponseException("AI_GATEWAY_ERROR", "Temporary Gemini 429"));
        when(geminiClient.embedText(anyString(), eq("RETRIEVAL_DOCUMENT")))
                .thenThrow(new AiResponseException("AI_GATEWAY_ERROR", "Temporary Gemini 429"));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "retry-spec.txt",
                "text/plain",
                "Retry test content for pgvector embedding pipeline.".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/projects/{id}/documents", project.getId())
                        .file(file)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.processingStatus", is("EXTRACTED")));

        List<DocumentChunk> beforeRetry = documentChunkRepository.findByDocumentProjectIdOrderByCreatedAtAsc(project.getId());
        assertEquals("RETRY_PENDING", beforeRetry.get(0).getEmbeddingStatus());

        // Now Gemini recovers
        when(geminiClient.embedBatch(anyList(), eq("RETRIEVAL_DOCUMENT")))
                .thenReturn(List.of(unitVectorAt(2)));

        mockMvc.perform(post("/api/v1/projects/{id}/documents/retry-embeddings", project.getId())
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.embeddedChunksCount", is(1)));

        List<DocumentChunk> afterRetry = documentChunkRepository.findByDocumentProjectIdOrderByCreatedAtAsc(project.getId());
        assertEquals("EMBEDDED", afterRetry.get(0).getEmbeddingStatus());
    }

    @Test
    @DisplayName("Non-member cannot query Project Brain")
    void nonMemberRejected403() throws Exception {
        mockMvc.perform(post("/api/v1/projects/{id}/brain/query", project.getId())
                        .header("Authorization", "Bearer " + outsiderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RagQueryRequest("Hello?", 5))))
                .andExpect(status().isForbidden());
    }
}
