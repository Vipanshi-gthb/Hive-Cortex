package com.hivecortex.controller;

import com.hivecortex.dto.*;
import com.hivecortex.service.*;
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
    private final SprintService sprintService;
    private final MilestoneService milestoneService;
    private final TaskService taskService;

    public ProjectController(
            ProjectService projectService,
            EpicService epicService,
            SprintService sprintService,
            MilestoneService milestoneService,
            TaskService taskService
    ) {
        this.projectService = projectService;
        this.epicService = epicService;
        this.sprintService = sprintService;
        this.milestoneService = milestoneService;
        this.taskService = taskService;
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

    // -------------------------------------------------------------------------
    // Project Sprints
    // -------------------------------------------------------------------------

    @GetMapping("/{id}/sprints")
    public ResponseEntity<List<SprintResponse>> getSprints(
            @PathVariable UUID id,
            Principal principal
    ) {
        List<SprintResponse> sprints = sprintService.getSprints(id, principal.getName());
        return ResponseEntity.ok(sprints);
    }

    @PostMapping("/{id}/sprints")
    public ResponseEntity<SprintResponse> createSprint(
            @PathVariable UUID id,
            @Valid @RequestBody SprintRequest request,
            Principal principal
    ) {
        SprintResponse sprint = sprintService.createSprint(id, request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(sprint);
    }

    // -------------------------------------------------------------------------
    // Project Milestones
    // -------------------------------------------------------------------------

    @GetMapping("/{id}/milestones")
    public ResponseEntity<List<MilestoneResponse>> getMilestones(
            @PathVariable UUID id,
            Principal principal
    ) {
        List<MilestoneResponse> milestones = milestoneService.getMilestones(id, principal.getName());
        return ResponseEntity.ok(milestones);
    }

    @PostMapping("/{id}/milestones")
    public ResponseEntity<MilestoneResponse> createMilestone(
            @PathVariable UUID id,
            @Valid @RequestBody MilestoneRequest request,
            Principal principal
    ) {
        MilestoneResponse milestone = milestoneService.createMilestone(id, request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(milestone);
    }

    // -------------------------------------------------------------------------
    // Project Tasks
    // -------------------------------------------------------------------------

    @GetMapping("/{id}/tasks")
    public ResponseEntity<List<TaskResponse>> getTasks(
            @PathVariable UUID id,
            @RequestParam(required = false) com.hivecortex.entity.TaskStatus status,
            @RequestParam(required = false) com.hivecortex.entity.TaskPriority priority,
            @RequestParam(required = false) UUID assigneeId,
            @RequestParam(required = false) UUID assignee,
            @RequestParam(required = false) UUID epicId,
            @RequestParam(required = false) UUID epic,
            @RequestParam(required = false) UUID sprintId,
            @RequestParam(required = false) UUID sprint,
            @RequestParam(required = false) UUID milestoneId,
            @RequestParam(required = false) UUID milestone,
            @RequestParam(required = false) String q,
            Principal principal
    ) {
        UUID effectiveAssignee = assigneeId != null ? assigneeId : assignee;
        UUID effectiveEpic = epicId != null ? epicId : epic;
        UUID effectiveSprint = sprintId != null ? sprintId : sprint;
        UUID effectiveMilestone = milestoneId != null ? milestoneId : milestone;

        List<TaskResponse> tasks = taskService.getTasks(
                id,
                status,
                priority,
                effectiveAssignee,
                effectiveEpic,
                effectiveSprint,
                effectiveMilestone,
                q,
                principal.getName()
        );
        return ResponseEntity.ok(tasks);
    }

    @PostMapping("/{id}/tasks")
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable UUID id,
            @Valid @RequestBody TaskRequest request,
            Principal principal
    ) {
        TaskResponse task = taskService.createTask(id, request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(task);
    }
}
