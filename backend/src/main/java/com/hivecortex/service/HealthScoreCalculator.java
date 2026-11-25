package com.hivecortex.service;

import java.util.HashMap;
import java.util.Map;

/**
 * Pure, deterministic calculation service for Project Health Score.
 *
 * <p>Scoring Formula & Weights (Base score: 100):</p>
 * <ul>
 *   <li><b>Overdue Task Ratio (Weight: 35)</b>:
 *       Penalty = (overdueTasks / totalActiveTasks) * 35.
 *       Tasks with status DONE are not active and are excluded from overdue calculations.</li>
 *   <li><b>Blocked Task Ratio (Weight: 30)</b>:
 *       Penalty = (blockedTasks / totalActiveTasks) * 30.</li>
 *   <li><b>Milestone Delay Ratio (Weight: 25)</b>:
 *       Penalty = (delayedOrAtRiskMilestones / totalMilestones) * 25.
 *       If no milestones exist, penalty is 0.</li>
 *   <li><b>Workload Imbalance Factor (Weight: 10)</b>:
 *       Penalty = workloadImbalanceRatio * 10 (placeholder factor pending Prompt 022 in Phase 10).</li>
 * </ul>
 *
 * <p>Final Score is clamped strictly between [0, 100]:</p>
 * <pre>
 *   FinalScore = round(100 - (overduePenalty + blockedPenalty + milestonePenalty + workloadPenalty))
 * </pre>
 *
 * <p>Status Classification:</p>
 * <ul>
 *   <li>Score >= 80: HEALTHY</li>
 *   <li>60 <= Score < 80: AT_RISK</li>
 *   <li>Score < 60: UNHEALTHY</li>
 * </ul>
 */
public class HealthScoreCalculator {

    public static final double OVERDUE_WEIGHT = 35.0;
    public static final double BLOCKED_WEIGHT = 30.0;
    public static final double MILESTONE_DELAY_WEIGHT = 25.0;
    public static final double WORKLOAD_IMBALANCE_WEIGHT = 10.0;

    public record HealthScoreInput(
            long totalTasks,
            long completedTasks,
            long overdueTasks,
            long blockedTasks,
            long totalMilestones,
            long delayedOrAtRiskMilestones,
            double workloadImbalanceRatio // 0.0 to 1.0 (placeholder pending Prompt 022)
    ) {}

    public record HealthScoreResult(
            int score,
            String status,
            double overduePenalty,
            double blockedPenalty,
            double milestoneDelayPenalty,
            double workloadImbalancePenalty,
            Map<String, Object> factors
    ) {}

    public static HealthScoreResult calculate(HealthScoreInput input) {
        long activeTasks = Math.max(0, input.totalTasks() - input.completedTasks());

        // 1. Overdue Task Penalty (0 - 35)
        double overdueRatio = (activeTasks > 0) ? (double) input.overdueTasks() / activeTasks : 0.0;
        overdueRatio = Math.min(1.0, Math.max(0.0, overdueRatio));
        double overduePenalty = overdueRatio * OVERDUE_WEIGHT;

        // 2. Blocked Task Penalty (0 - 30)
        double blockedRatio = (activeTasks > 0) ? (double) input.blockedTasks() / activeTasks : 0.0;
        blockedRatio = Math.min(1.0, Math.max(0.0, blockedRatio));
        double blockedPenalty = blockedRatio * BLOCKED_WEIGHT;

        // 3. Milestone Delay Penalty (0 - 25)
        double milestoneDelayRatio = (input.totalMilestones() > 0)
                ? (double) input.delayedOrAtRiskMilestones() / input.totalMilestones()
                : 0.0;
        milestoneDelayRatio = Math.min(1.0, Math.max(0.0, milestoneDelayRatio));
        double milestoneDelayPenalty = milestoneDelayRatio * MILESTONE_DELAY_WEIGHT;

        // 4. Workload Imbalance Penalty (0 - 10)
        double workloadRatio = Math.min(1.0, Math.max(0.0, input.workloadImbalanceRatio()));
        double workloadImbalancePenalty = workloadRatio * WORKLOAD_IMBALANCE_WEIGHT;

        // Total Penalty and Final Clamped Score (0 - 100)
        double totalPenalty = overduePenalty + blockedPenalty + milestoneDelayPenalty + workloadImbalancePenalty;
        int score = (int) Math.round(Math.max(0.0, Math.min(100.0, 100.0 - totalPenalty)));

        // Status classification
        String status;
        if (score >= 80) {
            status = "HEALTHY";
        } else if (score >= 60) {
            status = "AT_RISK";
        } else {
            status = "UNHEALTHY";
        }

        Map<String, Object> factors = new HashMap<>();
        factors.put("totalTasks", input.totalTasks());
        factors.put("activeTasks", activeTasks);
        factors.put("completedTasks", input.completedTasks());
        factors.put("overdueTasks", input.overdueTasks());
        factors.put("overdueRatio", overdueRatio);
        factors.put("blockedTasks", input.blockedTasks());
        factors.put("blockedRatio", blockedRatio);
        factors.put("totalMilestones", input.totalMilestones());
        factors.put("delayedOrAtRiskMilestones", input.delayedOrAtRiskMilestones());
        factors.put("milestoneDelayRatio", milestoneDelayRatio);
        factors.put("workloadImbalanceRatio", workloadRatio);

        return new HealthScoreResult(
                score,
                status,
                roundToTwoDecimals(overduePenalty),
                roundToTwoDecimals(blockedPenalty),
                roundToTwoDecimals(milestoneDelayPenalty),
                roundToTwoDecimals(workloadImbalancePenalty),
                factors
        );
    }

    private static double roundToTwoDecimals(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
