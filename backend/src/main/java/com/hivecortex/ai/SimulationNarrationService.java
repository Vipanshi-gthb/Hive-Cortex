package com.hivecortex.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.dto.SimulationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates plain-language, strictly evidence-grounded AI narration for
 * deterministic What-If Simulation results (Prompt 041).
 */
@Service
public class SimulationNarrationService {

    private static final Logger log = LoggerFactory.getLogger(SimulationNarrationService.class);

    private final GeminiClient geminiClient;
    private final StructuredOutputService structuredOutputService;
    private final ObjectMapper objectMapper;

    public static class AiSimulationNarrationPayload {
        private String narration;

        public String getNarration() {
            return narration;
        }

        public void setNarration(String narration) {
            this.narration = narration;
        }
    }

    public SimulationNarrationService(
            GeminiClient geminiClient,
            StructuredOutputService structuredOutputService
    ) {
        this.geminiClient = geminiClient;
        this.structuredOutputService = structuredOutputService;
        this.objectMapper = new ObjectMapper();
    }

    public void attachNarration(SimulationResult result) {
        String deterministicFallback = buildDeterministicNarration(result);

        if (!geminiClient.isConfigured()) {
            result.setAiAvailable(false);
            result.setAiNarration(deterministicFallback);
            return;
        }

        try {
            String systemInstruction = """
                    You are Hive-Cortex Simulation Analyst.
                    Explain the impact of a deterministic What-If schedule simulation in 2-4 concise sentences.
                    
                    STRICT EVIDENCE-GROUNDING RULES:
                    1. Use ONLY task names, milestone names, dates, and day-shift numbers explicitly present in the provided JSON payload.
                    2. NEVER invent, estimate, or extrapolate additional dates, tasks, hours, or percentages not present in the payload.
                    3. Highlight downstream dependency bottlenecks and milestone slips clearly.
                    
                    Return ONLY valid JSON:
                    {
                      "narration": "Clear grounded impact explanation..."
                    }
                    """;

            List<Map<String, Object>> taskEvidence = result.getAffectedTasks().stream()
                    .map(t -> {
                        Map<String, Object> m = new LinkedHashMap<>();
                        m.put("title", t.getTitle());
                        m.put("assignee", t.getAssigneeName());
                        m.put("criticalPath", t.isCriticalPath());
                        m.put("originalDueDate", t.getOriginalDueDate() != null ? t.getOriginalDueDate().toString() : null);
                        m.put("projectedDueDate", t.getProjectedDueDate() != null ? t.getProjectedDueDate().toString() : null);
                        m.put("shiftDays", t.getShiftDays());
                        m.put("reason", t.getReason());
                        return m;
                    })
                    .toList();

            List<Map<String, Object>> milestoneEvidence = result.getAffectedMilestones().stream()
                    .map(ms -> {
                        Map<String, Object> m = new LinkedHashMap<>();
                        m.put("title", ms.getTitle());
                        m.put("originalTargetDate", ms.getOriginalTargetDate() != null ? ms.getOriginalTargetDate().toString() : null);
                        m.put("projectedTargetDate", ms.getProjectedTargetDate() != null ? ms.getProjectedTargetDate().toString() : null);
                        m.put("shiftDays", ms.getShiftDays());
                        return m;
                    })
                    .toList();

            Map<String, Object> evidence = new LinkedHashMap<>();
            evidence.put("projectName", result.getProjectName());
            evidence.put("scenarioSummary", result.getScenarioSummary());
            evidence.put("delayDays", result.getDelayDays());
            evidence.put("affectedTasksCount", taskEvidence.size());
            evidence.put("affectedTasks", taskEvidence);
            evidence.put("affectedMilestonesCount", milestoneEvidence.size());
            evidence.put("affectedMilestones", milestoneEvidence);
            evidence.put("baselineCriticalPathDuration", result.getBaselineCriticalPathDuration());
            evidence.put("simulatedCriticalPathDuration", result.getSimulatedCriticalPathDuration());

            String userPrompt = "Narrate this deterministic simulation result strictly from the evidence:\n"
                    + objectMapper.writeValueAsString(evidence);

            AiSimulationNarrationPayload aiPayload = structuredOutputService.execute(
                    systemInstruction,
                    userPrompt,
                    AiSimulationNarrationPayload.class,
                    res -> res.getNarration() != null && !res.getNarration().isBlank()
            );

            result.setAiAvailable(true);
            result.setAiNarration(aiPayload.getNarration());
        } catch (Exception e) {
            log.warn("Gemini narration failed for simulation; falling back to deterministic summary: {}", e.getMessage());
            result.setAiAvailable(false);
            result.setAiNarration(deterministicFallback);
        }
    }

    private String buildDeterministicNarration(SimulationResult result) {
        int taskCount = result.getAffectedTasks().size();
        int milestoneCount = result.getAffectedMilestones().size();
        if (taskCount == 0) {
            return String.format("%s Under current active task assignments and dependency slack, zero active tasks or milestones slip.",
                    result.getScenarioSummary());
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%s This scenario delays %d active task(s)",
                result.getScenarioSummary(), taskCount));
        if (milestoneCount > 0) {
            sb.append(String.format(" and pushes %d milestone(s)", milestoneCount));
        } else {
            sb.append(" without slipping milestone target dates");
        }
        sb.append(".");
        if (result.getSimulatedCriticalPathDuration() > result.getBaselineCriticalPathDuration()) {
            sb.append(String.format(" Effective critical path duration increases from %.1fh to %.1fh.",
                    result.getBaselineCriticalPathDuration(), result.getSimulatedCriticalPathDuration()));
        }
        return sb.toString();
    }
}
