package com.hivecortex.dto;

import java.util.UUID;

public class MemberWorkloadDto {

    private UUID userId;
    private String fullName;
    private String email;
    private String projectRole;
    private long activeTasksCount;
    private double totalEstimatedHours;
    private String workloadStatus; // "OVERLOADED", "BALANCED", "UNDERUTILIZED"

    public MemberWorkloadDto() {
    }

    public MemberWorkloadDto(UUID userId, String fullName, String email, String projectRole, long activeTasksCount, double totalEstimatedHours, String workloadStatus) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.projectRole = projectRole;
        this.activeTasksCount = activeTasksCount;
        this.totalEstimatedHours = totalEstimatedHours;
        this.workloadStatus = workloadStatus;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProjectRole() {
        return projectRole;
    }

    public void setProjectRole(String projectRole) {
        this.projectRole = projectRole;
    }

    public long getActiveTasksCount() {
        return activeTasksCount;
    }

    public void setActiveTasksCount(long activeTasksCount) {
        this.activeTasksCount = activeTasksCount;
    }

    public double getTotalEstimatedHours() {
        return totalEstimatedHours;
    }

    public void setTotalEstimatedHours(double totalEstimatedHours) {
        this.totalEstimatedHours = totalEstimatedHours;
    }

    public String getWorkloadStatus() {
        return workloadStatus;
    }

    public void setWorkloadStatus(String workloadStatus) {
        this.workloadStatus = workloadStatus;
    }
}
