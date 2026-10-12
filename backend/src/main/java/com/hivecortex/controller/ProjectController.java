package com.hivecortex.controller;

import com.hivecortex.dto.*;
import com.hivecortex.service.EpicService;
import com.hivecortex.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final EpicService epicService;

    public ProjectController(ProjectService projectService, EpicService epicService) {
        this.projectService = projectService;
        this.epicService = epicService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody ProjectRequest request,
            Principal principal
    ) {
        ProjectResponse response = projectService.createProject(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getProjects(Principal principal) {
        List<ProjectResponse> response = projectService.getProjects(principal.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(
            @PathVariable UUID id,
            Principal principal
    ) {
        ProjectResponse response = projectService.getProjectById(id, principal.getName());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable UUID id,
            @Valid @RequestBody ProjectRequest request,
            Principal principal
    ) {
        ProjectResponse response = projectService.updateProject(id, request, principal.getName());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable UUID id,
            Principal principal
    ) {
        projectService.deleteProject(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // Project Members
    // -------------------------------------------------------------------------

    @GetMapping("/{id}/members")
    public ResponseEntity<List<ProjectMemberResponse>> getMembers(
            @PathVariable UUID id,
            Principal principal
    ) {
        List<ProjectMemberResponse> members = projectService.getProjectMembers(id, principal.getName());
        return ResponseEntity.ok(members);
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<ProjectMemberResponse> addMember(
            @PathVariable UUID id,
            @Valid @RequestBody ProjectMemberRequest request,
            Principal principal
    ) {
        ProjectMemberResponse response = projectService.addMember(id, request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}/members/{memberId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable UUID id,
            @PathVariable UUID memberId,
            Principal principal
    ) {
        projectService.removeMember(id, memberId, principal.getName());
        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // Project Epics
    // -------------------------------------------------------------------------

    @GetMapping("/{id}/epics")
    public ResponseEntity<List<EpicResponse>> getEpics(
            @PathVariable UUID id,
            Principal principal
    ) {
        List<EpicResponse> epics = epicService.getEpics(id, principal.getName());
        return ResponseEntity.ok(epics);
    }

    @PostMapping("/{id}/epics")
    public ResponseEntity<EpicResponse> createEpic(
            @PathVariable UUID id,
            @Valid @RequestBody EpicRequest request,
            Principal principal
    ) {
        EpicResponse epic = epicService.createEpic(id, request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(epic);
    }
}
