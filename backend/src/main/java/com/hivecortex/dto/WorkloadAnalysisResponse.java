package com.hivecortex.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class WorkloadAnalysisResponse {

    private UUID projectId;
    private String projectName;
    private int totalMembers;
    private int overloadedCount;
    private int balancedCount;
    private int underutilizedCount;
    private double workloadImbalanceRatio; // 0.0 to 1.0
    private Map<String, Object> thresholds;
    private List<MemberWorkloadDto> members;

    public WorkloadAnalysisResponse() {
    }

    public WorkloadAnalysisResponse(UUID projectId, String projectName, int totalMembers, int overloadedCount, int balancedCount, int underutilizedCount, double workloadImbalanceRatio, Map<String, Object> thresholds, List<MemberWorkloadDto> members) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.totalMembers = totalMembers;
        this.overloadedCount = overloadedCount;
        this.balancedCount = balancedCount;
        this.underutilizedCount = underutilizedCount;
        this.workloadImbalanceRatio = workloadImbalanceRatio;
        this.thresholds = thresholds;
        this.members = members;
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

    public int getTotalMembers() {
        return totalMembers;
    }

    public void setTotalMembers(int totalMembers) {
        this.totalMembers = totalMembers;
    }

    public int getOverloadedCount() {
        return overloadedCount;
    }

    public void setOverloadedCount(int overloadedCount) {
        this.overloadedCount = overloadedCount;
    }

    public int getBalancedCount() {
        return balancedCount;
    }

    public void setBalancedCount(int balancedCount) {
        this.balancedCount = balancedCount;
    }

    public int getUnderutilizedCount() {
        return underutilizedCount;
    }

    public void setUnderutilizedCount(int underutilizedCount) {
        this.underutilizedCount = underutilizedCount;
    }

    public double getWorkloadImbalanceRatio() {
        return workloadImbalanceRatio;
    }

    public void setWorkloadImbalanceRatio(double workloadImbalanceRatio) {
        this.workloadImbalanceRatio = workloadImbalanceRatio;
    }

    public Map<String, Object> getThresholds() {
        return thresholds;
    }

    public void setThresholds(Map<String, Object> thresholds) {
        this.thresholds = thresholds;
    }

    public List<MemberWorkloadDto> getMembers() {
        return members;
    }

    public void setMembers(List<MemberWorkloadDto> members) {
        this.members = members;
    }
}
