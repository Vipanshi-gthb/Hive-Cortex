package com.hivecortex.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.config.JwtService;
import com.hivecortex.entity.*;
import com.hivecortex.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
class RiskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    @Autowired
    private EpicRepository epicRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private MilestoneRepository milestoneRepository;

    @Autowired
    private DependencyRepository dependencyRepository;

    @Autowired
    private AiGenerationDraftRepository draftRepository;

    private User pmUser;
    private User devUser;
    private User outsiderUser;
    private Project project;
    private String pmToken;
    private String devToken;
    private String outsiderToken;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        dependencyRepository.deleteAll();
        draftRepository.deleteAll();
        taskRepository.deleteAll();
        milestoneRepository.deleteAll();
        epicRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm-risk@test.com", "hash", "PM Risk", Role.PROJECT_MANAGER));
        devUser = userRepository.save(new User("dev-risk@test.com", "hash", "Dev Risk", Role.DEVELOPER));
        outsiderUser = userRepository.save(new User("outsider@test.com", "hash", "Outsider", Role.DEVELOPER));

        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());
        devToken = jwtService.generateToken(devUser.getEmail(), devUser.getId(), devUser.getRole());
        outsiderToken = jwtService.generateToken(outsiderUser.getEmail(), outsiderUser.getId(), outsiderUser.getRole());

        project = projectRepository.save(new Project(
                "Risk Detection Alpha",
                "Project for validating 5 risk categories",
                ProjectStatus.ACTIVE,
                LocalDate.now().minusMonths(1),
                LocalDate.now().plusMonths(2),
                pmUser
        ));

        projectMemberRepository.save(new ProjectMember(project, pmUser, "PROJECT_MANAGER"));
        projectMemberRepository.save(new ProjectMember(project, devUser, "DEVELOPER"));
    }

    @AfterEach
    void tearDown() {
        dependencyRepository.deleteAll();
        draftRepository.deleteAll();
        taskRepository.deleteAll();
        milestoneRepository.deleteAll();
        epicRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Prompt 027 seeded test: Seed risks across all five categories and verify detection and evidence grounding")
    void seededProjectFlagsAllFiveRiskCategoriesWithEvidenceGrounding() throws Exception {
        LocalDate today = LocalDate.now();

        // Epic
        Epic epic = epicRepository.save(new Epic(project, "Core Epic", "Epic Description", EpicStatus.IN_PROGRESS));

        // 1. Introduce SCHEDULE RISK: overdue milestone & overdue task
        Milestone delayedMilestone = milestoneRepository.save(
                new Milestone(project, "Overdue Beta Release", today.minusDays(5), MilestoneStatus.PENDING)
        );
        Task overdueTask = taskRepository.save(
                new Task(project, epic, null, delayedMilestone, devUser, "Overdue Task", "Desc", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, 8.0, today.minusDays(3))
        );

        // 2. Introduce WORKLOAD RISK: assign devUser multiple heavy active tasks to trigger overload/imbalance
        Task task2 = taskRepository.save(
                new Task(project, epic, null, null, devUser, "Heavy Task 1", "Desc", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, 30.0, today.plusDays(5))
        );
        Task task3 = taskRepository.save(
                new Task(project, epic, null, null, devUser, "Heavy Task 2", "Desc", TaskStatus.TODO, TaskPriority.HIGH, 25.0, today.plusDays(6))
        );

        // 3. Introduce DEPENDENCY RISK: task4 is blocked by incomplete task2
        Task task4 = taskRepository.save(
                new Task(project, epic, null, null, pmUser, "Dependent Blocked Task", "Desc", TaskStatus.TODO, TaskPriority.MEDIUM, 10.0, today.plusDays(10))
        );
        dependencyRepository.save(new Dependency(task2, task4, DependencyType.BLOCKS));

        // 4. Introduce SCOPE RISK: unassigned and unestimated tasks
        Task unassignedTask = taskRepository.save(
                new Task(project, epic, null, null, null, "Unassigned Task", "Desc", TaskStatus.TODO, TaskPriority.LOW, null, today.plusDays(12))
        );

        // 5. COMPLETION RISK: completion rate is low with overdue deliverables
        // (total tasks = 5, completed = 0, completion rate = 0%)

        String responseJson = mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/risks")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId", is(project.getId().toString())))
                .andExpect(jsonPath("$.projectName", is("Risk Detection Alpha")))
                .andExpect(jsonPath("$.healthScore", lessThanOrEqualTo(100)))
                .andExpect(jsonPath("$.risks", hasSize(5)))
                .andReturn().getResponse().getContentAsString();

        JsonNode root = objectMapper.readTree(responseJson);
        JsonNode risks = root.get("risks");

        // Verify all 5 categories are present: SCHEDULE, WORKLOAD, DEPENDENCY, SCOPE, COMPLETION
        boolean hasSchedule = false;
        boolean hasWorkload = false;
        boolean hasDependency = false;
        boolean hasScope = false;
        boolean hasCompletion = false;

        for (JsonNode risk : risks) {
            String cat = risk.get("category").asText();
            String severity = risk.get("severity").asText();
            String explanation = risk.get("explanation").asText();
            JsonNode evidence = risk.get("deterministicEvidence");
            JsonNode refs = risk.get("evidenceItemReferences");

            assertThat(severity).isIn("LOW", "MEDIUM", "HIGH", "CRITICAL");
            assertThat(explanation).isNotEmpty();
            assertThat(evidence).isNotNull();
            assertThat(refs.size()).isGreaterThan(0);

            if ("SCHEDULE".equals(cat)) {
                hasSchedule = true;
                assertThat(severity).isEqualTo("HIGH");
                assertThat(evidence.get("overdueTasksCount").asLong()).isGreaterThanOrEqualTo(1);
                assertThat(evidence.get("delayedMilestonesCount").asLong()).isGreaterThanOrEqualTo(1);
            } else if ("WORKLOAD".equals(cat)) {
                hasWorkload = true;
                assertThat(evidence.get("overloadedMembersCount").asLong()).isGreaterThanOrEqualTo(1);
            } else if ("DEPENDENCY".equals(cat)) {
                hasDependency = true;
                assertThat(evidence.get("activeBlockedTasksCount").asLong()).isGreaterThanOrEqualTo(1);
            } else if ("SCOPE".equals(cat)) {
                hasScope = true;
                assertThat(evidence.get("unassignedTasksCount").asLong()).isGreaterThanOrEqualTo(1);
                assertThat(evidence.get("unestimatedTasksCount").asLong()).isGreaterThanOrEqualTo(1);
            } else if ("COMPLETION".equals(cat)) {
                hasCompletion = true;
                assertThat(evidence.get("completedTasks").asLong()).isEqualTo(0);
            }
        }

        assertThat(hasSchedule).isTrue();
        assertThat(hasWorkload).isTrue();
        assertThat(hasDependency).isTrue();
        assertThat(hasScope).isTrue();
        assertThat(hasCompletion).isTrue();
    }

    @Test
    @DisplayName("Non-member developer is rejected with 403 Forbidden")
    void nonMemberDeniedAccess() throws Exception {
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/risks")
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Project member developer has read access to risks endpoint")
    void projectMemberDeveloperAllowedAccess() throws Exception {
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/risks")
                        .header("Authorization", "Bearer " + devToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId", is(project.getId().toString())));
    }
}
