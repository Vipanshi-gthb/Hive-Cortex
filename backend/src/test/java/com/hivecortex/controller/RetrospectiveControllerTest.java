package com.hivecortex.controller;

import com.hivecortex.ai.GeminiClient;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
class RetrospectiveControllerTest {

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
    private SprintRepository sprintRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private DependencyRepository dependencyRepository;

    @Autowired
    private RetrospectiveReportRepository retrospectiveReportRepository;

    @MockitoBean
    private GeminiClient geminiClient;

    private User pmUser;
    private User devUser;
    private Project project;
    private Sprint completedSprint;
    private Sprint emptySprint;
    private String pmToken;

    @BeforeEach
    void setUp() {
        retrospectiveReportRepository.deleteAll();
        dependencyRepository.deleteAll();
        taskRepository.deleteAll();
        sprintRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm-retro@test.com", "hash", "PM Retro", Role.PROJECT_MANAGER));
        devUser = userRepository.save(new User("dev-retro@test.com", "hash", "Ananya Dev", Role.DEVELOPER));
        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());

        LocalDate today = LocalDate.now();
        project = projectRepository.save(new Project("Retro Core", "Testing sprint retrospective", ProjectStatus.ACTIVE, today.minusDays(20), today.plusDays(20), pmUser));
        projectMemberRepository.save(new ProjectMember(project, pmUser, "PROJECT_MANAGER"));
        projectMemberRepository.save(new ProjectMember(project, devUser, "DEVELOPER"));

        completedSprint = sprintRepository.save(new Sprint(project, "Sprint 2 - Checkout", today.minusDays(14), today.minusDays(1), SprintStatus.COMPLETED));
        emptySprint = sprintRepository.save(new Sprint(project, "Sprint 9 - Empty", today.plusDays(10), today.plusDays(24), SprintStatus.PLANNED));

        // On-time completed task
        Task t1 = taskRepository.save(new Task(project, null, completedSprint, null, devUser, "OAuth Token Refresh", "", TaskStatus.DONE, TaskPriority.HIGH, 8.0, today.minusDays(5)));
        // Upstream blocker + delayed blocked task
        Task blocker = taskRepository.save(new Task(project, null, completedSprint, null, devUser, "Redis Cluster Provisioning", "", TaskStatus.IN_PROGRESS, TaskPriority.CRITICAL, 35.0, today.minusDays(3)));
        Task delayed = taskRepository.save(new Task(project, null, completedSprint, null, devUser, "Payment Webhook Retry", "", TaskStatus.BLOCKED, TaskPriority.HIGH, 16.0, today.minusDays(2)));
        dependencyRepository.save(new Dependency(blocker, delayed, DependencyType.BLOCKS));
    }

    @AfterEach
    void tearDown() {
        retrospectiveReportRepository.deleteAll();
        dependencyRepository.deleteAll();
        taskRepository.deleteAll();
        sprintRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Seeded sprint generates evidence-grounded retrospective and persists history")
    void seededSprintGeneratesAccurateRetrospectiveAndHistory() throws Exception {
        when(geminiClient.isConfigured()).thenReturn(true);
        when(geminiClient.generateJson(anyString(), contains("Payment Webhook Retry")))
                .thenReturn("""
                        {
                          "executiveSummary": "Sprint 2 completed OAuth Token Refresh while Payment Webhook Retry slipped due to Redis Cluster Provisioning.",
                          "wentWell": ["Delivered OAuth Token Refresh on time."],
                          "wentWrong": ["Payment Webhook Retry missed its deadline while blocked."],
                          "bottlenecks": ["Redis Cluster Provisioning blocked Payment Webhook Retry."],
                          "rootCauses": ["Ananya Dev carried heavy active workload alongside upstream infra blocker."],
                          "workloadIssues": ["Ananya Dev had 51.0h across active tasks."],
                          "scopeIssues": ["No baseline capture recorded for Sprint 2."],
                          "lessonsLearned": ["De-risk infra blockers prior to dependent payment stories."],
                          "recommendations": ["Rebalance Redis Cluster Provisioning or split webhook testing."]
                        }
                        """);

        mockMvc.perform(get("/api/v1/projects/{id}/retrospective", project.getId())
                        .param("sprintId", completedSprint.getId().toString())
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sufficientData", is(true)))
                .andExpect(jsonPath("$.aiAvailable", is(true)))
                .andExpect(jsonPath("$.evidenceSummary.totalTasks", is(3)))
                .andExpect(jsonPath("$.evidenceSummary.completedTasks", is(1)))
                .andExpect(jsonPath("$.evidenceSummary.delayedTasks", is(2)))
                .andExpect(jsonPath("$.executiveSummary", containsString("Payment Webhook Retry")))
                .andExpect(jsonPath("$.bottlenecks[0]", containsString("Redis Cluster Provisioning")));

        // Verify persisted history
        mockMvc.perform(get("/api/v1/projects/{id}/retrospectives", project.getId())
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].scopeLabel", is("Sprint: Sprint 2 - Checkout")));
    }

    @Test
    @DisplayName("Empty sprint returns honest insufficient-data message instead of generic filler")
    void emptySprintReturnsInsufficientData() throws Exception {
        mockMvc.perform(get("/api/v1/projects/{id}/retrospective", project.getId())
                        .param("sprintId", emptySprint.getId().toString())
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sufficientData", is(false)))
                .andExpect(jsonPath("$.executiveSummary", containsString("Not enough data")));
    }
}
