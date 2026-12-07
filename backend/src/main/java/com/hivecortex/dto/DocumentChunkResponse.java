package com.hivecortex.dto;

import java.util.UUID;

public class DocumentChunkResponse {

    private UUID id;
    private UUID documentId;
    private int chunkIndex;
    private String content;
    private int tokenEstimate;
    private String embeddingStatus;

    public DocumentChunkResponse() {
    }

    public DocumentChunkResponse(
            UUID id,
            UUID documentId,
            int chunkIndex,
            String content,
            int tokenEstimate,
            String embeddingStatus
    ) {
        this.id = id;
        this.documentId = documentId;
        this.chunkIndex = chunkIndex;
        this.content = content;
        this.tokenEstimate = tokenEstimate;
        this.embeddingStatus = embeddingStatus;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getDocumentId() {
        return documentId;
    }

    public void setDocumentId(UUID documentId) {
        this.documentId = documentId;
    }

    public int getChunkIndex() {
        return chunkIndex;
    }

    public void setChunkIndex(int chunkIndex) {
        this.chunkIndex = chunkIndex;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getTokenEstimate() {
        return tokenEstimate;
    }

    public void setTokenEstimate(int tokenEstimate) {
        this.tokenEstimate = tokenEstimate;
    }

    public String getEmbeddingStatus() {
        return embeddingStatus;
    }

    public void setEmbeddingStatus(String embeddingStatus) {
        this.embeddingStatus = embeddingStatus;
    }
}
