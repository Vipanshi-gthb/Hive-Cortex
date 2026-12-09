package com.hivecortex.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.dto.RetrospectiveReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Evidence-grounded AI Retrospective synthesis (Prompt 042).
 * Receives pre-aggregated deterministic project/sprint evidence and generates
 * structured retrospective insights without fabricating numbers or metrics.
 */
@Service
public class AiRetrospectiveService {

    private static final Logger log = LoggerFactory.getLogger(AiRetrospectiveService.class);

    private final GeminiClient geminiClient;
    private final StructuredOutputService structuredOutputService;
    private final ObjectMapper objectMapper;

    public static class AiRetrospectivePayload {
        private String executiveSummary;
        private List<String> wentWell;
        private List<String> wentWrong;
        private List<String> bottlenecks;
        private List<String> rootCauses;
        private List<String> workloadIssues;
        private List<String> scopeIssues;
        private List<String> lessonsLearned;
        private List<String> recommendations;

        public String getExecutiveSummary() {
            return executiveSummary;
        }

        public void setExecutiveSummary(String executiveSummary) {
            this.executiveSummary = executiveSummary;
        }

        public List<String> getWentWell() {
            return wentWell;
        }

        public void setWentWell(List<String> wentWell) {
            this.wentWell = wentWell;
        }

        public List<String> getWentWrong() {
            return wentWrong;
        }

        public void setWentWrong(List<String> wentWrong) {
            this.wentWrong = wentWrong;
        }

        public List<String> getBottlenecks() {
            return bottlenecks;
        }

        public void setBottlenecks(List<String> bottlenecks) {
            this.bottlenecks = bottlenecks;
        }

        public List<String> getRootCauses() {
            return rootCauses;
        }

        public void setRootCauses(List<String> rootCauses) {
            this.rootCauses = rootCauses;
        }

        public List<String> getWorkloadIssues() {
            return workloadIssues;
        }

        public void setWorkloadIssues(List<String> workloadIssues) {
            this.workloadIssues = workloadIssues;
        }

        public List<String> getScopeIssues() {
            return scopeIssues;
        }

        public void setScopeIssues(List<String> scopeIssues) {
            this.scopeIssues = scopeIssues;
        }

        public List<String> getLessonsLearned() {
            return lessonsLearned;
        }

        public void setLessonsLearned(List<String> lessonsLearned) {
            this.lessonsLearned = lessonsLearned;
        }

        public List<String> getRecommendations() {
            return recommendations;
        }

        public void setRecommendations(List<String> recommendations) {
            this.recommendations = recommendations;
        }
    }

    public AiRetrospectiveService(
            GeminiClient geminiClient,
            StructuredOutputService structuredOutputService
    ) {
        this.geminiClient = geminiClient;
        this.structuredOutputService = structuredOutputService;
        this.objectMapper = new ObjectMapper();
    }

    public void populateReport(RetrospectiveReport report, Map<String, Object> evidenceBundle) {
        if (!geminiClient.isConfigured()) {
            populateDeterministicFallback(report, evidenceBundle);
            report.setAiAvailable(false);
            return;
        }

        try {
            String systemInstruction = """
                    You are Hive-Cortex Engineering Retrospective Facilitator.
                    You are given a deterministic evidence bundle containing real project/sprint tasks, completed items,
                    delayed items, blocking dependencies, overloaded team members, scope metrics, risk categories, and meetings.
                    
                    CRITICAL EVIDENCE-GROUNDING RULES:
                    1. Reference ONLY tasks, people, bottlenecks, and numeric counts present in the evidence bundle.
                    2. NEVER invent metrics, task titles, percentages, or incidents not explicitly in the evidence.
                    3. Avoid generic corporate filler — cite concrete task titles, member names, and root causes from the evidence.
                    
                    Return ONLY valid JSON matching this schema:
                    {
                      "executiveSummary": "Concise 2-3 sentence evidence-grounded overview",
                      "wentWell": ["..."],
                      "wentWrong": ["..."],
                      "bottlenecks": ["..."],
                      "rootCauses": ["..."],
                      "workloadIssues": ["..."],
                      "scopeIssues": ["..."],
                      "lessonsLearned": ["..."],
                      "recommendations": ["..."]
                    }
                    """;

            String userPrompt = "Generate an evidence-grounded retrospective from this aggregated data:\n"
                    + objectMapper.writeValueAsString(evidenceBundle);

            AiRetrospectivePayload ai = structuredOutputService.execute(
                    systemInstruction,
                    userPrompt,
                    AiRetrospectivePayload.class,
                    res -> res.getExecutiveSummary() != null && !res.getExecutiveSummary().isBlank()
            );

            report.setAiAvailable(true);
            report.setExecutiveSummary(ai.getExecutiveSummary());
            report.setWentWell(safeList(ai.getWentWell()));
            report.setWentWrong(safeList(ai.getWentWrong()));
            report.setBottlenecks(safeList(ai.getBottlenecks()));
            report.setRootCauses(safeList(ai.getRootCauses()));
            report.setWorkloadIssues(safeList(ai.getWorkloadIssues()));
            report.setScopeIssues(safeList(ai.getScopeIssues()));
            report.setLessonsLearned(safeList(ai.getLessonsLearned()));
            report.setRecommendations(safeList(ai.getRecommendations()));
        } catch (Exception e) {
            log.warn("Gemini retrospective synthesis failed; using deterministic evidence fallback: {}", e.getMessage());
            populateDeterministicFallback(report, evidenceBundle);
            report.setAiAvailable(false);
        }
    }

