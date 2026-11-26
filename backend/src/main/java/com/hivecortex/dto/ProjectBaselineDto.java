package com.hivecortex.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class ProjectBaselineDto {

    private UUID id;
    private UUID projectId;
    private String snapshotName;
    private int baselineTaskCount;
    private double baselineTotalEstimateHours;
    private LocalDateTime capturedAt;
    private UUID createdById;

    public ProjectBaselineDto() {
    }

    public ProjectBaselineDto(UUID id, UUID projectId, String snapshotName, int baselineTaskCount, double baselineTotalEstimateHours, LocalDateTime capturedAt, UUID createdById) {
        this.id = id;
        this.projectId = projectId;
        this.snapshotName = snapshotName;
        this.baselineTaskCount = baselineTaskCount;
        this.baselineTotalEstimateHours = baselineTotalEstimateHours;
        this.capturedAt = capturedAt;
        this.createdById = createdById;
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

    public String getSnapshotName() {
        return snapshotName;
    }

    public void setSnapshotName(String snapshotName) {
        this.snapshotName = snapshotName;
    }

    public int getBaselineTaskCount() {
        return baselineTaskCount;
    }

    public void setBaselineTaskCount(int baselineTaskCount) {
        this.baselineTaskCount = baselineTaskCount;
    }

    public double getBaselineTotalEstimateHours() {
        return baselineTotalEstimateHours;
    }

    public void setBaselineTotalEstimateHours(double baselineTotalEstimateHours) {
        this.baselineTotalEstimateHours = baselineTotalEstimateHours;
    }

    public LocalDateTime getCapturedAt() {
        return capturedAt;
    }

    public void setCapturedAt(LocalDateTime capturedAt) {
        this.capturedAt = capturedAt;
    }

    public UUID getCreatedById() {
        return createdById;
    }

    public void setCreatedById(UUID createdById) {
        this.createdById = createdById;
    }
}
