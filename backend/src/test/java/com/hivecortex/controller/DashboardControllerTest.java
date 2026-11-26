package com.hivecortex.controller;

import com.hivecortex.config.JwtService;
import com.hivecortex.entity.*;
import com.hivecortex.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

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
class DashboardControllerTest {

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
    private TaskRepository taskRepository;

    @Autowired
    private MilestoneRepository milestoneRepository;

    @Autowired
    private DependencyRepository dependencyRepository;

    @Autowired
    private CommentRepository commentRepository;

    private User pmUser;
    private User devMemberUser;
    private User devNonMemberUser;

    private Project project;
    private String pmToken;
    private String devMemberToken;
    private String devNonMemberToken;

    @BeforeEach
    void setUp() {
        dependencyRepository.deleteAll();
        commentRepository.deleteAll();
        taskRepository.deleteAll();
        milestoneRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm-dash@test.com", "hashed", "PM Dash", Role.PROJECT_MANAGER));
        devMemberUser = userRepository.save(new User("dev-dash@test.com", "hashed", "Dev Dash", Role.DEVELOPER));
        devNonMemberUser = userRepository.save(new User("nonmember-dash@test.com", "hashed", "Non Member", Role.DEVELOPER));

        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());
        devMemberToken = jwtService.generateToken(devMemberUser.getEmail(), devMemberUser.getId(), devMemberUser.getRole());
        devNonMemberToken = jwtService.generateToken(devNonMemberUser.getEmail(), devNonMemberUser.getId(), devNonMemberUser.getRole());

        project = projectRepository.save(new Project(
                "Dashboard Test Project",
                "Testing dashboard metrics and health score",
                ProjectStatus.ACTIVE,
                LocalDate.now(),
                LocalDate.now().plusMonths(3),
                pmUser
        ));

