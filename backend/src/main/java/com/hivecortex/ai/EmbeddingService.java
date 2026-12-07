package com.hivecortex.ai;

import com.hivecortex.entity.DocumentChunk;
import com.hivecortex.repository.DocumentChunkRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Generates Gemini embeddings (768-d Matryoshka vectors via gemini-embedding-001)
 * and persists them into PostgreSQL pgvector (and embedding_text for portable cosine search).
 */
@Service
public class EmbeddingService {

    private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);
    private static final int BATCH_SIZE = 20;

    private final GeminiClient geminiClient;
    private final DocumentChunkRepository documentChunkRepository;
    private final JdbcTemplate jdbcTemplate;
    private volatile Boolean isPostgresCache;

    public record RetrievedChunk(
            UUID chunkId,
            UUID documentId,
            String fileName,
            int chunkIndex,
            String content,
            double similarity
    ) {
    }

    public EmbeddingService(
            GeminiClient geminiClient,
            DocumentChunkRepository documentChunkRepository,
            JdbcTemplate jdbcTemplate
    ) {
        this.geminiClient = geminiClient;
        this.documentChunkRepository = documentChunkRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Generates and stores embeddings for a list of persisted chunks.
     * Any API failure marks affected chunks as RETRY_PENDING so uploads never silently leave broken vectors.
     */
    @Transactional
    public int embedChunks(List<DocumentChunk> chunks) {
        if (chunks == null || chunks.isEmpty()) {
            return 0;
        }

        if (!geminiClient.isConfigured()) {
            log.info("Gemini API key not configured; marking {} chunk(s) as RETRY_PENDING for embeddings.", chunks.size());
            markChunksStatus(chunks, "RETRY_PENDING");
            return 0;
        }

        int embeddedCount = 0;
        for (int i = 0; i < chunks.size(); i += BATCH_SIZE) {
            List<DocumentChunk> batch = chunks.subList(i, Math.min(i + BATCH_SIZE, chunks.size()));
            List<String> texts = batch.stream().map(DocumentChunk::getContent).toList();

            try {
                List<List<Double>> vectors = geminiClient.embedBatch(texts, "RETRIEVAL_DOCUMENT");
                if (vectors.size() != batch.size()) {
                    throw new IllegalStateException("Embedding count mismatch for batch.");
                }
                for (int j = 0; j < batch.size(); j++) {
                    persistChunkVector(batch.get(j), vectors.get(j));
                    embeddedCount++;
                }
            } catch (Exception ex) {
                log.warn("Embedding batch failed ({} chunks); attempting per-chunk or marking RETRY_PENDING: {}",
                        batch.size(), ex.getMessage());
                for (DocumentChunk chunk : batch) {
                    try {
                        List<Double> singleVec = geminiClient.embedText(chunk.getContent(), "RETRIEVAL_DOCUMENT");
                        persistChunkVector(chunk, singleVec);
                        embeddedCount++;
                    } catch (Exception innerEx) {
                        log.warn("Chunk {} embedding failed, marking RETRY_PENDING: {}",
                                chunk.getId(), innerEx.getMessage());
                        chunk.setEmbeddingStatus("RETRY_PENDING");
                        documentChunkRepository.save(chunk);
                    }
                }
            }
        }
        return embeddedCount;
    }

    @Transactional
    public int retryPendingEmbeddings(UUID projectId) {
        List<DocumentChunk> pending = documentChunkRepository.findByDocumentProjectIdOrderByCreatedAtAsc(projectId)
                .stream()
                .filter(c -> !"EMBEDDED".equalsIgnoreCase(c.getEmbeddingStatus()))
                .collect(Collectors.toList());
        return embedChunks(pending);
    }

    /**
     * Performs top-k cosine similarity search across all embedded chunks in the given project.
     * Uses native PostgreSQL pgvector HNSW (<=>) when backed by PostgreSQL, or exact Java cosine
     * similarity over stored vectors in H2 test environments.
     */
    public List<RetrievedChunk> findSimilarChunks(UUID projectId, List<Double> queryVector, int topK) {
        if (queryVector == null || queryVector.size() != GeminiClient.EMBEDDING_DIMENSIONS) {
            throw new IllegalArgumentException("Query embedding must have dimension " + GeminiClient.EMBEDDING_DIMENSIONS);
        }

        String vectorLiteral = toPgVectorLiteral(queryVector);

        if (isPostgres()) {
            String sql = """
                    SELECT dc.id, dc.document_id, d.file_name, dc.chunk_index, dc.content,
                           1.0 - (dc.embedding <=> CAST(? AS vector)) AS similarity
                    FROM document_chunks dc
                    JOIN documents d ON dc.document_id = d.id
                    WHERE d.project_id = ?
                      AND dc.embedding IS NOT NULL
                    ORDER BY dc.embedding <=> CAST(? AS vector)
                    LIMIT ?
                    """;
            return jdbcTemplate.query(
                    sql,
                    (rs, rowNum) -> new RetrievedChunk(
                            UUID.fromString(rs.getString("id")),
                            UUID.fromString(rs.getString("document_id")),
                            rs.getString("file_name"),
                            rs.getInt("chunk_index"),
                            rs.getString("content"),
                            rs.getDouble("similarity")
                    ),
                    vectorLiteral,
                    projectId,
                    vectorLiteral,
                    topK
            );
        }

        // Portable cosine similarity for H2 test DB
        List<DocumentChunk> chunks = documentChunkRepository.findByDocumentProjectIdOrderByCreatedAtAsc(projectId);
        return chunks.stream()
                .filter(c -> "EMBEDDED".equalsIgnoreCase(c.getEmbeddingStatus()) && c.getEmbeddingText() != null)
                .map(c -> {
                    List<Double> vec = parseVectorLiteral(c.getEmbeddingText());
                    double sim = cosineSimilarity(queryVector, vec);
                    return new RetrievedChunk(
                            c.getId(),
                            c.getDocument().getId(),
                            c.getDocument().getFileName(),
                            c.getChunkIndex(),
                            c.getContent(),
                            sim
                    );
                })
                .sorted(Comparator.comparingDouble(RetrievedChunk::similarity).reversed())
                .limit(topK)
                .collect(Collectors.toList());
    }

    private void persistChunkVector(DocumentChunk chunk, List<Double> vector) {
        if (vector == null || vector.size() != GeminiClient.EMBEDDING_DIMENSIONS) {
            throw new IllegalArgumentException("Invalid embedding vector size");
        }
        String literal = toPgVectorLiteral(vector);
        chunk.setEmbeddingText(literal);
        chunk.setEmbeddingStatus("EMBEDDED");
        documentChunkRepository.save(chunk);

        if (isPostgres()) {
            jdbcTemplate.update(
                    "UPDATE document_chunks SET embedding = CAST(? AS vector) WHERE id = ?",
                    literal,
                    chunk.getId()
            );
        }
    }

    private void markChunksStatus(List<DocumentChunk> chunks, String status) {
        for (DocumentChunk c : chunks) {
            c.setEmbeddingStatus(status);
        }
        documentChunkRepository.saveAll(chunks);
    }

    private boolean isPostgres() {
        Boolean cached = isPostgresCache;
        if (cached != null) {
            return cached;
        }
        DataSource ds = jdbcTemplate.getDataSource();
        if (ds == null) {
            return false;
        }
        try (Connection conn = ds.getConnection()) {
            String dbName = conn.getMetaData().getDatabaseProductName();
            boolean pg = dbName != null && dbName.toLowerCase(Locale.ROOT).contains("postgresql");
            isPostgresCache = pg;
            return pg;
        } catch (Exception e) {
            return false;
        }
    }

    public static String toPgVectorLiteral(List<Double> vector) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < vector.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(vector.get(i));
        }
        sb.append(']');
        return sb.toString();
    }

    public static List<Double> parseVectorLiteral(String literal) {
        String trimmed = literal.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            trimmed = trimmed.substring(1, trimmed.length() - 1);
        }
        if (trimmed.isBlank()) {
            return Collections.emptyList();
        }
        String[] parts = trimmed.split(",");
        List<Double> values = new ArrayList<>(parts.length);
        for (String p : parts) {
            values.add(Double.parseDouble(p.trim()));
        }
        return values;
    }

    public static double cosineSimilarity(List<Double> a, List<Double> b) {
        if (a.size() != b.size() || a.isEmpty()) {
            return 0.0;
        }
        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < a.size(); i++) {
            double x = a.get(i);
            double y = b.get(i);
            dot += x * y;
            normA += x * x;
            normB += y * y;
        }
        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}
