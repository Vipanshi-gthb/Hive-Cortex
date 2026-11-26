package com.hivecortex.service;

import com.hivecortex.dto.*;
import com.hivecortex.entity.*;
import com.hivecortex.exception.BusinessRuleViolationException;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DependencyService {

    private static final Logger log = LoggerFactory.getLogger(DependencyService.class);

    private final DependencyRepository dependencyRepository;
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final CriticalPathService criticalPathService;

    public DependencyService(
            DependencyRepository dependencyRepository,
            TaskRepository taskRepository,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository,
            CriticalPathService criticalPathService
    ) {
        this.dependencyRepository = dependencyRepository;
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.criticalPathService = criticalPathService;
    }

    @Transactional
    public DependencyResponse createDependency(UUID sourceTaskId, DependencyRequest request, String userEmail) {
        User currentUser = getUserByEmail(userEmail);

        Task sourceTask = taskRepository.findById(sourceTaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Source task not found with id: " + sourceTaskId));

        Task targetTask = taskRepository.findById(request.getTargetTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Target task not found with id: " + request.getTargetTaskId()));

        // Both tasks must belong to the same project
        if (!sourceTask.getProject().getId().equals(targetTask.getProject().getId())) {
            throw new BusinessRuleViolationException(
                    "CROSS_PROJECT_DEPENDENCY",
                    "Cannot create dependency between tasks belonging to different projects"
            );
        }

        UUID projectId = sourceTask.getProject().getId();
        validateProjectAccess(projectId, currentUser);

        // Self-dependency check
        if (sourceTaskId.equals(request.getTargetTaskId())) {
            throw new BusinessRuleViolationException(
                    "SELF_DEPENDENCY",
                    "A task cannot depend on itself (circular dependency)"
            );
        }

        // Duplicate edge check
        if (dependencyRepository.existsBySourceTaskIdAndTargetTaskId(sourceTaskId, request.getTargetTaskId())) {
            throw new BusinessRuleViolationException(
                    "DUPLICATE_DEPENDENCY",
                    "Dependency already exists from task '" + sourceTask.getTitle() + "' to '" + targetTask.getTitle() + "'"
            );
        }

        // Cycle detection:
        // Load all existing dependencies for this project
        List<Dependency> existingDeps = dependencyRepository.findAllByProjectId(projectId);
        Map<UUID, Set<UUID>> adjacencyList = new HashMap<>();
        for (Dependency dep : existingDeps) {
            adjacencyList.computeIfAbsent(dep.getSourceTask().getId(), k -> new HashSet<>())
                    .add(dep.getTargetTask().getId());
        }

        // Check if adding sourceTaskId -> targetTaskId creates a cycle
        Optional<List<UUID>> cycle = GraphCycleDetector.detectCycleOnAddEdge(
                adjacencyList,
                sourceTaskId,
                request.getTargetTaskId()
        );

        if (cycle.isPresent()) {
            List<String> cycleTaskTitles = cycle.get().stream()
                    .map(id -> {
                        if (id.equals(sourceTaskId)) return sourceTask.getTitle();
                        if (id.equals(request.getTargetTaskId())) return targetTask.getTitle();
                        return taskRepository.findById(id).map(Task::getTitle).orElse(id.toString());
                    })
                    .collect(Collectors.toList());

            String cycleChain = String.join(" -> ", cycleTaskTitles);
            throw new BusinessRuleViolationException(
                    "CIRCULAR_DEPENDENCY",
                    "Circular dependency detected! Adding this dependency would create a cycle: " + cycleChain
            );
        }

        // Save new dependency
        Dependency dependency = new Dependency(sourceTask, targetTask, request.getType());
        Dependency saved = dependencyRepository.save(dependency);
        log.info("Created dependency {} -> {} (type: {}) by user {}", sourceTaskId, request.getTargetTaskId(), request.getType(), currentUser.getEmail());
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<DependencyResponse> getTaskDependencies(UUID taskId, String userEmail) {
        User currentUser = getUserByEmail(userEmail);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        validateProjectAccess(task.getProject().getId(), currentUser);

        return dependencyRepository.findAllByTaskId(taskId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteDependency(UUID taskId, UUID dependencyId, String userEmail) {
        User currentUser = getUserByEmail(userEmail);

        Dependency dependency = dependencyRepository.findById(dependencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Dependency not found with id: " + dependencyId));

        if (!dependency.getSourceTask().getId().equals(taskId) && !dependency.getTargetTask().getId().equals(taskId)) {
            throw new ResourceNotFoundException("Dependency " + dependencyId + " does not belong to task " + taskId);
        }

        validateProjectAccess(dependency.getSourceTask().getProject().getId(), currentUser);

        dependencyRepository.delete(dependency);
        log.info("Deleted dependency {} for task {} by user {}", dependencyId, taskId, currentUser.getEmail());
    }

    @Transactional(readOnly = true)
    public DependencyGraphResponse getProjectDependencyGraph(UUID projectId, String userEmail) {
        User currentUser = getUserByEmail(userEmail);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        validateProjectAccess(projectId, currentUser);

        List<Task> tasks = taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        List<Dependency> dependencies = dependencyRepository.findAllByProjectId(projectId);

        List<GraphNodeDto> nodes = tasks.stream()
                .map(t -> new GraphNodeDto(
                        t.getId(),
                        t.getTitle(),
                        t.getStatus(),
                        t.getPriority(),
                        t.getAssignee() != null ? t.getAssignee().getId() : null,
                        t.getAssignee() != null ? t.getAssignee().getFullName() : null,
                        t.getDueDate(),
                        t.getEstimateHours() != null ? t.getEstimateHours().doubleValue() : null,
                        t.getEpic() != null ? t.getEpic().getId() : null,
                        t.getEpic() != null ? t.getEpic().getTitle() : null
                ))
                .collect(Collectors.toList());

        List<GraphEdgeDto> edges = dependencies.stream()
                .map(d -> new GraphEdgeDto(
                        d.getId(),
                        d.getSourceTask().getId(),
                        d.getTargetTask().getId(),
                        d.getType()
                ))
                .collect(Collectors.toList());

        // Calculate deterministic critical path
        CriticalPathResult cpResult = criticalPathService.calculateCriticalPath(nodes, edges);
        Set<UUID> cpNodeIds = new HashSet<>(cpResult.getPathTaskIds());
        Set<UUID> cpEdgeIds = new HashSet<>(cpResult.getPathEdgeIds());

        for (GraphNodeDto node : nodes) {
            node.setCriticalPath(cpNodeIds.contains(node.getId()));
        }
        for (GraphEdgeDto edge : edges) {
            edge.setCriticalPath(cpEdgeIds.contains(edge.getId()));
        }

        DependencyGraphResponse response = new DependencyGraphResponse(projectId, nodes, edges);
        response.setCriticalPathTaskIds(cpResult.getPathTaskIds());
        response.setCriticalPathEdgeIds(cpResult.getPathEdgeIds());
        response.setCriticalPathDuration(cpResult.getTotalDuration());

        return response;
    }

    @Transactional(readOnly = true)
    public CriticalPathResult getProjectCriticalPath(UUID projectId, String userEmail) {
        DependencyGraphResponse graph = getProjectDependencyGraph(projectId, userEmail);
        return new CriticalPathResult(
                graph.getCriticalPathTaskIds(),
                graph.getCriticalPathEdgeIds(),
                graph.getCriticalPathDuration() != null ? graph.getCriticalPathDuration() : 0.0
        );
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private void validateProjectAccess(UUID projectId, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }
        boolean isMember = projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId()).isPresent();
        if (!isMember) {
            throw new AccessDeniedException("User is not a member of project " + projectId);
        }
    }

    private DependencyResponse mapToResponse(Dependency d) {
        return new DependencyResponse(
                d.getId(),
                d.getSourceTask().getId(),
                d.getSourceTask().getTitle(),
                d.getTargetTask().getId(),
                d.getTargetTask().getTitle(),
                d.getType(),
                d.getCreatedAt()
        );
    }
}