        projectMemberRepository.save(new ProjectMember(project, pmUser, "Project Manager"));
        projectMemberRepository.save(new ProjectMember(project, devMemberUser, "Developer"));
    }

    @Test
    @DisplayName("Empty project returns zeroed-out dashboard metrics and 100 HEALTHY score")
    void emptyProjectReturnsZeroedMetrics() throws Exception {
        mockMvc.perform(get("/api/v1/projects/{id}/dashboard", project.getId())
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId", is(project.getId().toString())))
                .andExpect(jsonPath("$.projectName", is("Dashboard Test Project")))
                .andExpect(jsonPath("$.totalTasks", is(0)))
                .andExpect(jsonPath("$.overdueTasksCount", is(0)))
                .andExpect(jsonPath("$.tasksDueNext7DaysCount", is(0)))
                .andExpect(jsonPath("$.totalMilestones", is(0)))
                .andExpect(jsonPath("$.completedMilestones", is(0)))
                .andExpect(jsonPath("$.milestoneCompletionPercentage", is(0.0)))
                .andExpect(jsonPath("$.healthScore.score", is(100)))
                .andExpect(jsonPath("$.healthScore.status", is("HEALTHY")));
    }

    @Test
    @DisplayName("Seeded project returns deterministic metrics and exact health score calculation")
    void seededProjectReturnsDeterministicMetrics() throws Exception {
        LocalDate today = LocalDate.now();

        // 1. Overdue task (due 3 days ago, TODO)
        taskRepository.save(new Task(project, null, null, null, devMemberUser, "Overdue Task", "Desc",
                TaskStatus.TODO, TaskPriority.HIGH, 4.0, today.minusDays(3)));

        // 2. Overdue task (due 1 day ago, BLOCKED)
        taskRepository.save(new Task(project, null, null, null, devMemberUser, "Blocked Overdue", "Desc",
                TaskStatus.BLOCKED, TaskPriority.CRITICAL, 6.0, today.minusDays(1)));

        // 3. Task due tomorrow (due in 1 day, IN_PROGRESS)
        taskRepository.save(new Task(project, null, null, null, devMemberUser, "Due Tomorrow", "Desc",
                TaskStatus.IN_PROGRESS, TaskPriority.MEDIUM, 3.0, today.plusDays(1)));

        // 4. Task due in 5 days (due in 5 days, IN_REVIEW)
        taskRepository.save(new Task(project, null, null, null, devMemberUser, "Due In 5 Days", "Desc",
                TaskStatus.IN_REVIEW, TaskPriority.LOW, 2.0, today.plusDays(5)));

        // 5. Task completed (due in past, but status DONE so not overdue)
        taskRepository.save(new Task(project, null, null, null, devMemberUser, "Done Task", "Desc",
                TaskStatus.DONE, TaskPriority.LOW, 5.0, today.minusDays(5)));

        // Total tasks = 5.
        // Active tasks = 4 (TODO: 1, BLOCKED: 1, IN_PROGRESS: 1, IN_REVIEW: 1).
        // Overdue active tasks = 2 ("Overdue Task", "Blocked Overdue").
        // Tasks due in next 7 days = 2 ("Due Tomorrow", "Due In 5 Days").
        // Blocked tasks = 1.

        // Milestones:
        // 1 Completed milestone
        milestoneRepository.save(new Milestone(project, "M1 Completed", today.minusDays(10), MilestoneStatus.COMPLETED));
        // 1 Delayed milestone
        milestoneRepository.save(new Milestone(project, "M2 Delayed", today.minusDays(2), MilestoneStatus.DELAYED));
        // Total milestones = 2, completed = 1 => 50.0% completion. Delayed or At-Risk = 1.

        // Expected Health Score calculation:
        // Active tasks = 4
        // Overdue penalty = (2 / 4) * 35 = 17.5
        // Blocked penalty = (1 / 4) * 30 = 7.5
        // Milestone delay penalty = (1 / 2) * 25 = 12.5
        // Total penalty = 17.5 + 7.5 + 12.5 = 37.5
        // Expected score = 100 - 37.5 = 62.5 => round = 63. Status = AT_RISK.

        mockMvc.perform(get("/api/v1/projects/{id}/dashboard", project.getId())
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTasks", is(5)))
                .andExpect(jsonPath("$.taskCountsByStatus.TODO", is(1)))
                .andExpect(jsonPath("$.taskCountsByStatus.BLOCKED", is(1)))
                .andExpect(jsonPath("$.taskCountsByStatus.IN_PROGRESS", is(1)))
                .andExpect(jsonPath("$.taskCountsByStatus.IN_REVIEW", is(1)))
                .andExpect(jsonPath("$.taskCountsByStatus.DONE", is(1)))
                .andExpect(jsonPath("$.overdueTasksCount", is(2)))
                .andExpect(jsonPath("$.overdueTasks", hasSize(2)))
                .andExpect(jsonPath("$.tasksDueNext7DaysCount", is(2)))
                .andExpect(jsonPath("$.tasksDueNext7Days", hasSize(2)))
                .andExpect(jsonPath("$.totalMilestones", is(2)))
                .andExpect(jsonPath("$.completedMilestones", is(1)))
                .andExpect(jsonPath("$.milestoneCompletionPercentage", is(50.0)))
                .andExpect(jsonPath("$.healthScore.score", is(63)))
                .andExpect(jsonPath("$.healthScore.status", is("AT_RISK")))
                .andExpect(jsonPath("$.healthScore.overduePenalty", is(17.5)))
                .andExpect(jsonPath("$.healthScore.blockedPenalty", is(7.5)))
                .andExpect(jsonPath("$.healthScore.milestoneDelayPenalty", is(12.5)));
    }

    @Test
    @DisplayName("GET /api/v1/projects/{id}/health-score endpoint returns standalone health score")
    void getStandaloneHealthScore() throws Exception {
        mockMvc.perform(get("/api/v1/projects/{id}/health-score", project.getId())
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId", is(project.getId().toString())))
                .andExpect(jsonPath("$.score", is(100)))
                .andExpect(jsonPath("$.status", is("HEALTHY")));
    }

    @Test
    @DisplayName("Non-member access to dashboard is rejected with 403 Forbidden")
    void nonMemberAccessForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/projects/{id}/dashboard", project.getId())
                        .header("Authorization", "Bearer " + devNonMemberToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/v1/projects/{id}/workload returns accurate per-member workload and flags")
    void getProjectWorkloadReturnsAccurateFlags() throws Exception {
        User dev2 = userRepository.save(new User("dev2-dash@test.com", "hashed", "Dev 2", Role.DEVELOPER));
        projectMemberRepository.save(new ProjectMember(project, dev2, "Developer"));

        // Assign 5 active tasks (total hours = 35.0) to devMemberUser -> OVERLOADED
        for (int i = 0; i < 5; i++) {
            taskRepository.save(new Task(project, null, null, null, devMemberUser, "Dev1 Task " + i, "Desc",
                    TaskStatus.IN_PROGRESS, TaskPriority.HIGH, 7.0, LocalDate.now().plusDays(3)));
        }

        // dev2 has 0 tasks -> UNDERUTILIZED
        // pmUser has 0 tasks -> UNDERUTILIZED

        mockMvc.perform(get("/api/v1/projects/{id}/workload", project.getId())
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId", is(project.getId().toString())))
                .andExpect(jsonPath("$.totalMembers", is(3)))
                .andExpect(jsonPath("$.overloadedCount", is(1)))
                .andExpect(jsonPath("$.underutilizedCount", is(2)))
                .andExpect(jsonPath("$.members", hasSize(3)));
    }
}
