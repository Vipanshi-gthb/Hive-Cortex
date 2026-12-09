package com.hivecortex.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.UUID;

public class SimulationRequest {

    private String scenarioType = "MEMBER_UNAVAILABLE"; // MEMBER_UNAVAILABLE | TASK_DELAY

    private UUID memberId;

    private UUID taskId;

    @Min(value = 1, message = "Delay days must be at least 1.")
    @Max(value = 365, message = "Delay days cannot exceed 365.")
    private int delayDays = 3;

    private boolean includeAiNarration = true;

    public SimulationRequest() {
    }

    public SimulationRequest(String scenarioType, UUID memberId, UUID taskId, int delayDays, boolean includeAiNarration) {
        this.scenarioType = scenarioType;
        this.memberId = memberId;
        this.taskId = taskId;
        this.delayDays = delayDays;
        this.includeAiNarration = includeAiNarration;
    }

    public String getScenarioType() {
        return scenarioType;
    }

    public void setScenarioType(String scenarioType) {
        this.scenarioType = scenarioType;
    }

    public UUID getMemberId() {
        return memberId;
    }

    public void setMemberId(UUID memberId) {
        this.memberId = memberId;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public void setTaskId(UUID taskId) {
        this.taskId = taskId;
    }

    public int getDelayDays() {
        return delayDays;
    }

    public void setDelayDays(int delayDays) {
        this.delayDays = delayDays;
    }

    public boolean isIncludeAiNarration() {
        return includeAiNarration;
    }

    public void setIncludeAiNarration(boolean includeAiNarration) {
        this.includeAiNarration = includeAiNarration;
    }
}
