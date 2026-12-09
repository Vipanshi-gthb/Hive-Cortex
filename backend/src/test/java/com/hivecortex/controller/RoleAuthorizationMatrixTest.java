package com.hivecortex.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.ai.GeminiClient;
import com.hivecortex.config.JwtService;
import com.hivecortex.dto.*;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Phase 24 Consolidated Authorization Boundary & Auth Flow Verification Matrix.
 * Confirms every role (PROJECT_MANAGER, DEVELOPER, STAKEHOLDER, non-member, unauthenticated)
 * is strictly enforced server-side across core and AI endpoints.
 */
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
class RoleAuthorizationMatrixTest {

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
    private MeetingRepository meetingRepository;

    @Autowired
    private MeetingExtractedChangeRepository meetingChangeRepository;

    @Autowired
    private AiGenerationDraftRepository draftRepository;

    @Autowired
    private ProjectBaselineRepository baselineRepository;

    @MockitoBean
    private GeminiClient geminiClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private User pmUser;
    private User devMember;
    private User stakeholderMember;
    private User outsiderDev;
    private Project project;
    private Meeting meeting;

    private String pmToken;
    private String devToken;
    private String stakeholderToken;
    private String outsiderToken;

    @BeforeEach
    void setUp() {
        meetingChangeRepository.deleteAll();
        meetingRepository.deleteAll();
        draftRepository.deleteAll();
        baselineRepository.deleteAll();
        taskRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm-rbac@test.com", "hash", "PM RBAC", Role.PROJECT_MANAGER));
        devMember = userRepository.save(new User("dev-rbac@test.com", "hash", "Dev RBAC", Role.DEVELOPER));
        stakeholderMember = userRepository.save(new User("stake-rbac@test.com", "hash", "Stake RBAC", Role.STAKEHOLDER));
        outsiderDev = userRepository.save(new User("outsider-rbac@test.com", "hash", "Outsider", Role.DEVELOPER));

        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());
        devToken = jwtService.generateToken(devMember.getEmail(), devMember.getId(), devMember.getRole());
        stakeholderToken = jwtService.generateToken(stakeholderMember.getEmail(), stakeholderMember.getId(), stakeholderMember.getRole());
        outsiderToken = jwtService.generateToken(outsiderDev.getEmail(), outsiderDev.getId(), outsiderDev.getRole());

        project = projectRepository.save(new Project(
                "RBAC Matrix Project",
                "Security boundary test",
                ProjectStatus.ACTIVE,
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                pmUser
        ));
        projectMemberRepository.save(new ProjectMember(project, pmUser, "PROJECT_MANAGER"));
        projectMemberRepository.save(new ProjectMember(project, devMember, "DEVELOPER"));
        projectMemberRepository.save(new ProjectMember(project, stakeholderMember, "STAKEHOLDER"));

        taskRepository.save(new Task(project, null, null, null, devMember, "Seeded Task 1", "", TaskStatus.DONE, TaskPriority.MEDIUM, 4.0, LocalDate.now().plusDays(2)));
        taskRepository.save(new Task(project, null, null, null, devMember, "Seeded Task 2", "", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, 8.0, LocalDate.now().plusDays(5)));

