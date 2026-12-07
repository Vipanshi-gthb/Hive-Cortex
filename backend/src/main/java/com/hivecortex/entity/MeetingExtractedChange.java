package com.hivecortex.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "meeting_extracted_changes")
public class MeetingExtractedChange {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meeting_id", nullable = false)
    private Meeting meeting;

    @Column(name = "change_type", nullable = false, length = 50)
    private String changeType;

    @Column(name = "human_summary", nullable = false, length = 500)
    private String humanSummary;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private MeetingChangeStatus status = MeetingChangeStatus.PENDING;

    @Column(name = "resolution_note", columnDefinition = "TEXT")
    private String resolutionNote;

    @Column(name = "applied_at")
    private LocalDateTime appliedAt;

    public MeetingExtractedChange() {
    }

    public MeetingExtractedChange(
            Meeting meeting,
            String changeType,
            String humanSummary,
            String payload,
            MeetingChangeStatus status,
            String resolutionNote
    ) {
        this.id = UUID.randomUUID();
        this.meeting = meeting;
        this.changeType = changeType;
        this.humanSummary = humanSummary;
        this.payload = payload;
        this.status = status != null ? status : MeetingChangeStatus.PENDING;
        this.resolutionNote = resolutionNote;
    }

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.status == null) {
            this.status = MeetingChangeStatus.PENDING;
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Meeting getMeeting() {
        return meeting;
    }

    public void setMeeting(Meeting meeting) {
        this.meeting = meeting;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public String getHumanSummary() {
        return humanSummary;
    }

    public void setHumanSummary(String humanSummary) {
        this.humanSummary = humanSummary;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public MeetingChangeStatus getStatus() {
        return status;
    }

    public void setStatus(MeetingChangeStatus status) {
        this.status = status;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void setResolutionNote(String resolutionNote) {
        this.resolutionNote = resolutionNote;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }
}
