package com.hivecortex.dto;

import com.hivecortex.entity.Epic;
import com.hivecortex.entity.EpicStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class EpicResponse {

    private UUID id;
    private UUID projectId;
    private String title;
    private String description;
    private EpicStatus status;
    private LocalDateTime createdAt;

    public EpicResponse() {
    }

    public EpicResponse(UUID id, UUID projectId, String title, String description, EpicStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static EpicResponse fromEntity(Epic epic) {
        return new EpicResponse(
                epic.getId(),
                epic.getProject().getId(),
                epic.getTitle(),
                epic.getDescription(),
                epic.getStatus(),
                epic.getCreatedAt()
        );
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public EpicStatus getStatus() {
        return status;
    }

    public void setStatus(EpicStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
