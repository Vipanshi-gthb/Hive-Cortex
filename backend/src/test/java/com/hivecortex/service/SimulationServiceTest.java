package com.hivecortex.service;

import com.hivecortex.ai.SimulationNarrationService;
import com.hivecortex.dto.SimulationRequest;
import com.hivecortex.dto.SimulationResult;
import com.hivecortex.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SimulationServiceTest {

    private SimulationService simulationService;

    @BeforeEach
    void setUp() {
        CriticalPathService criticalPathService = new CriticalPathService();
        SimulationNarrationService narrationService = Mockito.mock(SimulationNarrationService.class);
        simulationService = new SimulationService(
                null, null, null, null, null, null,
                criticalPathService,
                narrationService
        );
    }

    @Test
    @DisplayName("Member unavailability propagates deterministically through BLOCKS chain to affected milestones")
    void memberUnavailabilityPropagatesDatesAndMilestones() {
        LocalDate baseDate = LocalDate.of(2026, 6, 1);

        User pm = new User("pm@test.com", "h", "PM", Role.PROJECT_MANAGER);
        pm.setId(UUID.randomUUID());
        User rahul = new User("rahul@test.com", "h", "Rahul", Role.DEVELOPER);
        rahul.setId(UUID.randomUUID());
        User priya = new User("priya@test.com", "h", "Priya", Role.DEVELOPER);
        priya.setId(UUID.randomUUID());

        Project project = new Project("Sim Project", "Desc", ProjectStatus.ACTIVE, baseDate, baseDate.plusDays(30), pm);
        project.setId(UUID.randomUUID());

        List<ProjectMember> members = List.of(
                new ProjectMember(project, pm, "PM"),
                new ProjectMember(project, rahul, "DEV"),
                new ProjectMember(project, priya, "DEV")
        );

        Milestone mBeta = new Milestone(project, "Beta Launch", baseDate.plusDays(6), MilestoneStatus.PENDING);
        mBeta.setId(UUID.randomUUID());
        Milestone mLater = new Milestone(project, "GA Launch", baseDate.plusDays(25), MilestoneStatus.PENDING);
        mLater.setId(UUID.randomUUID());

        // Task A (Rahul, due Day 5, 8h=1d) -> BLOCKS Task B (Priya, due Day 6, 16h=2d, Milestone Beta)
        // Task C (Priya, due Day 20, Milestone GA) -> unaffected because it has slack / no dependency
        Task taskA = new Task(project, null, null, null, rahul, "Auth Service", "", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, 8.0, baseDate.plusDays(5));
        Task taskB = new Task(project, null, null, mBeta, priya, "Checkout API", "", TaskStatus.TODO, TaskPriority.CRITICAL, 16.0, baseDate.plusDays(6));
        Task taskC = new Task(project, null, null, mLater, priya, "Docs Polish", "", TaskStatus.TODO, TaskPriority.LOW, 8.0, baseDate.plusDays(20));

        Dependency depAB = new Dependency(taskA, taskB, DependencyType.BLOCKS);

        SimulationRequest req = new SimulationRequest("MEMBER_UNAVAILABLE", rahul.getId(), null, 4, false);

        SimulationResult result = simulationService.runDeterministicSimulation(
                project,
                List.of(taskA, taskB, taskC),
                List.of(mBeta, mLater),
                List.of(depAB),
                members,
                req,
                baseDate
        );

        // Task A shifts from Day 5 -> Day 9 (+4 days)
        // Task B requires Day 9 + ceil(16/8)=2d -> Day 11 (+5 days over Day 6)
        // Task C unaffected
        assertEquals(2, result.getAffectedTasks().size());

        SimulationResult.ShiftedTaskDto shiftedA = result.getAffectedTasks().stream()
                .filter(t -> t.getTaskId().equals(taskA.getId())).findFirst().orElseThrow();
        assertEquals(baseDate.plusDays(9), shiftedA.getProjectedDueDate());
        assertEquals(4, shiftedA.getShiftDays());

        SimulationResult.ShiftedTaskDto shiftedB = result.getAffectedTasks().stream()
                .filter(t -> t.getTaskId().equals(taskB.getId())).findFirst().orElseThrow();
        assertEquals(baseDate.plusDays(11), shiftedB.getProjectedDueDate());
        assertEquals(5, shiftedB.getShiftDays());

        // Only Beta Launch slips (Day 6 -> Day 11); GA Launch unaffected
        assertEquals(1, result.getAffectedMilestones().size());
        assertEquals("Beta Launch", result.getAffectedMilestones().get(0).getTitle());
        assertEquals(baseDate.plusDays(11), result.getAffectedMilestones().get(0).getProjectedTargetDate());
        assertEquals(5, result.getAffectedMilestones().get(0).getShiftDays());
    }

    @Test
    @DisplayName("Invalid non-member userId throws IllegalArgumentException")
    void nonMemberThrowsIllegalArgument() {
        User pm = new User("pm@test.com", "h", "PM", Role.PROJECT_MANAGER);
        pm.setId(UUID.randomUUID());
        Project project = new Project("Sim", "", ProjectStatus.ACTIVE, LocalDate.now(), LocalDate.now().plusDays(10), pm);
        project.setId(UUID.randomUUID());

        SimulationRequest req = new SimulationRequest("MEMBER_UNAVAILABLE", UUID.randomUUID(), null, 3, false);

        assertThrows(IllegalArgumentException.class, () ->
                simulationService.runDeterministicSimulation(
                        project, List.of(), List.of(), List.of(),
                        List.of(new ProjectMember(project, pm, "PM")),
                        req, LocalDate.now()
                )
        );
    }
}
