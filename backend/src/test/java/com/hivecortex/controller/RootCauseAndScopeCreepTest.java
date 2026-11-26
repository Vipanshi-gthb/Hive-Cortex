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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class RootCauseAndScopeCreepTest {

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
    private ProjectBaselineRepository projectBaselineRepository;

    @Autowired
    private AiGenerationDraftRepository draftRepository;

    private User pmUser;
    private User devUser;
    private Project project;
    private String pmToken;
    private String devToken;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        dependencyRepository.deleteAll();
        draftRepository.deleteAll();
        projectBaselineRepository.deleteAll();
        taskRepository.deleteAll();
        milestoneRepository.deleteAll();
        epicRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm-rc@test.com", "hash", "PM RC", Role.PROJECT_MANAGER));
        devUser = userRepository.save(new User("dev-rc@test.com", "hash", "Dev RC", Role.DEVELOPER));

        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());
        devToken = jwtService.generateToken(devUser.getEmail(), devUser.getId(), devUser.getRole());

        project = projectRepository.save(new Project(
                "Root Cause & Scope Project",
                "Testing phase 14 capabilities",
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
        projectBaselineRepository.deleteAll();
        taskRepository.deleteAll();
        milestoneRepository.deleteAll();
        epicRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Prompt 028: Milestone root-cause traversal traces exact blocker chain to overloaded assignee")
    void milestoneRootCauseTracesBlockerChain() throws Exception {
        LocalDate today = LocalDate.now();
        Epic epic = epicRepository.save(new Epic(project, "Auth Module", "Desc", EpicStatus.IN_PROGRESS));

        // Milestone overdue
        Milestone releaseM = milestoneRepository.save(new Milestone(project, "v1.0 Release", today.minusDays(4), MilestoneStatus.PENDING));

        // Task 1 belongs to Milestone
        Task milestoneTask = taskRepository.save(new Task(
                project, epic, null, releaseM, pmUser, "Deploy to Staging", "Desc", TaskStatus.TODO, TaskPriority.HIGH, 4.0, today.minusDays(2)
        ));

        // Task 2 blocks Task 1 and is assigned to devUser (who has heavy tasks)
        Task blockerTask = taskRepository.save(new Task(
                project, epic, null, null, devUser, "Core Security Audit", "Desc", TaskStatus.IN_PROGRESS, TaskPriority.CRITICAL, 35.0, today.minusDays(3)
        ));
        // Dev user second task to make them overloaded
        taskRepository.save(new Task(
                project, epic, null, null, devUser, "Database Migration", "Desc", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, 30.0, today.plusDays(5)
        ));

        dependencyRepository.save(new Dependency(blockerTask, milestoneTask, DependencyType.BLOCKS));

        String res = mockMvc.perform(get("/api/v1/milestones/" + releaseM.getId() + "/root-cause")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.milestoneId", is(releaseM.getId().toString())))
                .andExpect(jsonPath("$.delayed", is(true)))
                .andExpect(jsonPath("$.blockersIdentified", is(true)))
                .andExpect(jsonPath("$.blockerChain", hasSize(greaterThanOrEqualTo(2))))
                .andReturn().getResponse().getContentAsString();

        JsonNode root = objectMapper.readTree(res);
        JsonNode chain = root.get("blockerChain");

        boolean foundBlocker = false;
        for (JsonNode node : chain) {
            if (node.get("taskId").asText().equals(blockerTask.getId().toString())) {
                foundBlocker = true;
                assertThat(node.get("assigneeName").asText()).isEqualTo("Dev RC");
                assertThat(node.get("assigneeOverloaded").asBoolean()).isTrue();
                assertThat(node.get("overdue").asBoolean()).isTrue();
            }
        }
        assertThat(foundBlocker).isTrue();
    }

    @Test
    @DisplayName("Prompt 028: On-track milestone returns honest no-blocker response")
    void onTrackMilestoneReturnsNoBlockersResponse() throws Exception {
        LocalDate today = LocalDate.now();
        Milestone futureM = milestoneRepository.save(new Milestone(project, "Future Milestone", today.plusMonths(1), MilestoneStatus.PENDING));

        mockMvc.perform(get("/api/v1/milestones/" + futureM.getId() + "/root-cause")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.delayed", is(false)))
                .andExpect(jsonPath("$.blockersIdentified", is(false)))
                .andExpect(jsonPath("$.rootCauseSummary", containsString("no identified blockers")));
    }

    @Test
    @DisplayName("Prompt 029: Scope creep detection with before/after baseline comparison")
    void scopeCreepDetectionWithBaselineComparison() throws Exception {
        Epic epic = epicRepository.save(new Epic(project, "MVP Scope", "Desc", EpicStatus.IN_PROGRESS));

        // 1. Project has 4 tasks initially (20 hours total)
        taskRepository.save(new Task(project, epic, null, null, devUser, "T1", "D", TaskStatus.DONE, TaskPriority.MEDIUM, 5.0, LocalDate.now()));
        taskRepository.save(new Task(project, epic, null, null, devUser, "T2", "D", TaskStatus.DONE, TaskPriority.MEDIUM, 5.0, LocalDate.now()));
        taskRepository.save(new Task(project, epic, null, null, devUser, "T3", "D", TaskStatus.IN_PROGRESS, TaskPriority.MEDIUM, 5.0, LocalDate.now()));
        taskRepository.save(new Task(project, epic, null, null, devUser, "T4", "D", TaskStatus.TODO, TaskPriority.MEDIUM, 5.0, LocalDate.now()));

        // 2. Capture baseline: 4 tasks, 20.0 hours
        mockMvc.perform(post("/api/v1/projects/" + project.getId() + "/baseline")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baselineTaskCount", is(4)))
                .andExpect(jsonPath("$.baselineTotalEstimateHours", is(20.0)));

        // 3. Before adding tasks, scope creep is 0%
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/scope-creep")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurable", is(true)))
                .andExpect(jsonPath("$.scopeCreepDetected", is(false)))
                .andExpect(jsonPath("$.addedTaskCount", is(0)));

        // 4. Now add 4 new tasks (+100% growth) to trigger scope creep
        taskRepository.save(new Task(project, epic, null, null, devUser, "Creep 1", "D", TaskStatus.TODO, TaskPriority.HIGH, 10.0, LocalDate.now()));
        taskRepository.save(new Task(project, epic, null, null, devUser, "Creep 2", "D", TaskStatus.TODO, TaskPriority.HIGH, 10.0, LocalDate.now()));
        taskRepository.save(new Task(project, epic, null, null, devUser, "Creep 3", "D", TaskStatus.TODO, TaskPriority.HIGH, 10.0, LocalDate.now()));
        taskRepository.save(new Task(project, epic, null, null, devUser, "Creep 4", "D", TaskStatus.TODO, TaskPriority.HIGH, 10.0, LocalDate.now()));

        // 5. Detect scope creep: 8 tasks vs 4 baseline (+100.0% growth)
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/scope-creep")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurable", is(true)))
                .andExpect(jsonPath("$.scopeCreepDetected", is(true)))
                .andExpect(jsonPath("$.baselineTaskCount", is(4)))
                .andExpect(jsonPath("$.currentTaskCount", is(8)))
                .andExpect(jsonPath("$.addedTaskCount", is(4)))
                .andExpect(jsonPath("$.taskGrowthPercent", is(100.0)))
                .andExpect(jsonPath("$.aiExplanation", containsString("Scope creep detected")));
    }

    @Test
    @DisplayName("Prompt 029: Project without baseline reports scope creep as not measurable")
    void unbaselinedProjectReportsNotMeasurable() throws Exception {
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/scope-creep")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurable", is(false)))
                .andExpect(jsonPath("$.scopeCreepDetected", is(false)))
                .andExpect(jsonPath("$.aiExplanation", containsString("not measurable until a baseline snapshot is created")));
    }
}