    @SuppressWarnings("unchecked")
    private void populateDeterministicFallback(RetrospectiveReport report, Map<String, Object> bundle) {
        RetrospectiveReport.EvidenceSummary s = report.getEvidenceSummary();
        List<String> completedNames = (List<String>) bundle.getOrDefault("completedTaskTitles", List.of());
        List<String> delayedDetails = (List<String>) bundle.getOrDefault("delayedTaskDetails", List.of());
        List<String> blockerChains = (List<String>) bundle.getOrDefault("dependencyBlockers", List.of());
        List<String> overloaded = (List<String>) bundle.getOrDefault("overloadedMembers", List.of());
        List<String> meetingSummaries = (List<String>) bundle.getOrDefault("meetingSummaries", List.of());

        report.setExecutiveSummary(String.format(
                "%s evaluated %d task(s): %d completed, %d delayed, %d blocked, with health score %d/100.",
                report.getScopeLabel(),
                s.getTotalTasks(),
                s.getCompletedTasks(),
                s.getDelayedTasks(),
                s.getBlockedTasks(),
                s.getHealthScore()
        ));

        List<String> well = new ArrayList<>();
        if (!completedNames.isEmpty()) {
            well.add(String.format("Completed %d task(s): %s.",
                    completedNames.size(), String.join(", ", completedNames.subList(0, Math.min(5, completedNames.size())))));
        }
        if (s.getAppliedMeetingChangesCount() > 0) {
            well.add(String.format("Applied %d structured decision(s) from %d analyzed meeting(s).",
                    s.getAppliedMeetingChangesCount(), s.getMeetingsCount()));
        }
        if (well.isEmpty()) {
            well.add("Team maintained active tracking across project milestones and tasks.");
        }
        report.setWentWell(well);

        List<String> wrong = new ArrayList<>();
        if (!delayedDetails.isEmpty()) {
            wrong.addAll(delayedDetails);
        } else if (s.getDelayedTasks() == 0) {
            wrong.add("No overdue tasks recorded in this window.");
        }
        report.setWentWrong(wrong);

        report.setBottlenecks(blockerChains.isEmpty()
                ? List.of("No active blocking dependency chains detected in this window.")
                : blockerChains);

        List<String> causes = new ArrayList<>();
        if (!blockerChains.isEmpty()) {
            causes.add("Upstream dependency blockers stalled downstream deliverables: " + String.join("; ", blockerChains));
        }
        if (!overloaded.isEmpty()) {
            causes.add("Capacity overload on key assignees contributed to delivery slippage.");
        }
        if (causes.isEmpty()) {
            causes.add("No structural dependency or overload root causes identified.");
        }
        report.setRootCauses(causes);

        report.setWorkloadIssues(overloaded.isEmpty()
                ? List.of("Team workload remained balanced within capacity thresholds.")
                : overloaded);

        List<String> scope = new ArrayList<>();
        if (s.getScopeAddedTasks() > 0) {
            scope.add(String.format("Scope grew by %d task(s) (+%.1f%%) beyond baseline.",
                    s.getScopeAddedTasks(), s.getScopeGrowthPercent()));
        } else {
            scope.add("No post-baseline scope growth detected.");
        }
        report.setScopeIssues(scope);

        List<String> lessons = new ArrayList<>();
        if (!meetingSummaries.isEmpty()) {
            lessons.add("Captured meeting insights: " + String.join(" | ", meetingSummaries));
        }
        if (s.getBlockedTasks() > 0 || !blockerChains.isEmpty()) {
            lessons.add("Resolve upstream dependency chains early before committing downstream tasks.");
        }
        if (lessons.isEmpty()) {
            lessons.add("Maintain baseline tracking and continuous backlog grooming.");
        }
        report.setLessonsLearned(lessons);

        List<String> recs = new ArrayList<>();
        if (s.getDelayedTasks() > 0) {
            recs.add("Triage and clear delayed tasks before starting new sprint commitments.");
        }
        if (s.getOverloadedMembersCount() > 0) {
            recs.add("Reallocate tasks from overloaded contributors to preserve sprint predictability.");
        }
        if (recs.isEmpty()) {
            recs.add("Continue current execution cadence and monitor risk dimensions.");
        }
        report.setRecommendations(recs);
    }

    private List<String> safeList(List<String> list) {
        return list != null ? list : List.of();
    }
}
