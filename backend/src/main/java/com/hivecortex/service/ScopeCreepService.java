package com.hivecortex.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.ai.GeminiClient;
import com.hivecortex.ai.StructuredOutputService;
import com.hivecortex.dto.ScopeCreepResponse;
import com.hivecortex.entity.Project;
import com.hivecortex.entity.ProjectBaseline;
import com.hivecortex.entity.Role;
import com.hivecortex.entity.Task;
import com.hivecortex.entity.User;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.ProjectBaselineRepository;
import com.hivecortex.repository.ProjectMemberRepository;
import com.hivecortex.repository.ProjectRepository;
import com.hivecortex.repository.TaskRepository;
import com.hivecortex.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class ScopeCreepService {

    private static final Logger log = LoggerFactory.getLogger(ScopeCreepService.class);

    private final ProjectRepository projectRepository;
    private final ProjectBaselineRepository projectBaselineRepository;
    private final TaskRepository taskRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final GeminiClient geminiClient;
    private final StructuredOutputService structuredOutputService;
    private final ObjectMapper objectMapper;

    public ScopeCreepService(
            ProjectRepository projectRepository,
            ProjectBaselineRepository projectBaselineRepository,
            TaskRepository taskRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository,
            GeminiClient geminiClient,
            StructuredOutputService structuredOutputService
    ) {
        this.projectRepository = projectRepository;
        this.projectBaselineRepository = projectBaselineRepository;
        this.taskRepository = taskRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.geminiClient = geminiClient;
        this.structuredOutputService = structuredOutputService;
        this.objectMapper = new ObjectMapper();
    }

    @Transactional
    public ProjectBaseline captureBaseline(UUID projectId, String snapshotName, String userEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        validateProjectManagerAccess(project.getId(), currentUser);

        List<Task> tasks = taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        int taskCount = tasks.size();
        double estimateHours = tasks.stream()
                .filter(t -> t.getEstimateHours() != null && t.getEstimateHours() > 0)
                .mapToDouble(Task::getEstimateHours)
                .sum();

        String name = (snapshotName != null && !snapshotName.isBlank()) ? snapshotName.trim() : "Baseline Snapshot " + new Date();
        ProjectBaseline baseline = new ProjectBaseline(project, name, taskCount, estimateHours, currentUser);
        ProjectBaseline saved = projectBaselineRepository.save(baseline);

        log.info("Captured baseline snapshot {} for project {}: taskCount={}, estimateHours={}",
                saved.getId(), projectId, taskCount, estimateHours);

        return saved;
    }

    @Transactional(readOnly = true)
    public ScopeCreepResponse detectScopeCreep(UUID projectId, String userEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        validateProjectAccess(project.getId(), currentUser);

        // Find initial/earliest baseline
        Optional<ProjectBaseline> baselineOpt = projectBaselineRepository.findFirstByProjectIdOrderByCapturedAtAsc(projectId);
        if (baselineOpt.isEmpty()) {
            return ScopeCreepResponse.notMeasurable(project.getId(), project.getName());
        }

        ProjectBaseline baseline = baselineOpt.get();
        List<Task> currentTasks = taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        int currentTaskCount = currentTasks.size();
        double currentEstimateHours = currentTasks.stream()
                .filter(t -> t.getEstimateHours() != null && t.getEstimateHours() > 0)
                .mapToDouble(Task::getEstimateHours)
                .sum();

        int addedTasks = Math.max(0, currentTaskCount - baseline.getBaselineTaskCount());
        double addedHours = Math.max(0.0, currentEstimateHours - baseline.getBaselineTotalEstimateHours());

        double taskGrowth = baseline.getBaselineTaskCount() > 0
                ? ((double) addedTasks / baseline.getBaselineTaskCount()) * 100.0
                : 0.0;
        double hourGrowth = baseline.getBaselineTotalEstimateHours() > 0
                ? (addedHours / baseline.getBaselineTotalEstimateHours()) * 100.0
                : 0.0;

        double taskGrowthPercent = Math.round(taskGrowth * 10.0) / 10.0;
        double estimateGrowthPercent = Math.round(hourGrowth * 10.0) / 10.0;

        // Determine scope creep threshold (e.g. >20% growth is creep)
        boolean creepDetected = taskGrowthPercent >= 20.0 || estimateGrowthPercent >= 20.0;
        String severity = "LOW";
        if (taskGrowthPercent >= 50.0 || estimateGrowthPercent >= 50.0) {
            severity = "HIGH";
        } else if (creepDetected) {
            severity = "MEDIUM";
        }

        String explanation = creepDetected
                ? String.format("Scope creep detected: project scope has expanded by %d task(s) (+%.1f%%) and %.1f estimate hour(s) (+%.1f%%) above the approved baseline (%d tasks, %.1f hours).",
                addedTasks, taskGrowthPercent, addedHours, estimateGrowthPercent, baseline.getBaselineTaskCount(), baseline.getBaselineTotalEstimateHours())
                : String.format("Project scope remains aligned with the baseline (+%d tasks, +%.1f%% growth).", addedTasks, taskGrowthPercent);

        String recommendation = creepDetected
                ? "Conduct a scope re-negotiation or establish an updated baseline to reflect expanded deliverables."
                : "Scope growth is within acceptable variance thresholds.";

        ScopeCreepResponse response = new ScopeCreepResponse();
        response.setProjectId(project.getId());
        response.setProjectName(project.getName());
        response.setMeasurable(true);
        response.setScopeCreepDetected(creepDetected);
        response.setSeverity(severity);
        response.setBaselineTaskCount(baseline.getBaselineTaskCount());
        response.setBaselineEstimateHours(baseline.getBaselineTotalEstimateHours());
        response.setCurrentTaskCount(currentTaskCount);
        response.setCurrentEstimateHours(currentEstimateHours);
        response.setAddedTaskCount(addedTasks);
        response.setAddedEstimateHours(addedHours);
        response.setTaskGrowthPercent(taskGrowthPercent);
        response.setEstimateGrowthPercent(estimateGrowthPercent);
        response.setBaselineCapturedAt(baseline.getCapturedAt());
        response.setAiExplanation(explanation);
        response.setAiRecommendation(recommendation);

        return response;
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

    private void validateProjectManagerAccess(UUID projectId, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }
        boolean isPm = projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId())
                .map(pm -> "PROJECT_MANAGER".equalsIgnoreCase(pm.getProjectRole()) || "PM".equalsIgnoreCase(pm.getProjectRole()))
                .orElse(false);
        if (!isPm) {
            throw new AccessDeniedException("Only Project Managers can capture baselines.");
        }
    }
}
