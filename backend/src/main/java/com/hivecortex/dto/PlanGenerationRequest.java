package com.hivecortex.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public class PlanGenerationRequest {

    @NotBlank(message = "Idea prompt text cannot be empty")
    private String ideaText;

    private UUID projectId; // Optional if enriching an existing project

    public PlanGenerationRequest() {
    }

    public PlanGenerationRequest(String ideaText) {
        this.ideaText = ideaText;
    }

    public PlanGenerationRequest(String ideaText, UUID projectId) {
        this.ideaText = ideaText;
        this.projectId = projectId;
    }

    public String getIdeaText() {
        return ideaText;
    }

    public void setIdeaText(String ideaText) {
        this.ideaText = ideaText;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }
}