        meeting = meetingRepository.save(new Meeting(project, "Sync", "Notes", "Summary", pmUser));
    }

    @AfterEach
    void tearDown() {
        meetingChangeRepository.deleteAll();
        meetingRepository.deleteAll();
        draftRepository.deleteAll();
        baselineRepository.deleteAll();
        taskRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Full HTTP Auth Register + Login + Conflict + Bad Credentials flow")
    void authRegisterAndLoginIntegrationFlow() throws Exception {
        RegisterRequest reg = new RegisterRequest("fresh-user@test.com", "StrongPass123!", "Fresh User", Role.DEVELOPER);
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.role", org.hamcrest.Matchers.is("DEVELOPER")));

        // Duplicate registration -> 409 Conflict
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isConflict());

        // Valid login -> 200 OK
        LoginRequest login = new LoginRequest("fresh-user@test.com", "StrongPass123!");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        // Invalid password -> 401 Unauthorized
        LoginRequest badLogin = new LoginRequest("fresh-user@test.com", "WrongPass!");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badLogin)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("PM-only endpoints reject DEVELOPER, STAKEHOLDER (403) and unauthenticated (401)")
    void pmOnlyBoundariesEnforced() throws Exception {
        // 1. Create Project
        ProjectRequest projReq = new ProjectRequest("New Project", "Desc", ProjectStatus.PLANNING, null, null);
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projReq)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projReq)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + stakeholderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projReq)))
                .andExpect(status().isForbidden());

        // 2. AI Project Plan Generation + Draft Approval/Discard
        PlanGenerationRequest aiPlanReq = new PlanGenerationRequest("Build analytics engine");
        mockMvc.perform(post("/api/v1/ai/plan")
                        .header("Authorization", "Bearer " + stakeholderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(aiPlanReq)))
                .andExpect(status().isForbidden());

        UUID fakeDraftId = UUID.randomUUID();
        mockMvc.perform(post("/api/v1/ai/plan-drafts/{id}/approve", fakeDraftId)
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/ai/plan-drafts/{id}/discard", fakeDraftId)
                        .header("Authorization", "Bearer " + devToken))
                .andExpect(status().isForbidden());

        // 3. Baseline capture
        mockMvc.perform(post("/api/v1/projects/{id}/baseline", project.getId())
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        // 4. Meeting apply / discard
        mockMvc.perform(post("/api/v1/meetings/{id}/apply-changes", meeting.getId())
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/meetings/{id}/discard", meeting.getId())
                        .header("Authorization", "Bearer " + stakeholderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Stakeholder member has read-only access and is blocked from all write/mutation endpoints")
    void stakeholderReadOnlyBoundaryEnforced() throws Exception {
        // Read endpoints succeed (200)
        mockMvc.perform(get("/api/v1/projects/{id}", project.getId())
                        .header("Authorization", "Bearer " + stakeholderToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/projects/{id}/dashboard", project.getId())
                        .header("Authorization", "Bearer " + stakeholderToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/projects/{id}/risks", project.getId())
                        .header("Authorization", "Bearer " + stakeholderToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/projects/{id}/retrospective", project.getId())
                        .header("Authorization", "Bearer " + stakeholderToken))
                .andExpect(status().isOk());

        // Write/Upload/Analysis endpoints rejected (403)
        TaskRequest taskReq = new TaskRequest("Unauthorized Task", "", TaskStatus.TODO, TaskPriority.LOW, null, null, null, null, 2.0, null);
        mockMvc.perform(post("/api/v1/projects/{id}/tasks", project.getId())
                        .header("Authorization", "Bearer " + stakeholderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(taskReq)))
                .andExpect(status().isForbidden());

        MockMultipartFile docFile = new MockMultipartFile("file", "note.txt", "text/plain", "text".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/v1/projects/{id}/documents", project.getId())
                        .file(docFile)
                        .header("Authorization", "Bearer " + stakeholderToken))
                .andExpect(status().isForbidden());

        MeetingAnalysisRequest meetingReq = new MeetingAnalysisRequest("Notes", "Transcript");
        mockMvc.perform(post("/api/v1/projects/{id}/meetings", project.getId())
                        .header("Authorization", "Bearer " + stakeholderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(meetingReq)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Non-member developer is denied access to every project-scoped endpoint")
    void nonMemberProjectIsolationEnforced() throws Exception {
        mockMvc.perform(get("/api/v1/projects/{id}", project.getId())
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/projects/{id}/dashboard", project.getId())
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/projects/{id}/risks", project.getId())
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/projects/{id}/dependency-graph", project.getId())
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/projects/{id}/critical-path", project.getId())
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/projects/{id}/retrospective", project.getId())
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/projects/{id}/simulate", project.getId())
                        .header("Authorization", "Bearer " + outsiderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SimulationRequest("MEMBER_UNAVAILABLE", devMember.getId(), null, 3, false))))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/v1/projects/{id}/brain/query", project.getId())
                        .header("Authorization", "Bearer " + outsiderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RagQueryRequest("Query?", 5))))
                .andExpect(status().isForbidden());
    }
}
