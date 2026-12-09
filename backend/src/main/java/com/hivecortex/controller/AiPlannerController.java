package com.hivecortex.controller;

import com.hivecortex.ai.AiPlannerService;
import com.hivecortex.dto.PlanApprovalRequest;
import com.hivecortex.dto.PlanApprovalResponse;
import com.hivecortex.dto.PlanDraftResponse;
import com.hivecortex.dto.PlanGenerationRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ai")
@PreAuthorize("hasRole('PROJECT_MANAGER')")
public class AiPlannerController {

    private final AiPlannerService aiPlannerService;

    public AiPlannerController(AiPlannerService aiPlannerService) {
        this.aiPlannerService = aiPlannerService;
    }

    @PostMapping("/plan")
    public ResponseEntity<PlanDraftResponse> generatePlan(
            @Valid @RequestBody PlanGenerationRequest request,
            Principal principal
    ) {
        PlanDraftResponse response = aiPlannerService.generatePlan(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/plan-drafts/{id}")
    public ResponseEntity<PlanDraftResponse> getDraft(
            @PathVariable("id") UUID id,
            Principal principal
    ) {
        PlanDraftResponse response = aiPlannerService.getDraft(id, principal.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/plan-drafts/{id}/approve")
    public ResponseEntity<PlanApprovalResponse> approveDraft(
            @PathVariable("id") UUID id,
            @RequestBody(required = false) PlanApprovalRequest request,
            Principal principal
    ) {
        PlanApprovalResponse response = aiPlannerService.approveDraft(id, request, principal.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/plan-drafts/{id}/discard")
    public ResponseEntity<PlanDraftResponse> discardDraft(
            @PathVariable("id") UUID id,
            Principal principal
    ) {
        PlanDraftResponse response = aiPlannerService.discardDraft(id, principal.getName());
        return ResponseEntity.ok(response);
    }
}

