package com.hivecortex.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.dto.*;
import com.hivecortex.dto.RiskInsightResponse.RiskCategoryInsight;
import com.hivecortex.entity.*;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import com.hivecortex.service.DashboardService;
import com.hivecortex.service.WorkloadAnalysisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AiIntelligenceService {

    private static final Logger log = LoggerFactory.getLogger(AiIntelligenceService.class);

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskRepository taskRepository;
    private final MilestoneRepository milestoneRepository;
    private final DependencyRepository dependencyRepository;
    private final ProjectBaselineRepository projectBaselineRepository;
    private final UserRepository userRepository;
    private final DashboardService dashboardService;
    private final WorkloadAnalysisService workloadAnalysisService;
    private final GeminiClient geminiClient;
    private final StructuredOutputService structuredOutputService;
    private final ObjectMapper objectMapper;

    public AiIntelligenceService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            TaskRepository taskRepository,
            MilestoneRepository milestoneRepository,
            DependencyRepository dependencyRepository,
            ProjectBaselineRepository projectBaselineRepository,
            UserRepository userRepository,
            DashboardService dashboardService,
            WorkloadAnalysisService workloadAnalysisService,
            GeminiClient geminiClient,
            StructuredOutputService structuredOutputService
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.taskRepository = taskRepository;
        this.milestoneRepository = milestoneRepository;
        this.dependencyRepository = dependencyRepository;
        this.projectBaselineRepository = projectBaselineRepository;
        this.userRepository = userRepository;
        this.dashboardService = dashboardService;
        this.workloadAnalysisService = workloadAnalysisService;
        this.geminiClient = geminiClient;
        this.structuredOutputService = structuredOutputService;
        this.objectMapper = new ObjectMapper();
    }

    @Transactional(readOnly = true)
    public RiskInsightResponse getProjectRisks(UUID projectId, String userEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        validateProjectAccess(projectId, currentUser);

        // 1. Gather deterministic metrics from DashboardService and WorkloadAnalysisService
        DashboardResponse dashboard = dashboardService.getProjectDashboard(projectId, userEmail);
        WorkloadAnalysisResponse workload = workloadAnalysisService.getProjectWorkload(projectId, userEmail);

        // 2. Gather remaining deterministic evidence across all 5 risk categories
        Map<String, DeterministicRiskCategoryData> categoryDataMap = computeDeterministicRiskCategories(project, dashboard, workload);

        // 3. Attempt Gemini AI explanation layer with evidence grounding
        boolean aiAvailable = false;
        String overallSummary = null;
        Map<String, AiRiskAnalysisResult.CategoryAiInsight> aiInsightsByCategory = new HashMap<>();

        if (geminiClient.isConfigured()) {
            try {
                AiRiskAnalysisResult aiResult = callGeminiForRiskExplanation(project.getName(), dashboard.getHealthScore(), categoryDataMap);
                if (aiResult != null) {
                    aiAvailable = true;
                    overallSummary = aiResult.getOverallSummary();
                    if (aiResult.getCategoryInsights() != null) {
                        for (AiRiskAnalysisResult.CategoryAiInsight insight : aiResult.getCategoryInsights()) {
                            if (insight.getCategory() != null) {
                                aiInsightsByCategory.put(insight.getCategory().toUpperCase(), insight);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("Gemini AI explanation failed for project {}. Degrading gracefully to deterministic evidence.", projectId, e);
                // In accordance with Prompt 027: Never fail the whole endpoint because of an AI outage.
            }
        } else {
            log.info("Gemini API key not configured. Using deterministic evidence and fallback explanation for project {}.", projectId);
        }

        // 4. Assemble final RiskCategoryInsight list for all 5 categories
        List<RiskCategoryInsight> categoryInsights = new ArrayList<>();
        List<String> categoryOrder = List.of("SCHEDULE", "WORKLOAD", "DEPENDENCY", "SCOPE", "COMPLETION");

        for (String catKey : categoryOrder) {
            DeterministicRiskCategoryData detData = categoryDataMap.get(catKey);
            AiRiskAnalysisResult.CategoryAiInsight aiInsight = aiInsightsByCategory.get(catKey);

            String severity = detData.defaultSeverity;
            double scoreImpact = detData.scoreImpact;
            String explanation = detData.fallbackExplanation;
            String recommendation = detData.fallbackRecommendation;
            List<String> evidenceRefs = new ArrayList<>(detData.evidence.keySet());

            if (aiInsight != null) {
                if (aiInsight.getSeverity() != null && !aiInsight.getSeverity().isBlank()) {
                    severity = aiInsight.getSeverity().toUpperCase();
                }
                if (aiInsight.getExplanation() != null && !aiInsight.getExplanation().isBlank()) {
                    explanation = aiInsight.getExplanation();
                }
                if (aiInsight.getRecommendation() != null && !aiInsight.getRecommendation().isBlank()) {
                    recommendation = aiInsight.getRecommendation();
                }
                if (aiInsight.getEvidenceItemReferences() != null && !aiInsight.getEvidenceItemReferences().isEmpty()) {
                    evidenceRefs = aiInsight.getEvidenceItemReferences();
                }
            } else if (!aiAvailable) {
                // If AI was unavailable, note this or retain deterministic fallback explanation
                if (overallSummary == null) {
                    overallSummary = "Deterministic risk analysis computed based on live project telemetry. AI natural language layer is currently unavailable.";
                }
            }

            categoryInsights.add(new RiskCategoryInsight(
                    catKey,
                    severity,
                    scoreImpact,
                    explanation,
                    recommendation,
                    evidenceRefs,
                    detData.evidence
            ));
        }

        if (overallSummary == null) {
            overallSummary = String.format("Project '%s' evaluated at %d/100 (%s). Telemetry analyzed across all 5 risk dimensions.",
                    project.getName(), dashboard.getHealthScore().getScore(), dashboard.getHealthScore().getStatus());
        }

        return new RiskInsightResponse(
                projectId,
                project.getName(),
                dashboard.getHealthScore().getScore(),
                dashboard.getHealthScore().getStatus(),
                overallSummary,
                aiAvailable,
                categoryInsights
        );
    }

    private Map<String, DeterministicRiskCategoryData> computeDeterministicRiskCategories(
            Project project,
            DashboardResponse dashboard,
            WorkloadAnalysisResponse workload
    ) {
        Map<String, DeterministicRiskCategoryData> result = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();

        // 1. SCHEDULE RISK
        long overdueTasks = dashboard.getOverdueTasksCount();
        long tasksDueNext7Days = dashboard.getTasksDueNext7DaysCount();
        long delayedMilestones = 0;
        List<Milestone> milestones = milestoneRepository.findByProjectIdOrderByCreatedAtAsc(project.getId());
        for (Milestone m : milestones) {
            if (m.getStatus() != MilestoneStatus.COMPLETED && m.getTargetDate() != null && m.getTargetDate().isBefore(today)) {
                delayedMilestones++;
            }
        }
        double schedulePenalty = dashboard.getHealthScore().getOverduePenalty() + dashboard.getHealthScore().getMilestoneDelayPenalty();
        String scheduleSeverity = "LOW";
        if (delayedMilestones > 0 || overdueTasks > 2) {
            scheduleSeverity = "HIGH";
        } else if (overdueTasks > 0 || tasksDueNext7Days > 5) {
            scheduleSeverity = "MEDIUM";
        }

        Map<String, Object> scheduleEvidence = new LinkedHashMap<>();
        scheduleEvidence.put("overdueTasksCount", overdueTasks);
        scheduleEvidence.put("tasksDueNext7DaysCount", tasksDueNext7Days);
        scheduleEvidence.put("delayedMilestonesCount", delayedMilestones);
        scheduleEvidence.put("schedulePenaltyPoints", schedulePenalty);

        String scheduleExplanation = overdueTasks > 0 || delayedMilestones > 0
                ? String.format("%d overdue task(s) and %d delayed milestone(s) detected affecting timeline delivery.", overdueTasks, delayedMilestones)
                : "No overdue tasks or delayed milestones currently detected.";
        String scheduleRecommendation = overdueTasks > 0
                ? "Re-prioritize or re-assign overdue deliverables and negotiate deadline adjustments on affected milestones."
                : "Maintain current delivery momentum and monitor upcoming milestones.";

        result.put("SCHEDULE", new DeterministicRiskCategoryData(scheduleSeverity, schedulePenalty, scheduleEvidence, scheduleExplanation, scheduleRecommendation));

        // 2. WORKLOAD RISK
        long overloadedCount = workload.getOverloadedCount();
        double imbalanceRatio = workload.getWorkloadImbalanceRatio();
        double workloadPenalty = dashboard.getHealthScore().getWorkloadImbalancePenalty();
        String workloadSeverity = "LOW";
        if (overloadedCount > 1 || imbalanceRatio > 0.6) {
            workloadSeverity = "HIGH";
        } else if (overloadedCount == 1 || imbalanceRatio > 0.3) {
            workloadSeverity = "MEDIUM";
        }

        Map<String, Object> workloadEvidence = new LinkedHashMap<>();
        workloadEvidence.put("overloadedMembersCount", overloadedCount);
        workloadEvidence.put("workloadImbalanceRatio", imbalanceRatio);
        workloadEvidence.put("workloadPenaltyPoints", workloadPenalty);

        String workloadExplanation = overloadedCount > 0
                ? String.format("%d team member(s) are currently assigned beyond recommended capacity thresholds (imbalance ratio: %.2f).", overloadedCount, imbalanceRatio)
                : "Workload is evenly distributed across team members.";
        String workloadRecommendation = overloadedCount > 0
                ? "Rebalance active tasks away from overloaded assignees toward available team members."
                : "Current task allocations remain within sustainable capacity.";

        result.put("WORKLOAD", new DeterministicRiskCategoryData(workloadSeverity, workloadPenalty, workloadEvidence, workloadExplanation, workloadRecommendation));

        // 3. DEPENDENCY RISK
        List<Dependency> dependencies = dependencyRepository.findAllByProjectId(project.getId());
        long totalDependencies = dependencies.size();
        long blockingDependencies = dependencies.stream().filter(d -> d.getType() == DependencyType.BLOCKS).count();
        long blockedActiveTasks = 0;
        List<Task> allTasks = taskRepository.findByProjectIdOrderByCreatedAtDesc(project.getId());
        Set<UUID> doneTaskIds = allTasks.stream().filter(t -> t.getStatus() == TaskStatus.DONE).map(Task::getId).collect(Collectors.toSet());

        for (Dependency d : dependencies) {
            if (d.getType() == DependencyType.BLOCKS && !doneTaskIds.contains(d.getSourceTask().getId())) {
                if (d.getTargetTask().getStatus() != TaskStatus.DONE) {
                    blockedActiveTasks++;
                }
            }
        }
        double dependencyPenalty = dashboard.getHealthScore().getBlockedPenalty();
        String depSeverity = "LOW";
        if (blockedActiveTasks > 3) {
            depSeverity = "HIGH";
        } else if (blockedActiveTasks > 0) {
            depSeverity = "MEDIUM";
        }

        Map<String, Object> depEvidence = new LinkedHashMap<>();
        depEvidence.put("totalDependenciesCount", totalDependencies);
        depEvidence.put("blockingDependenciesCount", blockingDependencies);
        depEvidence.put("activeBlockedTasksCount", blockedActiveTasks);
        depEvidence.put("blockedPenaltyPoints", dependencyPenalty);

        String depExplanation = blockedActiveTasks > 0
                ? String.format("%d active task(s) are currently waiting on unresolved upstream prerequisite blockers.", blockedActiveTasks)
                : "All dependent task chains are unblocked.";
        String depRecommendation = blockedActiveTasks > 0
                ? "Expedite source blockers to prevent downstream delivery bottlenecks."
                : "Keep dependency graph acyclic and monitor upstream task completions.";

        result.put("DEPENDENCY", new DeterministicRiskCategoryData(depSeverity, dependencyPenalty, depEvidence, depExplanation, depRecommendation));

        // 4. SCOPE RISK (Incorporating Project Baseline Scope Creep)
        long unassignedTasks = allTasks.stream().filter(t -> t.getStatus() != TaskStatus.DONE && t.getAssignee() == null).count();
        long unestimatedTasks = allTasks.stream().filter(t -> t.getStatus() != TaskStatus.DONE && (t.getEstimateHours() == null || t.getEstimateHours() == 0)).count();
        long totalActiveTasks = allTasks.stream().filter(t -> t.getStatus() != TaskStatus.DONE).count();
        int totalProjectTasks = allTasks.size();

        Optional<ProjectBaseline> baselineOpt = projectBaselineRepository.findFirstByProjectIdOrderByCapturedAtAsc(project.getId());
        Map<String, Object> scopeEvidence = new LinkedHashMap<>();
        scopeEvidence.put("totalActiveTasksCount", totalActiveTasks);
        scopeEvidence.put("unassignedTasksCount", unassignedTasks);
        scopeEvidence.put("unestimatedTasksCount", unestimatedTasks);

        String scopeSeverity = "LOW";
        double scopeScoreImpact = 0.0;
        String scopeExplanation;
        String scopeRecommendation;

        if (baselineOpt.isPresent()) {
            ProjectBaseline baseline = baselineOpt.get();
            int baselineCount = baseline.getBaselineTaskCount();
            int addedTasks = Math.max(0, totalProjectTasks - baselineCount);
            double growthPercent = baselineCount > 0 ? ((double) addedTasks / baselineCount) * 100.0 : 0.0;
            growthPercent = Math.round(growthPercent * 10.0) / 10.0;

            scopeEvidence.put("baselineTaskCount", baselineCount);
            scopeEvidence.put("currentTotalTaskCount", totalProjectTasks);
            scopeEvidence.put("scopeCreepAddedTasks", addedTasks);
            scopeEvidence.put("scopeCreepGrowthPercent", growthPercent);

            if (growthPercent >= 50.0) {
                scopeSeverity = "HIGH";
                scopeScoreImpact = 20.0;
            } else if (growthPercent >= 20.0 || unassignedTasks > 5) {
                scopeSeverity = "MEDIUM";
                scopeScoreImpact = 10.0;
            } else if (unassignedTasks > 0 || unestimatedTasks > 0) {
                scopeScoreImpact = 5.0;
            }

            if (growthPercent >= 20.0) {
                scopeExplanation = String.format("Scope creep detected: project expanded by %d task(s) (+%.1f%%) beyond approved baseline of %d tasks.",
                        addedTasks, growthPercent, baselineCount);
                scopeRecommendation = "Audit added scope and establish a formal change-request signoff or updated baseline.";
            } else {
                scopeExplanation = String.format("Scope remains stable relative to baseline (+%d tasks, +%.1f%% growth).", addedTasks, growthPercent);
                scopeRecommendation = "Maintain backlog boundary controls.";
            }
        } else {
            scopeEvidence.put("baselineStatus", "NOT_MEASURABLE");
            if (unassignedTasks > 5 || (totalActiveTasks > 0 && (double) unestimatedTasks / totalActiveTasks > 0.5)) {
                scopeSeverity = "HIGH";
                scopeScoreImpact = 15.0;
            } else if (unassignedTasks > 0 || unestimatedTasks > 0) {
                scopeSeverity = "MEDIUM";
                scopeScoreImpact = 10.0;
            }
            scopeExplanation = (unassignedTasks > 0 || unestimatedTasks > 0)
                    ? String.format("No baseline captured. Found %d unassigned and %d unestimated active task(s) indicating potential scope ambiguity.", unassignedTasks, unestimatedTasks)
                    : "No baseline captured, but task definitions and assignments appear structured.";
            scopeRecommendation = "Capture an initial project baseline snapshot to enable automated scope creep tracking.";
        }

        result.put("SCOPE", new DeterministicRiskCategoryData(scopeSeverity, scopeScoreImpact, scopeEvidence, scopeExplanation, scopeRecommendation));

        // 5. COMPLETION RISK
        long totalTasks = dashboard.getTotalTasks();
        long completedTasks = dashboard.getTaskCountsByStatus().getOrDefault("DONE", 0L);
        double completionRate = totalTasks > 0 ? ((double) completedTasks / totalTasks) * 100.0 : 100.0;
        long milestoneCount = milestones.size();
        long completedMilestones = dashboard.getCompletedMilestones();
        double milestoneCompletionRate = dashboard.getMilestoneCompletionPercentage();
        double completionScoreImpact = completionRate < 30.0 && (overdueTasks > 0 || delayedMilestones > 0) ? 15.0 : 0.0;

        String compSeverity = "LOW";
        if (completionRate < 25.0 && (overdueTasks > 1 || delayedMilestones > 0)) {
            compSeverity = "HIGH";
        } else if (completionRate < 50.0 && overdueTasks > 0) {
            compSeverity = "MEDIUM";
        }

        Map<String, Object> compEvidence = new LinkedHashMap<>();
        compEvidence.put("totalTasks", totalTasks);
        compEvidence.put("completedTasks", completedTasks);
        compEvidence.put("taskCompletionRatePercent", Math.round(completionRate * 10.0) / 10.0);
        compEvidence.put("totalMilestones", milestoneCount);
        compEvidence.put("completedMilestones", completedMilestones);
        compEvidence.put("milestoneCompletionRatePercent", milestoneCompletionRate);

        String compExplanation = String.format("Completion progress stands at %.1f%% tasks and %.1f%% milestones completed.", completionRate, milestoneCompletionRate);
        String compRecommendation = compSeverity.equals("HIGH")
                ? "Focus team velocity on closing in-flight work before opening new epics or tasks."
                : "Progress velocity aligns with expected project health.";

        result.put("COMPLETION", new DeterministicRiskCategoryData(compSeverity, completionScoreImpact, compEvidence, compExplanation, compRecommendation));

        return result;
    }

    private AiRiskAnalysisResult callGeminiForRiskExplanation(
            String projectName,
            HealthScoreResponse healthScore,
            Map<String, DeterministicRiskCategoryData> categoryDataMap
    ) {
        String systemInstruction = """
                You are Hive-Cortex AI Risk Analyst, an expert Technical Project Manager.
                You are given deterministic project telemetry evidence across five risk categories: SCHEDULE, WORKLOAD, DEPENDENCY, SCOPE, and COMPLETION.
                
                CRITICAL EVIDENCE-GROUNDING RULES:
                1. Reason ONLY from the provided evidence payload.
                2. NEVER invent, fabricate, or assume metrics, numbers, or percentages not present in the payload.
                3. Every explanation must explicitly cite and reference the specific evidence items that support the conclusion.
                4. For each category, provide:
                   - severity: one of "LOW", "MEDIUM", "HIGH", "CRITICAL"
                   - explanation: concise explanation directly citing evidence numbers
                   - recommendation: concrete, actionable next step for the team
                   - evidenceItemReferences: array of the exact evidence key names used (e.g. ["overdueTasksCount", "delayedMilestonesCount"])
                
                You MUST return ONLY valid JSON matching this schema:
                {
                  "overallSummary": "Brief summary of overall project risks and health",
                  "categoryInsights": [
                    {
                      "category": "SCHEDULE",
                      "severity": "HIGH",
                      "explanation": "2 overdue tasks and 1 delayed milestone are pushing project deadlines.",
                      "recommendation": "Re-assign the 2 overdue tasks and review milestone dates.",
                      "evidenceItemReferences": ["overdueTasksCount", "delayedMilestonesCount"]
                    }
                  ]
                }
                """;

        Map<String, Object> promptPayload = new LinkedHashMap<>();
        promptPayload.put("projectName", projectName);
        promptPayload.put("healthScore", healthScore.getScore());
        promptPayload.put("healthStatus", healthScore.getStatus());

        Map<String, Object> categoriesPayload = new LinkedHashMap<>();
        for (Map.Entry<String, DeterministicRiskCategoryData> entry : categoryDataMap.entrySet()) {
            Map<String, Object> cData = new LinkedHashMap<>();
            cData.put("deterministicSeverity", entry.getValue().defaultSeverity);
            cData.put("scoreImpact", entry.getValue().scoreImpact);
            cData.put("evidence", entry.getValue().evidence);
            categoriesPayload.put(entry.getKey(), cData);
        }
        promptPayload.put("categories", categoriesPayload);

        String userPrompt;
        try {
            userPrompt = "Analyze project telemetry evidence and provide grounded risk insights:\n"
                    + objectMapper.writeValueAsString(promptPayload);
        } catch (JsonProcessingException e) {
            userPrompt = "Analyze project telemetry for " + projectName;
        }

        return structuredOutputService.execute(
                systemInstruction,
                userPrompt,
                AiRiskAnalysisResult.class,
                res -> res.getOverallSummary() != null && res.getCategoryInsights() != null && !res.getCategoryInsights().isEmpty()
        );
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

    private static class DeterministicRiskCategoryData {
        final String defaultSeverity;
        final double scoreImpact;
        final Map<String, Object> evidence;
        final String fallbackExplanation;
        final String fallbackRecommendation;

        DeterministicRiskCategoryData(
                String defaultSeverity,
                double scoreImpact,
                Map<String, Object> evidence,
                String fallbackExplanation,
                String fallbackRecommendation
        ) {
            this.defaultSeverity = defaultSeverity;
            this.scoreImpact = scoreImpact;
            this.evidence = evidence;
            this.fallbackExplanation = fallbackExplanation;
            this.fallbackRecommendation = fallbackRecommendation;
        }
    }
}
