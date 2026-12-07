package com.hivecortex.dto;

import com.hivecortex.entity.DocumentProcessingStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class DocumentResponse {

    private UUID id;
    private UUID projectId;
    private String fileName;
    private String contentType;
    private long fileSize;
    private DocumentProcessingStatus processingStatus;
    private String errorMessage;
    private int chunkCount;
    private UUID uploadedById;
    private String uploadedByName;
    private LocalDateTime uploadedAt;

    public DocumentResponse() {
    }

    public DocumentResponse(
            UUID id,
            UUID projectId,
            String fileName,
            String contentType,
            long fileSize,
            DocumentProcessingStatus processingStatus,
            String errorMessage,
            int chunkCount,
            UUID uploadedById,
            String uploadedByName,
            LocalDateTime uploadedAt
    ) {
        this.id = id;
        this.projectId = projectId;
        this.fileName = fileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.processingStatus = processingStatus;
        this.errorMessage = errorMessage;
        this.chunkCount = chunkCount;
        this.uploadedById = uploadedById;
        this.uploadedByName = uploadedByName;
        this.uploadedAt = uploadedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public DocumentProcessingStatus getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(DocumentProcessingStatus processingStatus) {
        this.processingStatus = processingStatus;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public int getChunkCount() {
        return chunkCount;
    }

    public void setChunkCount(int chunkCount) {
        this.chunkCount = chunkCount;
    }

    public UUID getUploadedById() {
        return uploadedById;
    }

    public void setUploadedById(UUID uploadedById) {
        this.uploadedById = uploadedById;
    }

    public String getUploadedByName() {
        return uploadedByName;
    }

    public void setUploadedByName(String uploadedByName) {
        this.uploadedByName = uploadedByName;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
