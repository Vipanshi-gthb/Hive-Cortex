package com.hivecortex.dto;

import com.hivecortex.entity.Milestone;
import com.hivecortex.entity.MilestoneStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class MilestoneResponse {

    private UUID id;
    private UUID projectId;
    private String title;
    private LocalDate targetDate;
    private MilestoneStatus status;
    private LocalDateTime createdAt;

    public MilestoneResponse() {
    }

    public MilestoneResponse(UUID id, UUID projectId, String title, LocalDate targetDate, MilestoneStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.targetDate = targetDate;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static MilestoneResponse fromEntity(Milestone milestone) {
        return new MilestoneResponse(
                milestone.getId(),
                milestone.getProject().getId(),
                milestone.getTitle(),
                milestone.getTargetDate(),
                milestone.getStatus(),
                milestone.getCreatedAt()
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

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public MilestoneStatus getStatus() {
        return status;
    }

    public void setStatus(MilestoneStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
