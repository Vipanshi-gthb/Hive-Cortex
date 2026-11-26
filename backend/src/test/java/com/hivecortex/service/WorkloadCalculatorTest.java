package com.hivecortex.service;

import com.hivecortex.dto.WorkloadAnalysisResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class WorkloadCalculatorTest {

    @Test
    @DisplayName("Identifies clearly overloaded and clearly underutilized members")
    void identifiesOverloadedAndUnderutilizedMembers() {
        UUID u1 = UUID.randomUUID();
        UUID u2 = UUID.randomUUID();
        UUID u3 = UUID.randomUUID();

        // Member 1: Overloaded with 6 active tasks and 35.0 hours (exceeds 5 tasks and 30 hrs)
        WorkloadCalculator.MemberRawWorkload overloaded = new WorkloadCalculator.MemberRawWorkload(
                u1, "Alice Overworked", "alice@test.com", "Developer", 6, 35.0
        );

        // Member 2: Underutilized with 0 tasks and 0.0 hours (<= 1 task and <= 5 hrs)
        WorkloadCalculator.MemberRawWorkload underutilized = new WorkloadCalculator.MemberRawWorkload(
                u2, "Bob Idle", "bob@test.com", "Developer", 0, 0.0
        );

        // Member 3: Balanced with 3 tasks and 18.0 hours
        WorkloadCalculator.MemberRawWorkload balanced = new WorkloadCalculator.MemberRawWorkload(
                u3, "Charlie Balanced", "charlie@test.com", "Developer", 3, 18.0
        );

        WorkloadAnalysisResponse response = WorkloadCalculator.calculate(
                UUID.randomUUID(), "Test Project", List.of(overloaded, underutilized, balanced)
        );

        assertThat(response.getTotalMembers()).isEqualTo(3);
        assertThat(response.getOverloadedCount()).isEqualTo(1);
        assertThat(response.getUnderutilizedCount()).isEqualTo(1);
        assertThat(response.getBalancedCount()).isEqualTo(1);
        // Imbalance ratio = (1 + 1) / 3 = 0.67
        assertThat(response.getWorkloadImbalanceRatio()).isEqualTo(0.67);

        assertThat(response.getMembers().get(0).getWorkloadStatus()).isEqualTo("OVERLOADED");
        assertThat(response.getMembers().get(1).getWorkloadStatus()).isEqualTo("UNDERUTILIZED");
        assertThat(response.getMembers().get(2).getWorkloadStatus()).isEqualTo("BALANCED");
    }

    @Test
    @DisplayName("Empty members returns zeroed summary without division-by-zero")
    void emptyMembersHandledSafely() {
        WorkloadAnalysisResponse response = WorkloadCalculator.calculate(
                UUID.randomUUID(), "Empty Project", List.of()
        );

        assertThat(response.getTotalMembers()).isEqualTo(0);
        assertThat(response.getOverloadedCount()).isEqualTo(0);
        assertThat(response.getUnderutilizedCount()).isEqualTo(0);
        assertThat(response.getBalancedCount()).isEqualTo(0);
        assertThat(response.getWorkloadImbalanceRatio()).isEqualTo(0.0);
        assertThat(response.getMembers()).isEmpty();
    }

    @Test
    @DisplayName("All balanced team results in 0.0 imbalance ratio")
    void allBalancedTeam() {
        WorkloadCalculator.MemberRawWorkload m1 = new WorkloadCalculator.MemberRawWorkload(
                UUID.randomUUID(), "Dev 1", "d1@test.com", "Developer", 3, 15.0
        );
        WorkloadCalculator.MemberRawWorkload m2 = new WorkloadCalculator.MemberRawWorkload(
                UUID.randomUUID(), "Dev 2", "d2@test.com", "Developer", 4, 20.0
        );

        WorkloadAnalysisResponse response = WorkloadCalculator.calculate(
                UUID.randomUUID(), "Balanced Project", List.of(m1, m2)
        );

        assertThat(response.getOverloadedCount()).isEqualTo(0);
        assertThat(response.getUnderutilizedCount()).isEqualTo(0);
        assertThat(response.getBalancedCount()).isEqualTo(2);
        assertThat(response.getWorkloadImbalanceRatio()).isEqualTo(0.0);
    }
}
