package com.hivecortex.controller;

import com.hivecortex.dto.DashboardResponse;
import com.hivecortex.dto.HealthScoreResponse;
import com.hivecortex.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/{id}/dashboard")
    public ResponseEntity<DashboardResponse> getProjectDashboard(
            @PathVariable("id") UUID projectId,
            Principal principal
    ) {
        DashboardResponse response = dashboardService.getProjectDashboard(projectId, principal.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/health-score")
    public ResponseEntity<HealthScoreResponse> getProjectHealthScore(
            @PathVariable("id") UUID projectId,
            Principal principal
    ) {
        HealthScoreResponse response = dashboardService.getProjectHealthScore(projectId, principal.getName());
        return ResponseEntity.ok(response);
    }
}
