package com.hivecortex.controller;

import com.hivecortex.ai.MeetingAnalysisService;
import com.hivecortex.dto.MeetingAnalysisRequest;
import com.hivecortex.dto.MeetingChangesActionRequest;
import com.hivecortex.dto.MeetingResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class MeetingController {

    private final MeetingAnalysisService meetingAnalysisService;

    public MeetingController(MeetingAnalysisService meetingAnalysisService) {
        this.meetingAnalysisService = meetingAnalysisService;
    }

    @PostMapping("/projects/{id}/meetings")
    public ResponseEntity<MeetingResponse> analyzeTranscript(
            @PathVariable("id") UUID projectId,
            @Valid @RequestBody MeetingAnalysisRequest request,
            Principal principal
    ) {
        MeetingResponse response = meetingAnalysisService.analyzeTranscript(projectId, request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/projects/{id}/meetings")
    public ResponseEntity<List<MeetingResponse>> listProjectMeetings(
            @PathVariable("id") UUID projectId,
            Principal principal
    ) {
        return ResponseEntity.ok(meetingAnalysisService.listProjectMeetings(projectId, principal.getName()));
    }

    @GetMapping("/meetings/{id}")
    public ResponseEntity<MeetingResponse> getMeeting(
            @PathVariable("id") UUID meetingId,
            Principal principal
    ) {
        return ResponseEntity.ok(meetingAnalysisService.getMeeting(meetingId, principal.getName()));
    }

    @PostMapping("/meetings/{id}/apply-changes")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ResponseEntity<MeetingResponse> applyChanges(
            @PathVariable("id") UUID meetingId,
            @RequestBody(required = false) MeetingChangesActionRequest request,
            Principal principal
    ) {
        List<UUID> changeIds = request != null ? request.getChangeIds() : null;
        return ResponseEntity.ok(meetingAnalysisService.applyChanges(meetingId, changeIds, principal.getName()));
    }

    @PostMapping("/meetings/{id}/discard")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ResponseEntity<MeetingResponse> discardChanges(
            @PathVariable("id") UUID meetingId,
            @RequestBody(required = false) MeetingChangesActionRequest request,
            Principal principal
    ) {
        List<UUID> changeIds = request != null ? request.getChangeIds() : null;
        return ResponseEntity.ok(meetingAnalysisService.discardChanges(meetingId, changeIds, principal.getName()));
    }
}
