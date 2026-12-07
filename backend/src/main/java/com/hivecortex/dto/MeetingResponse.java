package com.hivecortex.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class MeetingResponse {

    private UUID id;
    private UUID projectId;
    private String title;
    private String rawTranscript;
    private String summary;
    private UUID createdById;
    private String createdByName;
    private LocalDateTime processedAt;
    private List<MeetingExtractedChangeDto> changes;

    public MeetingResponse() {
    }

    public MeetingResponse(
            UUID id,
            UUID projectId,
            String title,
            String rawTranscript,
            String summary,
            UUID createdById,
            String createdByName,
            LocalDateTime processedAt,
            List<MeetingExtractedChangeDto> changes
    ) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.rawTranscript = rawTranscript;
        this.summary = summary;
        this.createdById = createdById;
        this.createdByName = createdByName;
        this.processedAt = processedAt;
        this.changes = changes;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getRawTranscript() {
        return rawTranscript;
    }

    public void setRawTranscript(String rawTranscript) {
        this.rawTranscript = rawTranscript;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public UUID getCreatedById() {
        return createdById;
    }

    public void setCreatedById(UUID createdById) {
        this.createdById = createdById;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public List<MeetingExtractedChangeDto> getChanges() {
        return changes;
    }

    public void setChanges(List<MeetingExtractedChangeDto> changes) {
        this.changes = changes;
    }
}
