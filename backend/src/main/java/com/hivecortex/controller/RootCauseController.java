package com.hivecortex.controller;

import com.hivecortex.dto.RootCauseResponse;
import com.hivecortex.service.RootCauseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/milestones")
public class RootCauseController {

    private final RootCauseService rootCauseService;

    public RootCauseController(RootCauseService rootCauseService) {
        this.rootCauseService = rootCauseService;
    }

    @GetMapping("/{id}/root-cause")
    public ResponseEntity<RootCauseResponse> getMilestoneRootCause(
            @PathVariable("id") UUID milestoneId,
            Principal principal
    ) {
        RootCauseResponse response = rootCauseService.investigateMilestone(milestoneId, principal.getName());
        return ResponseEntity.ok(response);
    }
}
