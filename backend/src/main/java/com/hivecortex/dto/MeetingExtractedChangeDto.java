package com.hivecortex.dto;

import com.hivecortex.entity.MeetingChangeStatus;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public class MeetingExtractedChangeDto {

    private UUID id;
    private String changeType;
    private String humanSummary;
    private Map<String, Object> payload;
    private MeetingChangeStatus status;
    private String resolutionNote;
    private LocalDateTime appliedAt;

    public MeetingExtractedChangeDto() {
    }

    public MeetingExtractedChangeDto(
            UUID id,
            String changeType,
            String humanSummary,
            Map<String, Object> payload,
            MeetingChangeStatus status,
            String resolutionNote,
            LocalDateTime appliedAt
    ) {
        this.id = id;
        this.changeType = changeType;
        this.humanSummary = humanSummary;
        this.payload = payload;
        this.status = status;
        this.resolutionNote = resolutionNote;
        this.appliedAt = appliedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public Map<String, Object> getPayload() {
        return payload;
    }

    public void setPayload(Map<String, Object> payload) {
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
