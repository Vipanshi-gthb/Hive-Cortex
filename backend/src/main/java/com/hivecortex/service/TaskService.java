package com.hivecortex.service;

import com.hivecortex.dto.TaskRequest;
import com.hivecortex.dto.TaskResponse;
import com.hivecortex.entity.*;
import com.hivecortex.exception.BusinessRuleViolationException;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final EpicRepository epicRepository;
    private final SprintRepository sprintRepository;
    private final MilestoneRepository milestoneRepository;
    private final UserRepository userRepository;
    private final ProjectService projectService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            EpicRepository epicRepository,
            SprintRepository sprintRepository,
            MilestoneRepository milestoneRepository,
            UserRepository userRepository,
            ProjectService projectService
    ) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.epicRepository = epicRepository;
        this.sprintRepository = sprintRepository;
        this.milestoneRepository = milestoneRepository;
        this.userRepository = userRepository;
        this.projectService = projectService;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> getTasks(
            UUID projectId,
            UUID epicId,
            UUID sprintId,
            UUID milestoneId,
            String currentUserEmail
    ) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        projectService.validateAccess(project, currentUser);

        List<Task> tasks;
        if (epicId != null) {
            tasks = taskRepository.findByProjectIdAndEpicIdOrderByCreatedAtDesc(projectId, epicId);
        } else if (sprintId != null) {
            tasks = taskRepository.findByProjectIdAndSprintIdOrderByCreatedAtDesc(projectId, sprintId);
        } else if (milestoneId != null) {
            tasks = taskRepository.findByProjectIdAndMilestoneIdOrderByCreatedAtDesc(projectId, milestoneId);
        } else {
            tasks = taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        }

        return tasks.stream().map(TaskResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(UUID taskId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));

        projectService.validateAccess(task.getProject(), currentUser);

        return TaskResponse.fromEntity(task);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public TaskResponse createTask(UUID projectId, TaskRequest request, String currentUserEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        Epic epic = null;
        if (request.getEpicId() != null) {
            epic = epicRepository.findByIdAndProjectId(request.getEpicId(), projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Epic", request.getEpicId()));
        }

        Sprint sprint = null;
        if (request.getSprintId() != null) {
            sprint = sprintRepository.findByIdAndProjectId(request.getSprintId(), projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Sprint", request.getSprintId()));
        }

        Milestone milestone = null;
        if (request.getMilestoneId() != null) {
            milestone = milestoneRepository.findByIdAndProjectId(request.getMilestoneId(), projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Milestone", request.getMilestoneId()));
        }

        User assignee = null;
        if (request.getAssigneeId() != null) {
            assignee = validateAndGetAssignee(projectId, request.getAssigneeId());
        }

        Task task = new Task(
                project,
                epic,
                sprint,
                milestone,
                assignee,
                request.getTitle(),
                request.getDescription(),
                request.getStatus(),
                request.getPriority(),
                request.getEstimateHours(),
                request.getDueDate()
        );

        Task savedTask = taskRepository.save(task);
        return TaskResponse.fromEntity(savedTask);
    }

    @Transactional
    public TaskResponse updateTask(UUID taskId, TaskRequest request, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));

        projectService.validateAccess(task.getProject(), currentUser);

        UUID projectId = task.getProject().getId();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());

        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        task.setEstimateHours(request.getEstimateHours());
        task.setDueDate(request.getDueDate());

        if (request.getEpicId() != null) {
            Epic epic = epicRepository.findByIdAndProjectId(request.getEpicId(), projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Epic", request.getEpicId()));
            task.setEpic(epic);
        } else {
            task.setEpic(null);
        }

        if (request.getSprintId() != null) {
            Sprint sprint = sprintRepository.findByIdAndProjectId(request.getSprintId(), projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Sprint", request.getSprintId()));
            task.setSprint(sprint);
        } else {
            task.setSprint(null);
        }

        if (request.getMilestoneId() != null) {
            Milestone milestone = milestoneRepository.findByIdAndProjectId(request.getMilestoneId(), projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Milestone", request.getMilestoneId()));
            task.setMilestone(milestone);
        } else {
            task.setMilestone(null);
        }

        if (request.getAssigneeId() != null) {
            User assignee = validateAndGetAssignee(projectId, request.getAssigneeId());
            task.setAssignee(assignee);
        } else {
            task.setAssignee(null);
        }

        Task updatedTask = taskRepository.save(task);
        return TaskResponse.fromEntity(updatedTask);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public void deleteTask(UUID taskId, String currentUserEmail) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));

        taskRepository.delete(task);
    }

    private User validateAndGetAssignee(UUID projectId, UUID assigneeId) {
        User assignee = userRepository.findById(assigneeId)
                .orElseThrow(() -> new ResourceNotFoundException("User", assigneeId));

        boolean isMember = projectMemberRepository.existsByProjectIdAndUserId(projectId, assigneeId);
        if (!isMember) {
            throw new BusinessRuleViolationException(
                    "INVALID_ASSIGNEE",
                    String.format("User '%s' is not a member of project '%s'.", assignee.getEmail(), projectId)
            );
        }
        return assignee;
    }
}
