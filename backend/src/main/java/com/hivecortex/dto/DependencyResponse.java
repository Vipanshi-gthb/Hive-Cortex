package com.hivecortex.dto;

import com.hivecortex.entity.DependencyType;
import java.time.LocalDateTime;
import java.util.UUID;

public class DependencyResponse {

    private UUID id;
    private UUID sourceTaskId;
    private String sourceTaskTitle;
    private UUID targetTaskId;
    private String targetTaskTitle;
    private DependencyType type;
    private LocalDateTime createdAt;

    public DependencyResponse() {
    }

    public DependencyResponse(UUID id, UUID sourceTaskId, String sourceTaskTitle, UUID targetTaskId, String targetTaskTitle, DependencyType type, LocalDateTime createdAt) {
        this.id = id;
        this.sourceTaskId = sourceTaskId;
        this.sourceTaskTitle = sourceTaskTitle;
        this.targetTaskId = targetTaskId;
        this.targetTaskTitle = targetTaskTitle;
        this.type = type;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getSourceTaskId() {
        return sourceTaskId;
    }

    public void setSourceTaskId(UUID sourceTaskId) {
        this.sourceTaskId = sourceTaskId;
    }

    public String getSourceTaskTitle() {
        return sourceTaskTitle;
    }

    public void setSourceTaskTitle(String sourceTaskTitle) {
        this.sourceTaskTitle = sourceTaskTitle;
    }

    public UUID getTargetTaskId() {
        return targetTaskId;
    }

    public void setTargetTaskId(UUID targetTaskId) {
        this.targetTaskId = targetTaskId;
    }

    public String getTargetTaskTitle() {
        return targetTaskTitle;
    }

    public void setTargetTaskTitle(String targetTaskTitle) {
        this.targetTaskTitle = targetTaskTitle;
    }

    public DependencyType getType() {
        return type;
    }

    public void setType(DependencyType type) {
        this.type = type;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
