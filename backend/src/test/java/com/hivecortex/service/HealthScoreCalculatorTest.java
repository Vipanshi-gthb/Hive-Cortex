package com.hivecortex.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HealthScoreCalculatorTest {

    @Test
    @DisplayName("Scenario 1: Perfectly healthy project with zero overdue, zero blocked, all milestones on track")
    void perfectHealthyProject() {
        // 10 tasks total, 2 completed, 8 active.
        // 0 overdue, 0 blocked.
        // 4 milestones total, 0 delayed/at-risk.
        HealthScoreCalculator.HealthScoreInput input = new HealthScoreCalculator.HealthScoreInput(
                10, 2, 0, 0, 4, 0, 0.0
        );

        HealthScoreCalculator.HealthScoreResult result = HealthScoreCalculator.calculate(input);

        assertThat(result.score()).isEqualTo(100);
        assertThat(result.status()).isEqualTo("HEALTHY");
        assertThat(result.overduePenalty()).isEqualTo(0.0);
        assertThat(result.blockedPenalty()).isEqualTo(0.0);
        assertThat(result.milestoneDelayPenalty()).isEqualTo(0.0);
        assertThat(result.workloadImbalancePenalty()).isEqualTo(0.0);
    }

    @Test
    @DisplayName("Scenario 2: At-Risk project with moderate penalties")
    void atRiskProject() {
        // 10 tasks, 0 completed => 10 active tasks.
        // 2 overdue tasks => 2/10 * 35 = 7.0 penalty.
        // 2 blocked tasks => 2/10 * 30 = 6.0 penalty.
        // 4 milestones, 2 delayed/at-risk => 2/4 * 25 = 12.5 penalty.
        // Workload ratio 0.0 => 0.0 penalty.
        // Total penalty: 7.0 + 6.0 + 12.5 + 0 = 25.5.
        // Score: 100 - 25.5 = 74.5 => round to 75.
        HealthScoreCalculator.HealthScoreInput input = new HealthScoreCalculator.HealthScoreInput(
                10, 0, 2, 2, 4, 2, 0.0
        );

        HealthScoreCalculator.HealthScoreResult result = HealthScoreCalculator.calculate(input);

        assertThat(result.score()).isEqualTo(75);
        assertThat(result.status()).isEqualTo("AT_RISK");
        assertThat(result.overduePenalty()).isEqualTo(7.0);
        assertThat(result.blockedPenalty()).isEqualTo(6.0);
        assertThat(result.milestoneDelayPenalty()).isEqualTo(12.5);
    }

    @Test
    @DisplayName("Scenario 3: Unhealthy project with severe penalties")
    void unhealthyProject() {
        // 10 tasks, 0 completed => 10 active tasks.
        // 6 overdue tasks => 6/10 * 35 = 21.0 penalty.
        // 5 blocked tasks => 5/10 * 30 = 15.0 penalty.
        // 2 milestones, 2 delayed => 2/2 * 25 = 25.0 penalty.
        // Workload ratio 0.5 => 5.0 penalty.
        // Total penalty: 21.0 + 15.0 + 25.0 + 5.0 = 66.0.
        // Score: 100 - 66 = 34.
        HealthScoreCalculator.HealthScoreInput input = new HealthScoreCalculator.HealthScoreInput(
                10, 0, 6, 5, 2, 2, 0.5
        );

        HealthScoreCalculator.HealthScoreResult result = HealthScoreCalculator.calculate(input);

        assertThat(result.score()).isEqualTo(34);
        assertThat(result.status()).isEqualTo("UNHEALTHY");
        assertThat(result.overduePenalty()).isEqualTo(21.0);
        assertThat(result.blockedPenalty()).isEqualTo(15.0);
        assertThat(result.milestoneDelayPenalty()).isEqualTo(25.0);
        assertThat(result.workloadImbalancePenalty()).isEqualTo(5.0);
    }

    @Test
    @DisplayName("Scenario 4: Empty project returns 100 HEALTHY without division by zero")
    void emptyProjectReturnsHealthy() {
        HealthScoreCalculator.HealthScoreInput input = new HealthScoreCalculator.HealthScoreInput(
                0, 0, 0, 0, 0, 0, 0.0
        );

        HealthScoreCalculator.HealthScoreResult result = HealthScoreCalculator.calculate(input);

        assertThat(result.score()).isEqualTo(100);
        assertThat(result.status()).isEqualTo("HEALTHY");
    }

    @Test
    @DisplayName("Scenario 5: Score is bounded at minimum 0")
    void scoreBoundedAtZero() {
        // 100% overdue, 100% blocked, 100% delayed, max workload imbalance
        // Total penalty = 35 + 30 + 25 + 10 = 100. If excess was possible, clamp to 0.
        HealthScoreCalculator.HealthScoreInput input = new HealthScoreCalculator.HealthScoreInput(
                10, 0, 10, 10, 5, 5, 1.0
        );

        HealthScoreCalculator.HealthScoreResult result = HealthScoreCalculator.calculate(input);

        assertThat(result.score()).isEqualTo(0);
        assertThat(result.status()).isEqualTo("UNHEALTHY");
    }
}
