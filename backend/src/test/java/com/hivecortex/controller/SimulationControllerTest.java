package com.hivecortex.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.ai.GeminiClient;
import com.hivecortex.config.JwtService;
import com.hivecortex.dto.SimulationRequest;
import com.hivecortex.entity.*;
import com.hivecortex.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class SimulationControllerTest {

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
    private MilestoneRepository milestoneRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private DependencyRepository dependencyRepository;

    @MockitoBean
    private GeminiClient geminiClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private User pmUser;
    private User devUser;
    private Project project;
    private Milestone milestone;
    private Task upstreamTask;
    private Task downstreamTask;
    private String pmToken;

    @BeforeEach
    void setUp() {
        dependencyRepository.deleteAll();
        taskRepository.deleteAll();
        milestoneRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm-sim@test.com", "hash", "PM Sim", Role.PROJECT_MANAGER));
        devUser = userRepository.save(new User("dev-sim@test.com", "hash", "Dev Sim", Role.DEVELOPER));
        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());

        LocalDate today = LocalDate.now();
        project = projectRepository.save(new Project("Sim Core", "Testing simulation", ProjectStatus.ACTIVE, today, today.plusDays(30), pmUser));
        projectMemberRepository.save(new ProjectMember(project, pmUser, "PROJECT_MANAGER"));
        projectMemberRepository.save(new ProjectMember(project, devUser, "DEVELOPER"));

        milestone = milestoneRepository.save(new Milestone(project, "Alpha Milestone", today.plusDays(6), MilestoneStatus.PENDING));
        upstreamTask = taskRepository.save(new Task(project, null, null, null, devUser, "Core API", "", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, 8.0, today.plusDays(5)));
        downstreamTask = taskRepository.save(new Task(project, null, null, milestone, pmUser, "UI Wiring", "", TaskStatus.TODO, TaskPriority.CRITICAL, 16.0, today.plusDays(6)));
        dependencyRepository.save(new Dependency(upstreamTask, downstreamTask, DependencyType.BLOCKS));
    }

    @AfterEach
    void tearDown() {
        dependencyRepository.deleteAll();
        taskRepository.deleteAll();
        milestoneRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /simulate returns deterministic downstream shift and grounded AI narration")
    void simulateReturnsShiftedDatesAndGroundedNarration() throws Exception {
        when(geminiClient.isConfigured()).thenReturn(true);
        when(geminiClient.generateJson(anyString(), anyString()))
                .thenReturn("""
                        {
                          "narration": "If Dev Sim is unavailable for 4 days, Core API slips 4 days, delaying UI Wiring and Alpha Milestone by 5 days."
                        }
                        """);

        SimulationRequest req = new SimulationRequest("MEMBER_UNAVAILABLE", devUser.getId(), null, 4, true);

        mockMvc.perform(post("/api/v1/projects/{id}/simulate", project.getId())
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.affectedTasks", hasSize(2)))
                .andExpect(jsonPath("$.affectedMilestones", hasSize(1)))
                .andExpect(jsonPath("$.affectedMilestones[0].title", is("Alpha Milestone")))
                .andExpect(jsonPath("$.affectedMilestones[0].shiftDays", is(5)))
                .andExpect(jsonPath("$.aiAvailable", is(true)))
                .andExpect(jsonPath("$.aiNarration", containsString("Alpha Milestone")));
    }

    @Test
    @DisplayName("Invalid non-member input returns 400 Bad Request")
    void invalidNonMemberInputReturns400() throws Exception {
        SimulationRequest req = new SimulationRequest("MEMBER_UNAVAILABLE", UUID.randomUUID(), null, 3, false);

        mockMvc.perform(post("/api/v1/projects/{id}/simulate", project.getId())
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code", is("BAD_REQUEST")));
    }
}
