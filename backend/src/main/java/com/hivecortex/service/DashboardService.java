package com.hivecortex.service;

import com.hivecortex.dto.DashboardResponse;
import com.hivecortex.dto.DashboardResponse.TaskSummaryDto;
import com.hivecortex.dto.HealthScoreResponse;
import com.hivecortex.entity.*;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskRepository taskRepository;
    private final MilestoneRepository milestoneRepository;
    private final UserRepository userRepository;

    public DashboardService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            TaskRepository taskRepository,
            MilestoneRepository milestoneRepository,
            UserRepository userRepository
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.taskRepository = taskRepository;
        this.milestoneRepository = milestoneRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getProjectDashboard(UUID projectId, String userEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = getUserByEmail(userEmail);
        validateProjectAccess(projectId, currentUser);

        LocalDate today = LocalDate.now();
        LocalDate sevenDaysLater = today.plusDays(7);

        // Fetch tasks and milestones for project
        List<Task> tasks = taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        List<Milestone> milestones = milestoneRepository.findByProjectIdOrderByCreatedAtAsc(projectId);

        // 1. Task counts by status
        Map<String, Long> taskCountsByStatus = new LinkedHashMap<>();
        for (TaskStatus status : TaskStatus.values()) {
            taskCountsByStatus.put(status.name(), 0L);
        }
        for (Task t : tasks) {
            String statusKey = t.getStatus().name();
            taskCountsByStatus.put(statusKey, taskCountsByStatus.getOrDefault(statusKey, 0L) + 1);
        }
        long totalTasks = tasks.size();
        long completedTasks = taskCountsByStatus.getOrDefault(TaskStatus.DONE.name(), 0L);
        long blockedTasks = taskCountsByStatus.getOrDefault(TaskStatus.BLOCKED.name(), 0L);

        // 2. Overdue tasks: dueDate < today AND status != DONE
        List<TaskSummaryDto> overdueTasks = tasks.stream()
                .filter(t -> t.getDueDate() != null && t.getDueDate().isBefore(today) && t.getStatus() != TaskStatus.DONE)
                .map(this::mapToSummaryDto)
                .collect(Collectors.toList());
        long overdueTasksCount = overdueTasks.size();

        // 3. Tasks due in next 7 days: dueDate >= today AND dueDate <= today + 7 AND status != DONE
        List<TaskSummaryDto> tasksDueNext7Days = tasks.stream()
                .filter(t -> t.getDueDate() != null
                        && !t.getDueDate().isBefore(today)
                        && !t.getDueDate().isAfter(sevenDaysLater)
                        && t.getStatus() != TaskStatus.DONE)
                .map(this::mapToSummaryDto)
                .collect(Collectors.toList());
        long tasksDueNext7DaysCount = tasksDueNext7Days.size();

        // 4. Milestone progress
        long totalMilestones = milestones.size();
        long completedMilestones = milestones.stream()
                .filter(m -> m.getStatus() == MilestoneStatus.COMPLETED)
                .count();
        long delayedOrAtRiskMilestones = milestones.stream()
                .filter(m -> m.getStatus() == MilestoneStatus.DELAYED || m.getStatus() == MilestoneStatus.AT_RISK)
                .count();

        double milestoneCompletionPercentage = (totalMilestones > 0)
                ? Math.round(((double) completedMilestones / totalMilestones) * 10000.0) / 100.0
                : 0.0;

        // 5. Calculate Health Score
        HealthScoreCalculator.HealthScoreInput input = new HealthScoreCalculator.HealthScoreInput(
                totalTasks,
                completedTasks,
                overdueTasksCount,
                blockedTasks,
                totalMilestones,
                delayedOrAtRiskMilestones,
                0.0 // Placeholder pending Prompt 022 workload analysis
        );
        HealthScoreCalculator.HealthScoreResult result = HealthScoreCalculator.calculate(input);

        HealthScoreResponse healthScoreResponse = new HealthScoreResponse(
                projectId,
                result.score(),
                result.status(),
                result.overduePenalty(),
                result.blockedPenalty(),
                result.milestoneDelayPenalty(),
                result.workloadImbalancePenalty(),
                result.factors()
        );

        return new DashboardResponse(
                projectId,
                project.getName(),
                taskCountsByStatus,
                totalTasks,
                overdueTasksCount,
                overdueTasks,
                tasksDueNext7DaysCount,
                tasksDueNext7Days,
                totalMilestones,
                completedMilestones,
                milestoneCompletionPercentage,
                healthScoreResponse
        );
    }

    @Transactional(readOnly = true)
    public HealthScoreResponse getProjectHealthScore(UUID projectId, String userEmail) {
        DashboardResponse dashboard = getProjectDashboard(projectId, userEmail);
        return dashboard.getHealthScore();
    }

    private TaskSummaryDto mapToSummaryDto(Task t) {
        return new TaskSummaryDto(
                t.getId(),
                t.getTitle(),
                t.getStatus(),
                t.getPriority(),
                t.getDueDate(),
                t.getAssignee() != null ? t.getAssignee().getFullName() : null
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
}
