package com.hivecortex.dto;

import com.hivecortex.entity.DraftStatus;
import java.time.LocalDateTime;
import java.util.UUID;

public class PlanDraftResponse {

    private UUID draftId;
    private UUID projectId;
    private String promptText;
    private DraftStatus status;
    private GeneratedPlanStructure plan;
    private LocalDateTime createdAt;

    public PlanDraftResponse() {
    }

    public PlanDraftResponse(UUID draftId, UUID projectId, String promptText, DraftStatus status, GeneratedPlanStructure plan, LocalDateTime createdAt) {
        this.draftId = draftId;
        this.projectId = projectId;
        this.promptText = promptText;
        this.status = status;
        this.plan = plan;
        this.createdAt = createdAt;
    }

    public UUID getDraftId() {
        return draftId;
    }

    public void setDraftId(UUID draftId) {
        this.draftId = draftId;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public String getPromptText() {
        return promptText;
    }

    public void setPromptText(String promptText) {
        this.promptText = promptText;
    }

    public DraftStatus getStatus() {
        return status;
    }

    public void setStatus(DraftStatus status) {
        this.status = status;
    }

    public GeneratedPlanStructure getPlan() {
        return plan;
    }

    public void setPlan(GeneratedPlanStructure plan) {
        this.plan = plan;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
