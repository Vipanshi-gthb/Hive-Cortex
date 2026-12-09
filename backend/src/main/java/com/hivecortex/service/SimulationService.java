package com.hivecortex.service;

import com.hivecortex.ai.SimulationNarrationService;
import com.hivecortex.dto.*;
import com.hivecortex.dto.SimulationResult.ShiftedMilestoneDto;
import com.hivecortex.dto.SimulationResult.ShiftedTaskDto;
import com.hivecortex.entity.*;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Deterministic Dependency Propagation Simulation (Prompt 040).
 * All date shifts and downstream milestone impacts are calculated deterministically without AI.
 */
@Service
@Transactional(readOnly = true)
public class SimulationService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskRepository taskRepository;
    private final MilestoneRepository milestoneRepository;
    private final DependencyRepository dependencyRepository;
    private final UserRepository userRepository;
    private final CriticalPathService criticalPathService;
    private final SimulationNarrationService simulationNarrationService;

    public SimulationService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            TaskRepository taskRepository,
            MilestoneRepository milestoneRepository,
            DependencyRepository dependencyRepository,
            UserRepository userRepository,
            CriticalPathService criticalPathService,
            SimulationNarrationService simulationNarrationService
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.taskRepository = taskRepository;
        this.milestoneRepository = milestoneRepository;
        this.dependencyRepository = dependencyRepository;
        this.userRepository = userRepository;
        this.criticalPathService = criticalPathService;
        this.simulationNarrationService = simulationNarrationService;
    }

    public SimulationResult simulate(UUID projectId, SimulationRequest request, String userEmail) {
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        validateSimulationAccess(projectId, currentUser);

        List<Task> tasks = taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        List<Milestone> milestones = milestoneRepository.findByProjectIdOrderByCreatedAtAsc(projectId);
        List<Dependency> dependencies = dependencyRepository.findAllByProjectId(projectId);
        List<ProjectMember> members = projectMemberRepository.findByProjectId(projectId);

        SimulationResult result = runDeterministicSimulation(
                project,
                tasks,
                milestones,
                dependencies,
                members,
                request,
                LocalDate.now()
        );

        if (request.isIncludeAiNarration()) {
            simulationNarrationService.attachNarration(result);
        }

        return result;
    }

    /**
     * Pure deterministic graph propagation engine (unit-testable independent of Spring/HTTP/AI).
     */
    public SimulationResult runDeterministicSimulation(
            Project project,
            List<Task> tasks,
            List<Milestone> milestones,
            List<Dependency> dependencies,
            List<ProjectMember> members,
            SimulationRequest request,
            LocalDate referenceDate
    ) {
        if (request == null || request.getDelayDays() < 1) {
            throw new IllegalArgumentException("delayDays must be at least 1.");
        }

        String scenarioType = request.getScenarioType() != null
                ? request.getScenarioType().trim().toUpperCase(Locale.ROOT)
                : "MEMBER_UNAVAILABLE";

        int delayDays = request.getDelayDays();
        Set<UUID> directHitTaskIds = new LinkedHashSet<>();
        String scenarioSummary;

        if ("MEMBER_UNAVAILABLE".equals(scenarioType)) {
            if (request.getMemberId() == null) {
                throw new IllegalArgumentException("memberId is required for MEMBER_UNAVAILABLE simulation.");
            }
            ProjectMember targetMember = members.stream()
                    .filter(m -> m.getUser().getId().equals(request.getMemberId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "User " + request.getMemberId() + " is not a member of this project."
                    ));
            for (Task t : tasks) {
                if (t.getStatus() != TaskStatus.DONE
                        && t.getAssignee() != null
                        && t.getAssignee().getId().equals(targetMember.getUser().getId())) {
                    directHitTaskIds.add(t.getId());
                }
            }
            scenarioSummary = String.format("Member %s unavailable for %d day(s).",
                    targetMember.getUser().getFullName(), delayDays);
        } else if ("TASK_DELAY".equals(scenarioType)) {
            if (request.getTaskId() == null) {
                throw new IllegalArgumentException("taskId is required for TASK_DELAY simulation.");
            }
            Task targetTask = tasks.stream()
                    .filter(t -> t.getId().equals(request.getTaskId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Task " + request.getTaskId() + " does not belong to this project."
                    ));
            if (targetTask.getStatus() != TaskStatus.DONE) {
                directHitTaskIds.add(targetTask.getId());
            }
            scenarioSummary = String.format("Task '%s' delayed by %d day(s).",
                    targetTask.getTitle(), delayDays);
        } else {
            throw new IllegalArgumentException("Unsupported scenarioType: " + scenarioType);
        }

        // Compute baseline critical path
        List<GraphNodeDto> graphNodes = tasks.stream()
                .map(t -> new GraphNodeDto(
                        t.getId(), t.getTitle(), t.getStatus(), t.getPriority(),
                        t.getAssignee() != null ? t.getAssignee().getId() : null,
                        t.getAssignee() != null ? t.getAssignee().getFullName() : null,
                        t.getDueDate(),
                        t.getEstimateHours(),
                        t.getEpic() != null ? t.getEpic().getId() : null,
                        t.getEpic() != null ? t.getEpic().getTitle() : null
                ))
                .toList();
        List<GraphEdgeDto> graphEdges = dependencies.stream()
                .map(d -> new GraphEdgeDto(d.getId(), d.getSourceTask().getId(), d.getTargetTask().getId(), d.getType()))
                .toList();

        CriticalPathResult baselineCp = criticalPathService.calculateCriticalPath(graphNodes, graphEdges);
        Set<UUID> cpTaskIds = new HashSet<>(baselineCp.getPathTaskIds());

        // Map task metadata and baseline due dates
        Map<UUID, Task> taskMap = new LinkedHashMap<>();
        Map<UUID, LocalDate> originalDue = new HashMap<>();
        Map<UUID, LocalDate> projectedDue = new HashMap<>();
        Map<UUID, String> shiftReasons = new HashMap<>();

        for (Task t : tasks) {
            taskMap.put(t.getId(), t);
            LocalDate base = t.getDueDate() != null ? t.getDueDate() : referenceDate;
            originalDue.put(t.getId(), base);
            projectedDue.put(t.getId(), base);
        }

        // Apply direct shift
        for (UUID hitId : directHitTaskIds) {
            LocalDate shifted = originalDue.get(hitId).plusDays(delayDays);
            projectedDue.put(hitId, shifted);
            shiftReasons.put(hitId, "Direct impact (" + scenarioType + ")");
        }

        // Build BLOCKS adjacency & topological order
        Map<UUID, List<UUID>> blocksAdj = new HashMap<>();
        Map<UUID, Integer> inDegree = new HashMap<>();
        for (UUID id : taskMap.keySet()) {
            blocksAdj.put(id, new ArrayList<>());
            inDegree.put(id, 0);
        }
        for (Dependency d : dependencies) {
            if (d.getType() == DependencyType.BLOCKS) {
                UUID u = d.getSourceTask().getId();
                UUID v = d.getTargetTask().getId();
                if (taskMap.containsKey(u) && taskMap.containsKey(v)) {
                    blocksAdj.get(u).add(v);
                    inDegree.put(v, inDegree.get(v) + 1);
                }
            }
        }

        Queue<UUID> queue = new ArrayDeque<>();
        for (Map.Entry<UUID, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }
        List<UUID> topo = new ArrayList<>();
        while (!queue.isEmpty()) {
            UUID u = queue.poll();
            topo.add(u);
            for (UUID v : blocksAdj.get(u)) {
                int deg = inDegree.get(v) - 1;
                inDegree.put(v, deg);
                if (deg == 0) {
                    queue.add(v);
                }
            }
        }
        for (UUID id : taskMap.keySet()) {
            if (!topo.contains(id)) {
                topo.add(id);
            }
        }

        // Propagate downstream delays through BLOCKS chains
        for (UUID u : topo) {
            long uShift = ChronoUnit.DAYS.between(originalDue.get(u), projectedDue.get(u));
            if (uShift <= 0) {
                continue;
            }
            LocalDate uProjectedEnd = projectedDue.get(u);
            Task sourceTask = taskMap.get(u);

            for (UUID v : blocksAdj.get(u)) {
                Task targetTask = taskMap.get(v);
                if (targetTask.getStatus() == TaskStatus.DONE) {
                    continue;
                }
                long durationDays = estimateDurationDays(targetTask);
                LocalDate minRequiredEnd = uProjectedEnd.plusDays(durationDays);
                LocalDate currentV = projectedDue.get(v);

                if (minRequiredEnd.isAfter(currentV)) {
                    projectedDue.put(v, minRequiredEnd);
                    shiftReasons.put(v, "Blocked by '" + sourceTask.getTitle() + "'");
                }
            }
        }

        // Collect shifted tasks
        List<ShiftedTaskDto> affectedTasks = new ArrayList<>();
        for (Task t : tasks) {
            LocalDate orig = originalDue.get(t.getId());
            LocalDate proj = projectedDue.get(t.getId());
            long shift = ChronoUnit.DAYS.between(orig, proj);
            if (shift > 0) {
                affectedTasks.add(new ShiftedTaskDto(
                        t.getId(),
                        t.getTitle(),
                        t.getAssignee() != null ? t.getAssignee().getFullName() : "Unassigned",
                        cpTaskIds.contains(t.getId()),
                        t.getDueDate() != null ? t.getDueDate() : orig,
                        proj,
                        shift,
                        shiftReasons.get(t.getId())
                ));
            }
        }

        // Compute affected milestones
        Map<UUID, LocalDate> milestoneMaxProjected = new HashMap<>();
        for (Task t : tasks) {
            if (t.getMilestone() != null && t.getStatus() != TaskStatus.DONE) {
                UUID mId = t.getMilestone().getId();
                LocalDate tProj = projectedDue.get(t.getId());
                if (ChronoUnit.DAYS.between(originalDue.get(t.getId()), tProj) > 0) {
                    LocalDate existing = milestoneMaxProjected.get(mId);
                    if (existing == null || tProj.isAfter(existing)) {
                        milestoneMaxProjected.put(mId, tProj);
                    }
                }
            }
        }

        List<ShiftedMilestoneDto> affectedMilestones = new ArrayList<>();
        for (Milestone m : milestones) {
            LocalDate maxTaskProj = milestoneMaxProjected.get(m.getId());
            LocalDate origTarget = m.getTargetDate() != null ? m.getTargetDate() : referenceDate;
            if (maxTaskProj != null && maxTaskProj.isAfter(origTarget)) {
                long mShift = ChronoUnit.DAYS.between(origTarget, maxTaskProj);
                affectedMilestones.add(new ShiftedMilestoneDto(
                        m.getId(),
                        m.getTitle(),
                        origTarget,
                        maxTaskProj,
                        mShift
                ));
            }
        }

        // Simulated critical path effective duration addition (extra hours from delay on CP tasks)
        long maxCpShiftDays = affectedTasks.stream()
                .filter(ShiftedTaskDto::isCriticalPath)
                .mapToLong(ShiftedTaskDto::getShiftDays)
                .max()
                .orElse(0L);
        double simulatedCpDuration = baselineCp.getTotalDuration() + (maxCpShiftDays * 8.0);

        SimulationResult result = new SimulationResult();
        result.setProjectId(project.getId());
        result.setProjectName(project.getName());
        result.setScenarioType(scenarioType);
        result.setScenarioSummary(scenarioSummary);
        result.setDelayDays(delayDays);
        result.setAffectedTasks(affectedTasks);
        result.setAffectedMilestones(affectedMilestones);
        result.setBaselineCriticalPathDuration(baselineCp.getTotalDuration());
        result.setSimulatedCriticalPathDuration(simulatedCpDuration);
        result.setAiAvailable(false);
        return result;
    }

    private long estimateDurationDays(Task task) {
        if (task.getEstimateHours() == null || task.getEstimateHours() <= 0) {
            return 1L;
        }
        return Math.max(1L, (long) Math.ceil(task.getEstimateHours() / 8.0));
    }

    private void validateSimulationAccess(UUID projectId, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }
        if (projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId()).isEmpty()) {
            throw new AccessDeniedException("User is not a member of project " + projectId);
        }
    }
}
