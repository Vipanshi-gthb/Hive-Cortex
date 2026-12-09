package com.hivecortex.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "retrospective_reports")
public class RetrospectiveReportEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sprint_id")
    private Sprint sprint;

    @Column(name = "scope_label", nullable = false, length = 255)
    private String scopeLabel;

    @Column(name = "sufficient_data", nullable = false)
    private boolean sufficientData;

    @Column(name = "report_payload", nullable = false, columnDefinition = "TEXT")
    private String reportPayload;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "generated_by", nullable = false)
    private User generatedBy;

    @Column(name = "generated_at", nullable = false, updatable = false)
    private LocalDateTime generatedAt;

    public RetrospectiveReportEntity() {
    }

    public RetrospectiveReportEntity(
            Project project,
            Sprint sprint,
            String scopeLabel,
            boolean sufficientData,
            String reportPayload,
            User generatedBy
    ) {
        this.id = UUID.randomUUID();
        this.project = project;
        this.sprint = sprint;
        this.scopeLabel = scopeLabel;
        this.sufficientData = sufficientData;
        this.reportPayload = reportPayload;
        this.generatedBy = generatedBy;
        this.generatedAt = LocalDateTime.now();
    }

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.generatedAt == null) {
            this.generatedAt = LocalDateTime.now();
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

    public Sprint getSprint() {
        return sprint;
    }

    public void setSprint(Sprint sprint) {
        this.sprint = sprint;
    }

    public String getScopeLabel() {
        return scopeLabel;
    }

    public void setScopeLabel(String scopeLabel) {
        this.scopeLabel = scopeLabel;
    }

    public boolean isSufficientData() {
        return sufficientData;
    }

    public void setSufficientData(boolean sufficientData) {
        this.sufficientData = sufficientData;
    }

    public String getReportPayload() {
        return reportPayload;
    }

    public void setReportPayload(String reportPayload) {
        this.reportPayload = reportPayload;
    }

    public User getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(User generatedBy) {
        this.generatedBy = generatedBy;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}
