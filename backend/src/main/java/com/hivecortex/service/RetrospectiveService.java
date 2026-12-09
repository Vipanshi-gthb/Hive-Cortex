package com.hivecortex.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.ai.AiIntelligenceService;
import com.hivecortex.ai.AiRetrospectiveService;
import com.hivecortex.dto.*;
import com.hivecortex.entity.*;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Aggregates project/sprint telemetry into a single evidence bundle and orchestrates
 * evidence-grounded Retrospective Report generation and history persistence (Prompt 042).
 */
@Service
public class RetrospectiveService {

    private static final int MIN_TASKS_FOR_RETROSPECTIVE = 2;

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final SprintRepository sprintRepository;
    private final TaskRepository taskRepository;
    private final DependencyRepository dependencyRepository;
    private final ProjectBaselineRepository projectBaselineRepository;
    private final MeetingRepository meetingRepository;
    private final MeetingExtractedChangeRepository meetingChangeRepository;
    private final RetrospectiveReportRepository retrospectiveReportRepository;
    private final UserRepository userRepository;
    private final DashboardService dashboardService;
    private final WorkloadAnalysisService workloadAnalysisService;
    private final AiRetrospectiveService aiRetrospectiveService;
    private final ObjectMapper objectMapper;

    public RetrospectiveService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            SprintRepository sprintRepository,
            TaskRepository taskRepository,
            DependencyRepository dependencyRepository,
            ProjectBaselineRepository projectBaselineRepository,
            MeetingRepository meetingRepository,
            MeetingExtractedChangeRepository meetingChangeRepository,
            RetrospectiveReportRepository retrospectiveReportRepository,
            UserRepository userRepository,
            DashboardService dashboardService,
            WorkloadAnalysisService workloadAnalysisService,
            AiRetrospectiveService aiRetrospectiveService
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.sprintRepository = sprintRepository;
        this.taskRepository = taskRepository;
        this.dependencyRepository = dependencyRepository;
        this.projectBaselineRepository = projectBaselineRepository;
        this.meetingRepository = meetingRepository;
        this.meetingChangeRepository = meetingChangeRepository;
        this.retrospectiveReportRepository = retrospectiveReportRepository;
        this.userRepository = userRepository;
        this.dashboardService = dashboardService;
        this.workloadAnalysisService = workloadAnalysisService;
        this.aiRetrospectiveService = aiRetrospectiveService;
        this.objectMapper = new ObjectMapper();
    }

    @Transactional
    public RetrospectiveReport generateRetrospective(UUID projectId, UUID sprintId, String userEmail) {
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        validateAccess(projectId, currentUser);

        Sprint sprint = null;
        String scopeLabel;
        List<Task> allProjectTasks = taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        List<Task> scopedTasks;

        if (sprintId != null) {
            sprint = sprintRepository.findByIdAndProjectId(sprintId, projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Sprint not found in project: " + sprintId));
            scopeLabel = "Sprint: " + sprint.getName();
            UUID targetSprintId = sprint.getId();
            scopedTasks = allProjectTasks.stream()
                    .filter(t -> t.getSprint() != null && t.getSprint().getId().equals(targetSprintId))
                    .toList();
        } else {
            scopeLabel = "Project-Wide: " + project.getName();
            scopedTasks = allProjectTasks;
        }

        List<Meeting> meetings = meetingRepository.findByProjectIdOrderByProcessedAtDesc(projectId);

        // Insufficient data check (never fabricate generic filler for empty/unstarted sprints/projects)
        long completedCount = scopedTasks.stream().filter(t -> t.getStatus() == TaskStatus.DONE).count();
        if (scopedTasks.size() < MIN_TASKS_FOR_RETROSPECTIVE && completedCount == 0 && meetings.isEmpty()) {
            RetrospectiveReport insufficient = new RetrospectiveReport();
            insufficient.setProjectId(projectId);
            insufficient.setSprintId(sprintId);
            insufficient.setScopeLabel(scopeLabel);
            insufficient.setSufficientData(false);
            insufficient.setAiAvailable(false);
            insufficient.setGeneratedAt(LocalDateTime.now());
            insufficient.setExecutiveSummary(
                    "Not enough data for a meaningful retrospective. Track at least two tasks or completed deliverables in this window first."
            );
            RetrospectiveReport.EvidenceSummary emptySummary = new RetrospectiveReport.EvidenceSummary();
            emptySummary.setTotalTasks(scopedTasks.size());
            insufficient.setEvidenceSummary(emptySummary);
            return insufficient;
        }

        LocalDate today = LocalDate.now();
        List<Task> delayedTasks = scopedTasks.stream()
                .filter(t -> t.getStatus() != TaskStatus.DONE && t.getDueDate() != null && t.getDueDate().isBefore(today))
                .toList();
        List<Task> blockedTasks = scopedTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.BLOCKED)
                .toList();
        List<Task> completedTasks = scopedTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE)
                .toList();

        List<Dependency> dependencies = dependencyRepository.findAllByProjectId(projectId);
        Set<UUID> scopedIds = scopedTasks.stream().map(Task::getId).collect(Collectors.toSet());
        List<String> blockerChains = new ArrayList<>();
        for (Dependency d : dependencies) {
            if (d.getType() == DependencyType.BLOCKS
                    && (scopedIds.contains(d.getSourceTask().getId()) || scopedIds.contains(d.getTargetTask().getId()))
                    && d.getSourceTask().getStatus() != TaskStatus.DONE) {
                blockerChains.add(String.format("'%s' (%s) blocks '%s' (%s)",
                        d.getSourceTask().getTitle(),
                        d.getSourceTask().getStatus(),
                        d.getTargetTask().getTitle(),
                        d.getTargetTask().getStatus()));
            }
        }

        DashboardResponse dashboard = dashboardService.getProjectDashboard(projectId, userEmail);
        WorkloadAnalysisResponse workload = workloadAnalysisService.getProjectWorkload(projectId, userEmail);

        List<String> overloadedMembers = workload.getMembers().stream()
                .filter(m -> "OVERLOADED".equals(m.getWorkloadStatus()))
                .map(m -> String.format("%s (%d active tasks, %.1fh estimated)",
                        m.getFullName(), m.getActiveTasksCount(), m.getTotalEstimatedHours()))
                .toList();

        int scopeAdded = 0;
        double scopeGrowth = 0.0;
        Optional<ProjectBaseline> baselineOpt = projectBaselineRepository.findFirstByProjectIdOrderByCapturedAtAsc(projectId);
        if (baselineOpt.isPresent()) {
            int baselineCount = baselineOpt.get().getBaselineTaskCount();
            scopeAdded = Math.max(0, allProjectTasks.size() - baselineCount);
            scopeGrowth = baselineCount > 0 ? Math.round(((double) scopeAdded / baselineCount) * 1000.0) / 10.0 : 0.0;
        }

        int appliedMeetingChanges = 0;
        List<String> meetingSummaries = new ArrayList<>();
        for (Meeting m : meetings) {
            if (m.getSummary() != null && !m.getSummary().isBlank()) {
                meetingSummaries.add(m.getTitle() + ": " + m.getSummary());
            }
            for (MeetingExtractedChange ch : meetingChangeRepository.findByMeetingId(m.getId())) {
                if (ch.getStatus() == MeetingChangeStatus.APPLIED) {
                    appliedMeetingChanges++;
                }
            }
        }

        RetrospectiveReport.EvidenceSummary summary = new RetrospectiveReport.EvidenceSummary();
        summary.setTotalTasks(scopedTasks.size());
        summary.setCompletedTasks(completedTasks.size());
        summary.setDelayedTasks(delayedTasks.size());
        summary.setBlockedTasks(blockedTasks.size());
        summary.setScopeAddedTasks(scopeAdded);
        summary.setScopeGrowthPercent(scopeGrowth);
        summary.setOverloadedMembersCount(overloadedMembers.size());
        summary.setMeetingsCount(meetings.size());
        summary.setAppliedMeetingChangesCount(appliedMeetingChanges);
        summary.setHealthScore(dashboard.getHealthScore().getScore());

        List<String> delayedDetails = delayedTasks.stream()
                .map(t -> String.format("Task '%s' (assigned to %s, due %s, status %s)",
                        t.getTitle(),
                        t.getAssignee() != null ? t.getAssignee().getFullName() : "Unassigned",
                        t.getDueDate(),
                        t.getStatus()))
                .toList();

        Map<String, Object> evidenceBundle = new LinkedHashMap<>();
        evidenceBundle.put("scopeLabel", scopeLabel);
        evidenceBundle.put("healthScore", summary.getHealthScore());
        evidenceBundle.put("totalTasks", summary.getTotalTasks());
        evidenceBundle.put("completedTaskTitles", completedTasks.stream().map(Task::getTitle).toList());
        evidenceBundle.put("delayedTaskDetails", delayedDetails);
        evidenceBundle.put("blockedTaskTitles", blockedTasks.stream().map(Task::getTitle).toList());
        evidenceBundle.put("dependencyBlockers", blockerChains);
        evidenceBundle.put("overloadedMembers", overloadedMembers);
        evidenceBundle.put("scopeAddedTasks", scopeAdded);
        evidenceBundle.put("scopeGrowthPercent", scopeGrowth);
        evidenceBundle.put("meetingSummaries", meetingSummaries);
        evidenceBundle.put("appliedMeetingChangesCount", appliedMeetingChanges);

        RetrospectiveReport report = new RetrospectiveReport();
        report.setProjectId(projectId);
        report.setSprintId(sprintId);
        report.setScopeLabel(scopeLabel);
        report.setSufficientData(true);
        report.setEvidenceSummary(summary);

        aiRetrospectiveService.populateReport(report, evidenceBundle);

        // Persist generated report for history
        String payloadJson = serializeReportWithoutTimestamp(report);
        RetrospectiveReportEntity entity = new RetrospectiveReportEntity(
                project,
                sprint,
                scopeLabel,
                true,
                payloadJson,
                currentUser
        );
        entity = retrospectiveReportRepository.save(entity);
        report.setId(entity.getId());
        report.setGeneratedAt(entity.getGeneratedAt());

        return report;
    }

    @Transactional(readOnly = true)
    public List<RetrospectiveReport> listPastRetrospectives(UUID projectId, String userEmail) {
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        validateAccess(projectId, currentUser);

        return retrospectiveReportRepository.findByProjectIdOrderByGeneratedAtDesc(projectId)
                .stream()
                .map(this::deserializeEntity)
                .collect(Collectors.toList());
    }

    private String serializeReportWithoutTimestamp(RetrospectiveReport report) {
        try {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("aiAvailable", report.isAiAvailable());
            map.put("evidenceSummary", report.getEvidenceSummary());
            map.put("executiveSummary", report.getExecutiveSummary());
            map.put("wentWell", report.getWentWell());
            map.put("wentWrong", report.getWentWrong());
            map.put("bottlenecks", report.getBottlenecks());
            map.put("rootCauses", report.getRootCauses());
            map.put("workloadIssues", report.getWorkloadIssues());
            map.put("scopeIssues", report.getScopeIssues());
            map.put("lessonsLearned", report.getLessonsLearned());
            map.put("recommendations", report.getRecommendations());
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            return "{}";
        }
    }

    @SuppressWarnings("unchecked")
    private RetrospectiveReport deserializeEntity(RetrospectiveReportEntity entity) {
        RetrospectiveReport report = new RetrospectiveReport();
        report.setId(entity.getId());
        report.setProjectId(entity.getProject().getId());
        report.setSprintId(entity.getSprint() != null ? entity.getSprint().getId() : null);
        report.setScopeLabel(entity.getScopeLabel());
        report.setSufficientData(entity.isSufficientData());
        report.setGeneratedAt(entity.getGeneratedAt());

        try {
            Map<String, Object> map = objectMapper.readValue(entity.getReportPayload(), new TypeReference<>() {
            });
            report.setAiAvailable(Boolean.TRUE.equals(map.get("aiAvailable")));
            report.setExecutiveSummary((String) map.get("executiveSummary"));
            report.setWentWell((List<String>) map.get("wentWell"));
            report.setWentWrong((List<String>) map.get("wentWrong"));
            report.setBottlenecks((List<String>) map.get("bottlenecks"));
            report.setRootCauses((List<String>) map.get("rootCauses"));
            report.setWorkloadIssues((List<String>) map.get("workloadIssues"));
            report.setScopeIssues((List<String>) map.get("scopeIssues"));
            report.setLessonsLearned((List<String>) map.get("lessonsLearned"));
            report.setRecommendations((List<String>) map.get("recommendations"));
            if (map.get("evidenceSummary") != null) {
                report.setEvidenceSummary(objectMapper.convertValue(map.get("evidenceSummary"), RetrospectiveReport.EvidenceSummary.class));
            }
        } catch (Exception ignored) {
        }
        return report;
    }

    private void validateAccess(UUID projectId, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }
        if (projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId()).isEmpty()) {
            throw new AccessDeniedException("User is not a member of project " + projectId);
        }
    }
}
