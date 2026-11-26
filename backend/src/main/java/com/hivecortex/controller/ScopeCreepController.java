package com.hivecortex.controller;

import com.hivecortex.dto.ScopeCreepResponse;
import com.hivecortex.entity.ProjectBaseline;
import com.hivecortex.service.ScopeCreepService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
public class ScopeCreepController {

    private final ScopeCreepService scopeCreepService;

    public ScopeCreepController(ScopeCreepService scopeCreepService) {
        this.scopeCreepService = scopeCreepService;
    }

    @GetMapping("/{id}/scope-creep")
    public ResponseEntity<ScopeCreepResponse> getScopeCreep(
            @PathVariable("id") UUID projectId,
            Principal principal
    ) {
        ScopeCreepResponse response = scopeCreepService.detectScopeCreep(projectId, principal.getName());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/baseline")
    public ResponseEntity<com.hivecortex.dto.ProjectBaselineDto> captureBaseline(
            @PathVariable("id") UUID projectId,
            @RequestBody(required = false) Map<String, String> body,
            Principal principal
    ) {
        String snapshotName = body != null ? body.get("snapshotName") : null;
        ProjectBaseline baseline = scopeCreepService.captureBaseline(projectId, snapshotName, principal.getName());
        com.hivecortex.dto.ProjectBaselineDto dto = new com.hivecortex.dto.ProjectBaselineDto(
                baseline.getId(),
                baseline.getProject().getId(),
                baseline.getSnapshotName(),
                baseline.getBaselineTaskCount(),
                baseline.getBaselineTotalEstimateHours(),
                baseline.getCapturedAt(),
                baseline.getCreatedBy() != null ? baseline.getCreatedBy().getId() : null
        );
        return ResponseEntity.ok(dto);
    }
}
