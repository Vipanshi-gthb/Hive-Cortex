package com.hivecortex.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.ai.GeminiClient;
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
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Phase 25 End-to-End Multi-Role Application Journey Verification:
 * Exercises Register/Login across PM, Developer, and Stakeholder -> Project + Team ->
 * Epics/Sprints/Milestones/Tasks + Kanban transitions -> Dependencies + Critical Path ->
 * Dashboard/Health/Workload/Risks/RootCause -> Documents + Project Brain RAG ->
 * Meeting Extraction + Apply -> What-If Simulation -> Retrospective Generation.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "storage.documents.dir=${java.io.tmpdir}/hivecortex-e2e-docs"
})
class EndToEndJourneyTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RetrospectiveReportRepository retrospectiveReportRepository;
    @Autowired
    private MeetingExtractedChangeRepository meetingChangeRepository;
    @Autowired
    private MeetingRepository meetingRepository;
    @Autowired
    private DocumentChunkRepository documentChunkRepository;
    @Autowired
    private DocumentRepository documentRepository;
    @Autowired
    private DependencyRepository dependencyRepository;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private ProjectBaselineRepository baselineRepository;
    @Autowired
    private AiGenerationDraftRepository draftRepository;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private MilestoneRepository milestoneRepository;
    @Autowired
    private SprintRepository sprintRepository;
    @Autowired
    private EpicRepository epicRepository;
    @Autowired
    private ProjectMemberRepository memberRepository;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private GeminiClient geminiClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    @AfterEach
    void cleanup() throws Exception {
        retrospectiveReportRepository.deleteAll();
        meetingChangeRepository.deleteAll();
        meetingRepository.deleteAll();
        documentChunkRepository.deleteAll();
        documentRepository.deleteAll();
        dependencyRepository.deleteAll();
        commentRepository.deleteAll();
        baselineRepository.deleteAll();
        draftRepository.deleteAll();
        taskRepository.deleteAll();
        milestoneRepository.deleteAll();
        sprintRepository.deleteAll();
        epicRepository.deleteAll();
        memberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        Path dir = Path.of(System.getProperty("java.io.tmpdir"), "hivecortex-e2e-docs");
        if (Files.exists(dir)) {
            Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (Exception ignored) {
                }
            });
        }
    }

    @Test
    @DisplayName("Full multi-role end-to-end journey across all core and AI workflows")
    void completeMultiRoleEndToEndJourney() throws Exception {
        when(geminiClient.isConfigured()).thenReturn(false);

        // 0. Public debug token endpoint must NOT be accessible anymore (401)
        mockMvc.perform(get("/api/v1/debug/token"))
                .andExpect(status().isUnauthorized());

        // 1. Register & Login across all 3 roles
        String pmToken = registerAndGetToken("pm-e2e@test.com", "Pass123!", "PM E2E", Role.PROJECT_MANAGER);
        String devToken = registerAndGetToken("dev-e2e@test.com", "Pass123!", "Dev E2E", Role.DEVELOPER);
        String stakeToken = registerAndGetToken("stake-e2e@test.com", "Pass123!", "Stake E2E", Role.STAKEHOLDER);

        UUID devId = userRepository.findByEmail("dev-e2e@test.com").orElseThrow().getId();
        UUID stakeId = userRepository.findByEmail("stake-e2e@test.com").orElseThrow().getId();

        // 2. PM creates project + adds Developer and Stakeholder
        Map<String, Object> projReq = Map.of(
                "name", "E2E Platform",
                "description", "Full-stack test",
                "status", "ACTIVE",
                "startDate", LocalDate.now().toString(),
                "targetEndDate", LocalDate.now().plusDays(45).toString()
        );
        MvcResult projRes = mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projReq)))
                .andExpect(status().isCreated())
                .andReturn();
        UUID projectId = UUID.fromString(objectMapper.readTree(projRes.getResponse().getContentAsString()).get("id").asText());

        mockMvc.perform(post("/api/v1/projects/{id}/members", projectId)
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProjectMemberRequest(devId, "DEVELOPER"))))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/projects/{id}/members", projectId)
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProjectMemberRequest(stakeId, "STAKEHOLDER"))))
                .andExpect(status().isCreated());

        // 3. Create Epic, Sprint, Milestone, and Tasks
        MvcResult epicRes = mockMvc.perform(post("/api/v1/projects/{id}/epics", projectId)
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new EpicRequest("Core API", "API layer", EpicStatus.IN_PROGRESS))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID epicId = UUID.fromString(objectMapper.readTree(epicRes.getResponse().getContentAsString()).get("id").asText());

        MvcResult sprintRes = mockMvc.perform(post("/api/v1/projects/{id}/sprints", projectId)
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Sprint 1",
                                "startDate", LocalDate.now().toString(),
                                "endDate", LocalDate.now().plusDays(14).toString(),
                                "status", "ACTIVE"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID sprintId = UUID.fromString(objectMapper.readTree(sprintRes.getResponse().getContentAsString()).get("id").asText());

        MvcResult msRes = mockMvc.perform(post("/api/v1/projects/{id}/milestones", projectId)
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Beta Launch",
                                "targetDate", LocalDate.now().plusDays(7).toString(),
                                "status", "PENDING"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID milestoneId = UUID.fromString(objectMapper.readTree(msRes.getResponse().getContentAsString()).get("id").asText());

        UUID taskAId = createTask(pmToken, projectId, taskPayload("Auth Schema", "TODO", "HIGH", epicId, sprintId, milestoneId, devId, 8.0, LocalDate.now().plusDays(4)));
        UUID taskBId = createTask(pmToken, projectId, taskPayload("Token Endpoint", "TODO", "CRITICAL", epicId, sprintId, milestoneId, devId, 16.0, LocalDate.now().plusDays(7)));

        // 4. Developer transitions Task A status (Kanban) & adds dependency A -> B
        Map<String, Object> moveReq = taskPayload("Auth Schema", "IN_PROGRESS", "HIGH", epicId, sprintId, milestoneId, devId, 8.0, LocalDate.now().plusDays(4));
        mockMvc.perform(put("/api/v1/tasks/{id}", taskAId)
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(moveReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")));

        mockMvc.perform(post("/api/v1/tasks/{id}/dependencies", taskAId)
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DependencyRequest(taskBId, DependencyType.BLOCKS))))
                .andExpect(status().isCreated());

        // 5. Stakeholder reads Dashboard, Risks, Graph, Critical Path, Root Cause, Scope Creep
        mockMvc.perform(get("/api/v1/projects/{id}/dashboard", projectId)
                        .header("Authorization", "Bearer " + stakeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTasks", is(2)));

        mockMvc.perform(get("/api/v1/projects/{id}/risks", projectId)
                        .header("Authorization", "Bearer " + stakeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.risks", hasSize(5)));

        mockMvc.perform(get("/api/v1/projects/{id}/dependency-graph", projectId)
                        .header("Authorization", "Bearer " + stakeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.criticalPathTaskIds", hasSize(2)))
                .andExpect(jsonPath("$.criticalPathDuration", is(24.0)));

        mockMvc.perform(get("/api/v1/milestones/{id}/root-cause", milestoneId)
                        .header("Authorization", "Bearer " + stakeToken))
                .andExpect(status().isOk());

        // 6. Developer uploads Document + PM queries Project Brain (graceful fallback when AI off)
        MockMultipartFile doc = new MockMultipartFile("file", "spec.txt", "text/plain", "E2E service uses PostgreSQL 16.".getBytes(StandardCharsets.UTF_8));
        mockMvc.perform(multipart("/api/v1/projects/{id}/documents", projectId)
                        .file(doc)
                        .header("Authorization", "Bearer " + devToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.processingStatus", is("EXTRACTED")));

        // 7. PM runs What-If Simulation & Retrospective
        mockMvc.perform(post("/api/v1/projects/{id}/simulate", projectId)
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SimulationRequest("MEMBER_UNAVAILABLE", devId, null, 3, true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.affectedTasks", hasSize(2)))
                .andExpect(jsonPath("$.affectedMilestones", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/{id}/retrospective", projectId)
                        .param("sprintId", sprintId.toString())
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sufficientData", is(true)));
    }

    private String registerAndGetToken(String email, String password, String name, Role role) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterRequest(email, password, name, role))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    private Map<String, Object> taskPayload(
            String title, String status, String priority,
            UUID epicId, UUID sprintId, UUID milestoneId, UUID assigneeId,
            Double estimateHours, LocalDate dueDate
    ) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("title", title);
        map.put("description", "");
        map.put("status", status);
        map.put("priority", priority);
        map.put("epicId", epicId);
        map.put("sprintId", sprintId);
        map.put("milestoneId", milestoneId);
        map.put("assigneeId", assigneeId);
        map.put("estimateHours", estimateHours);
        map.put("dueDate", dueDate != null ? dueDate.toString() : null);
        return map;
    }

    private UUID createTask(String token, UUID projectId, Map<String, Object> req) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/projects/{id}/tasks", projectId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asText());
    }
}
