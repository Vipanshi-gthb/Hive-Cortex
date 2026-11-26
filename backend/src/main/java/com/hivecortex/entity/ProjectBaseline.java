package com.hivecortex.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "project_baselines")
public class ProjectBaseline {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "snapshot_name", nullable = false, length = 255)
    private String snapshotName;

    @Column(name = "baseline_task_count", nullable = false)
    private int baselineTaskCount;

    @Column(name = "baseline_total_estimate_hours", nullable = false)
    private double baselineTotalEstimateHours;

    @Column(name = "captured_at", nullable = false, updatable = false)
    private LocalDateTime capturedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    public ProjectBaseline() {
    }

    public ProjectBaseline(Project project, String snapshotName, int baselineTaskCount, double baselineTotalEstimateHours, User createdBy) {
        this.id = UUID.randomUUID();
        this.project = project;
        this.snapshotName = snapshotName;
        this.baselineTaskCount = baselineTaskCount;
        this.baselineTotalEstimateHours = baselineTotalEstimateHours;
        this.createdBy = createdBy;
        this.capturedAt = LocalDateTime.now();
    }

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.capturedAt == null) {
            this.capturedAt = LocalDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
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

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }
}
