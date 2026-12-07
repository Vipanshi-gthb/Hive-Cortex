-- PROMPT 035: Embedding Generation & pgvector Storage
-- Verified against Gemini gemini-embedding-001 (outputDimensionality=768) & pgvector HNSW docs.

CREATE EXTENSION IF NOT EXISTS vector;

ALTER TABLE document_chunks
    ADD COLUMN IF NOT EXISTS embedding vector(768),
    ADD COLUMN IF NOT EXISTS embedding_text TEXT;

-- HNSW cosine distance index matching <=> queries
CREATE INDEX IF NOT EXISTS idx_document_chunks_embedding_hnsw
    ON document_chunks USING hnsw (embedding vector_cosine_ops);
