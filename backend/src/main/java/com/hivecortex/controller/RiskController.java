package com.hivecortex.controller;

import com.hivecortex.ai.AiIntelligenceService;
import com.hivecortex.dto.RiskInsightResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
public class RiskController {

    private final AiIntelligenceService aiIntelligenceService;

    public RiskController(AiIntelligenceService aiIntelligenceService) {
        this.aiIntelligenceService = aiIntelligenceService;
    }

    @GetMapping("/{id}/risks")
    public ResponseEntity<RiskInsightResponse> getProjectRisks(
            @PathVariable("id") UUID projectId,
            Principal principal
    ) {
        RiskInsightResponse response = aiIntelligenceService.getProjectRisks(projectId, principal.getName());
        return ResponseEntity.ok(response);
    }
}
