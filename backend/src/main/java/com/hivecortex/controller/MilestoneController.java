package com.hivecortex.controller;

import com.hivecortex.dto.MilestoneRequest;
import com.hivecortex.dto.MilestoneResponse;
import com.hivecortex.service.MilestoneService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/milestones")
public class MilestoneController {

    private final MilestoneService milestoneService;

    public MilestoneController(MilestoneService milestoneService) {
        this.milestoneService = milestoneService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<MilestoneResponse> getMilestoneById(
            @PathVariable UUID id,
            Principal principal
    ) {
        MilestoneResponse response = milestoneService.getMilestoneById(id, principal.getName());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MilestoneResponse> updateMilestone(
            @PathVariable UUID id,
            @Valid @RequestBody MilestoneRequest request,
            Principal principal
    ) {
        MilestoneResponse response = milestoneService.updateMilestone(id, request, principal.getName());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMilestone(
            @PathVariable UUID id,
            Principal principal
    ) {
        milestoneService.deleteMilestone(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
