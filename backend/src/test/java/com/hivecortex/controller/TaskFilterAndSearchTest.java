package com.hivecortex.controller;

import com.hivecortex.config.JwtService;
import com.hivecortex.entity.*;
import com.hivecortex.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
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
class TaskFilterAndSearchTest {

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
    private SprintRepository sprintRepository;

    @Autowired
    private MilestoneRepository milestoneRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private CommentRepository commentRepository;

    private User pmUser;
    private User devUser;
    private Project project;
    private Epic epic1;
    private Epic epic2;
    private Sprint sprint1;
    private String token;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        taskRepository.deleteAll();
        milestoneRepository.deleteAll();
        sprintRepository.deleteAll();
        epicRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm@hivecortex.com", "hash", "Patricia Manager", Role.PROJECT_MANAGER));
        devUser = userRepository.save(new User("dev@hivecortex.com", "hash", "Dave Dev", Role.DEVELOPER));
        token = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());

        project = projectRepository.save(new Project("Test Project", "Desc", ProjectStatus.ACTIVE, LocalDate.now(), LocalDate.now().plusMonths(3), pmUser));

        projectMemberRepository.save(new ProjectMember(project, pmUser, "PM"));
        projectMemberRepository.save(new ProjectMember(project, devUser, "Dev"));

        epic1 = epicRepository.save(new Epic(project, "Auth Epic", "Auth module", EpicStatus.IN_PROGRESS));
        epic2 = epicRepository.save(new Epic(project, "Billing Epic", "Billing module", EpicStatus.PLANNING));
        sprint1 = sprintRepository.save(new Sprint(project, "Sprint 1", LocalDate.now(), LocalDate.now().plusWeeks(2), SprintStatus.ACTIVE));

        // Task A: IN_PROGRESS, HIGH, epic1, sprint1, assigned to devUser
        taskRepository.save(new Task(project, epic1, sprint1, null, devUser, "Implement JWT Auth", "Token generation logic", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, 5.0, LocalDate.now().plusDays(2)));

        // Task B: TODO, HIGH, epic1, unassigned
        taskRepository.save(new Task(project, epic1, null, null, null, "Setup OAuth2 Google", "Login via Google account", TaskStatus.TODO, TaskPriority.HIGH, 8.0, LocalDate.now().plusDays(5)));

        // Task C: DONE, LOW, epic2, assigned to devUser
        taskRepository.save(new Task(project, epic2, null, null, devUser, "Stripe Webhook Handler", "Handle payment events", TaskStatus.DONE, TaskPriority.LOW, 3.0, LocalDate.now().minusDays(1)));
    }

    @Test
    void filterByStatus() throws Exception {
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/tasks?status=IN_PROGRESS")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Implement JWT Auth")));
    }

    @Test
    void filterByPriority() throws Exception {
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/tasks?priority=HIGH")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void filterByAssignee() throws Exception {
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/tasks?assignee=" + devUser.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void filterByEpicAndSprint() throws Exception {
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/tasks?epic=" + epic1.getId() + "&sprint=" + sprint1.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Implement JWT Auth")));
    }

    @Test
    void searchByQuery() throws Exception {
        // Search by title substring
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/tasks?q=jwt")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Implement JWT Auth")));

        // Search by description substring
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/tasks?q=payment")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Stripe Webhook Handler")));
    }

    @Test
    void combinedFilters() throws Exception {
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/tasks?status=IN_PROGRESS&priority=HIGH&q=Auth&assignee=" + devUser.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Implement JWT Auth")));
    }

    @Test
    void invalidStatusReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/tasks?status=INVALID_STATUS")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code", is("BAD_REQUEST")));
    }
}
