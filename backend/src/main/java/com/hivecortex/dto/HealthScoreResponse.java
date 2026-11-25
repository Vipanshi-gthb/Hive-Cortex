package com.hivecortex.dto;

import java.util.Map;
import java.util.UUID;

public class HealthScoreResponse {

    private UUID projectId;
    private int score;
    private String status; // "HEALTHY", "AT_RISK", "UNHEALTHY"
    private double overduePenalty;
    private double blockedPenalty;
    private double milestoneDelayPenalty;
    private double workloadImbalancePenalty;
    private Map<String, Object> factors;

    public HealthScoreResponse() {
    }

    public HealthScoreResponse(UUID projectId, int score, String status, double overduePenalty, double blockedPenalty, double milestoneDelayPenalty, double workloadImbalancePenalty, Map<String, Object> factors) {
        this.projectId = projectId;
        this.score = score;
        this.status = status;
        this.overduePenalty = overduePenalty;
        this.blockedPenalty = blockedPenalty;
        this.milestoneDelayPenalty = milestoneDelayPenalty;
        this.workloadImbalancePenalty = workloadImbalancePenalty;
        this.factors = factors;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getOverduePenalty() {
        return overduePenalty;
    }

    public void setOverduePenalty(double overduePenalty) {
        this.overduePenalty = overduePenalty;
    }

    public double getBlockedPenalty() {
        return blockedPenalty;
    }

    public void setBlockedPenalty(double blockedPenalty) {
        this.blockedPenalty = blockedPenalty;
    }

    public double getMilestoneDelayPenalty() {
        return milestoneDelayPenalty;
    }

    public void setMilestoneDelayPenalty(double milestoneDelayPenalty) {
        this.milestoneDelayPenalty = milestoneDelayPenalty;
    }

    public double getWorkloadImbalancePenalty() {
        return workloadImbalancePenalty;
    }

    public void setWorkloadImbalancePenalty(double workloadImbalancePenalty) {
        this.workloadImbalancePenalty = workloadImbalancePenalty;
    }

    public Map<String, Object> getFactors() {
        return factors;
    }

    public void setFactors(Map<String, Object> factors) {
        this.factors = factors;
    }
}
