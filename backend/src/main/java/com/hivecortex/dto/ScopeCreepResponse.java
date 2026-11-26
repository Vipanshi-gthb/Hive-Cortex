package com.hivecortex.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class ScopeCreepResponse {

    private UUID projectId;
    private String projectName;
    private boolean measurable;
    private boolean scopeCreepDetected;
    private String severity; // LOW, MEDIUM, HIGH, CRITICAL
    private int baselineTaskCount;
    private double baselineEstimateHours;
    private int currentTaskCount;
    private double currentEstimateHours;
    private int addedTaskCount;
    private double addedEstimateHours;
    private double taskGrowthPercent;
    private double estimateGrowthPercent;
    private LocalDateTime baselineCapturedAt;
    private String aiExplanation;
    private String aiRecommendation;

    public ScopeCreepResponse() {
    }

    public static ScopeCreepResponse notMeasurable(UUID projectId, String projectName) {
        ScopeCreepResponse r = new ScopeCreepResponse();
        r.setProjectId(projectId);
        r.setProjectName(projectName);
        r.setMeasurable(false);
        r.setScopeCreepDetected(false);
        r.setSeverity("LOW");
        r.setAiExplanation("No baseline captured yet. Scope creep is not measurable until a baseline snapshot is created.");
        r.setAiRecommendation("Establish an initial baseline snapshot to start tracking project scope drift.");
        return r;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public boolean isMeasurable() {
        return measurable;
    }

    public void setMeasurable(boolean measurable) {
        this.measurable = measurable;
    }

    public boolean isScopeCreepDetected() {
        return scopeCreepDetected;
    }

    public void setScopeCreepDetected(boolean scopeCreepDetected) {
        this.scopeCreepDetected = scopeCreepDetected;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public int getBaselineTaskCount() {
        return baselineTaskCount;
    }

    public void setBaselineTaskCount(int baselineTaskCount) {
        this.baselineTaskCount = baselineTaskCount;
    }

    public double getBaselineEstimateHours() {
        return baselineEstimateHours;
    }

    public void setBaselineEstimateHours(double baselineEstimateHours) {
        this.baselineEstimateHours = baselineEstimateHours;
    }

    public int getCurrentTaskCount() {
        return currentTaskCount;
    }

    public void setCurrentTaskCount(int currentTaskCount) {
        this.currentTaskCount = currentTaskCount;
    }

    public double getCurrentEstimateHours() {
        return currentEstimateHours;
    }

    public void setCurrentEstimateHours(double currentEstimateHours) {
        this.currentEstimateHours = currentEstimateHours;
    }

    public int getAddedTaskCount() {
        return addedTaskCount;
    }

    public void setAddedTaskCount(int addedTaskCount) {
        this.addedTaskCount = addedTaskCount;
    }

    public double getAddedEstimateHours() {
        return addedEstimateHours;
    }

    public void setAddedEstimateHours(double addedEstimateHours) {
        this.addedEstimateHours = addedEstimateHours;
    }

    public double getTaskGrowthPercent() {
        return taskGrowthPercent;
    }

    public void setTaskGrowthPercent(double taskGrowthPercent) {
        this.taskGrowthPercent = taskGrowthPercent;
    }

    public double getEstimateGrowthPercent() {
        return estimateGrowthPercent;
    }

    public void setEstimateGrowthPercent(double estimateGrowthPercent) {
        this.estimateGrowthPercent = estimateGrowthPercent;
    }

    public LocalDateTime getBaselineCapturedAt() {
        return baselineCapturedAt;
    }

    public void setBaselineCapturedAt(LocalDateTime baselineCapturedAt) {
        this.baselineCapturedAt = baselineCapturedAt;
    }

    public String getAiExplanation() {
        return aiExplanation;
    }

    public void setAiExplanation(String aiExplanation) {
        this.aiExplanation = aiExplanation;
    }

    public String getAiRecommendation() {
        return aiRecommendation;
    }

    public void setAiRecommendation(String aiRecommendation) {
        this.aiRecommendation = aiRecommendation;
    }
}
