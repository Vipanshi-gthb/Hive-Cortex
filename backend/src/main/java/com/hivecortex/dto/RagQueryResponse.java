package com.hivecortex.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RagQueryResponse {

    private UUID projectId;
    private String question;
    private String answer;
    private boolean grounded;
    private boolean aiAvailable;
    private List<SourceCitation> citations = new ArrayList<>();

    public RagQueryResponse() {
    }

    public RagQueryResponse(
            UUID projectId,
            String question,
            String answer,
            boolean grounded,
            boolean aiAvailable,
            List<SourceCitation> citations
    ) {
        this.projectId = projectId;
        this.question = question;
        this.answer = answer;
        this.grounded = grounded;
        this.aiAvailable = aiAvailable;
        this.citations = citations != null ? citations : new ArrayList<>();
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public boolean isGrounded() {
        return grounded;
    }

    public void setGrounded(boolean grounded) {
        this.grounded = grounded;
    }

    public boolean isAiAvailable() {
        return aiAvailable;
    }

    public void setAiAvailable(boolean aiAvailable) {
        this.aiAvailable = aiAvailable;
    }

    public List<SourceCitation> getCitations() {
        return citations;
    }

    public void setCitations(List<SourceCitation> citations) {
        this.citations = citations;
    }

    public static class SourceCitation {
        private UUID documentId;
        private String fileName;
        private UUID chunkId;
        private int chunkIndex;
        private String excerpt;
        private double similarityScore;

        public SourceCitation() {
        }

        public SourceCitation(
                UUID documentId,
                String fileName,
                UUID chunkId,
                int chunkIndex,
                String excerpt,
                double similarityScore
        ) {
            this.documentId = documentId;
            this.fileName = fileName;
            this.chunkId = chunkId;
            this.chunkIndex = chunkIndex;
            this.excerpt = excerpt;
            this.similarityScore = similarityScore;
        }

        public UUID getDocumentId() {
            return documentId;
        }

        public void setDocumentId(UUID documentId) {
            this.documentId = documentId;
        }

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public UUID getChunkId() {
            return chunkId;
        }

        public void setChunkId(UUID chunkId) {
            this.chunkId = chunkId;
        }

        public int getChunkIndex() {
            return chunkIndex;
        }

        public void setChunkIndex(int chunkIndex) {
            this.chunkIndex = chunkIndex;
        }

        public String getExcerpt() {
            return excerpt;
        }

        public void setExcerpt(String excerpt) {
            this.excerpt = excerpt;
        }

        public double getSimilarityScore() {
            return similarityScore;
        }

        public void setSimilarityScore(double similarityScore) {
            this.similarityScore = similarityScore;
        }
    }
}
