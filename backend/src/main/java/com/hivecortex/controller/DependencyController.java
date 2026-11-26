package com.hivecortex.controller;

import com.hivecortex.dto.CriticalPathResult;
import com.hivecortex.dto.DependencyGraphResponse;
import com.hivecortex.dto.DependencyRequest;
import com.hivecortex.dto.DependencyResponse;
import com.hivecortex.service.DependencyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class DependencyController {

    private final DependencyService dependencyService;

    public DependencyController(DependencyService dependencyService) {
        this.dependencyService = dependencyService;
    }

    @PostMapping("/tasks/{id}/dependencies")
    public ResponseEntity<DependencyResponse> createDependency(
            @PathVariable("id") UUID taskId,
            @Valid @RequestBody DependencyRequest request,
            Principal principal
    ) {
        DependencyResponse response = dependencyService.createDependency(taskId, request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/tasks/{id}/dependencies")
    public ResponseEntity<List<DependencyResponse>> getTaskDependencies(
            @PathVariable("id") UUID taskId,
            Principal principal
    ) {
        List<DependencyResponse> response = dependencyService.getTaskDependencies(taskId, principal.getName());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/tasks/{taskId}/dependencies/{dependencyId}")
    public ResponseEntity<Void> deleteDependency(
            @PathVariable("taskId") UUID taskId,
            @PathVariable("dependencyId") UUID dependencyId,
            Principal principal
    ) {
        dependencyService.deleteDependency(taskId, dependencyId, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/projects/{id}/dependency-graph")
    public ResponseEntity<DependencyGraphResponse> getProjectDependencyGraph(
            @PathVariable("id") UUID projectId,
            Principal principal
    ) {
        DependencyGraphResponse response = dependencyService.getProjectDependencyGraph(projectId, principal.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/projects/{id}/critical-path")
    public ResponseEntity<CriticalPathResult> getProjectCriticalPath(
            @PathVariable("id") UUID projectId,
            Principal principal
    ) {
        CriticalPathResult response = dependencyService.getProjectCriticalPath(projectId, principal.getName());
        return ResponseEntity.ok(response);
    }
}
