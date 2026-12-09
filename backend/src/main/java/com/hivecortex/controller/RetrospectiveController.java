package com.hivecortex.controller;

import com.hivecortex.dto.RetrospectiveReport;
import com.hivecortex.service.RetrospectiveService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class RetrospectiveController {

    private final RetrospectiveService retrospectiveService;

    public RetrospectiveController(RetrospectiveService retrospectiveService) {
        this.retrospectiveService = retrospectiveService;
    }

    @GetMapping("/projects/{id}/retrospective")
    public ResponseEntity<RetrospectiveReport> generateRetrospective(
            @PathVariable("id") UUID projectId,
            @RequestParam(value = "sprintId", required = false) UUID sprintId,
            Principal principal
    ) {
        return ResponseEntity.ok(retrospectiveService.generateRetrospective(projectId, sprintId, principal.getName()));
    }

    @GetMapping("/projects/{id}/retrospectives")
    public ResponseEntity<List<RetrospectiveReport>> listPastRetrospectives(
            @PathVariable("id") UUID projectId,
            Principal principal
    ) {
        return ResponseEntity.ok(retrospectiveService.listPastRetrospectives(projectId, principal.getName()));
    }
}
