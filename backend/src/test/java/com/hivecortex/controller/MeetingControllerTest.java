package com.hivecortex.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.ai.GeminiClient;
import com.hivecortex.config.JwtService;
import com.hivecortex.dto.MeetingAnalysisRequest;
import com.hivecortex.dto.MeetingChangesActionRequest;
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
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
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
class MeetingControllerTest {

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
    private MeetingRepository meetingRepository;

    @Autowired
    private MeetingExtractedChangeRepository changeRepository;

    @MockitoBean
    private GeminiClient geminiClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private User pmUser;
    private User devRahul;
    private User stakeholderUser;
    private Project project;
    private Sprint sprint3;
    private Sprint sprint4;
    private Task paymentApiTask;
    private Task billingTask;

    private String pmToken;
    private String devToken;

    @BeforeEach
    void setUp() {
        changeRepository.deleteAll();
        meetingRepository.deleteAll();
        taskRepository.deleteAll();
        sprintRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm-meet@test.com", "hash", "PM Meet", Role.PROJECT_MANAGER));
        devRahul = userRepository.save(new User("rahul@test.com", "hash", "Rahul", Role.DEVELOPER));
        stakeholderUser = userRepository.save(new User("stake-meet@test.com", "hash", "Stake Meet", Role.STAKEHOLDER));

        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());
        devToken = jwtService.generateToken(devRahul.getEmail(), devRahul.getId(), devRahul.getRole());

        project = projectRepository.save(new Project(
                "Payments Core",
                "Meeting analysis workflow test project",
                ProjectStatus.ACTIVE,
                LocalDate.now(),
                LocalDate.now().plusMonths(2),
                pmUser
        ));
        projectMemberRepository.save(new ProjectMember(project, pmUser, "PROJECT_MANAGER"));
        projectMemberRepository.save(new ProjectMember(project, devRahul, "DEVELOPER"));
        projectMemberRepository.save(new ProjectMember(project, stakeholderUser, "STAKEHOLDER"));

        sprint3 = sprintRepository.save(new Sprint(project, "Sprint 3", LocalDate.now(), LocalDate.now().plusDays(14), SprintStatus.ACTIVE));
        sprint4 = sprintRepository.save(new Sprint(project, "Sprint 4", LocalDate.now().plusDays(15), LocalDate.now().plusDays(28), SprintStatus.PLANNED));

        paymentApiTask = taskRepository.save(new Task(
                project, null, sprint3, null, pmUser,
                "Payment API", "Stripe webhook handler",
                TaskStatus.TODO, TaskPriority.MEDIUM, 8.0, LocalDate.now().plusDays(7)
        ));
        billingTask = taskRepository.save(new Task(
                project, null, sprint3, null, pmUser,
                "Billing UI", "Invoice viewer",
                TaskStatus.TODO, TaskPriority.LOW, 5.0, LocalDate.now().plusDays(9)
        ));
    }

    @AfterEach
    void tearDown() {
        changeRepository.deleteAll();
        meetingRepository.deleteAll();
        taskRepository.deleteAll();
        sprintRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Transcript extraction stages PENDING changes without mutating tasks, then PM applies batch resiliently")
    void extractStageAndPerChangeApplyWorkflow() throws Exception {
        UUID deletedTaskId = UUID.randomUUID();
        String mockExtractionJson = """
                {
                  "summary": "Moved Payment API to Sprint 4, assigned to Rahul, raised priority to CRITICAL.",
                  "changes": [
                    {
                      "changeType": "MOVE_SPRINT",
                      "humanSummary": "Move Payment API to Sprint 4",
                      "payload": { "taskId": "%s", "taskTitle": "Payment API", "sprintId": "%s", "sprintName": "Sprint 4" }
                    },
                    {
                      "changeType": "REASSIGN",
                      "humanSummary": "Assign Payment API to Rahul",
                      "payload": { "taskId": "%s", "taskTitle": "Payment API", "newAssigneeId": "%s", "newAssigneeName": "Rahul" }
                    },
                    {
                      "changeType": "UPDATE_PRIORITY",
                      "humanSummary": "Update Payment API priority to CRITICAL",
                      "payload": { "taskId": "%s", "taskTitle": "Payment API", "newPriority": "CRITICAL" }
                    },
                    {
                      "changeType": "REASSIGN",
                      "humanSummary": "Reassign deleted task",
                      "payload": { "taskId": "%s", "newAssigneeId": "%s" }
                    },
                    {
                      "changeType": "ARCHIVE_EPIC",
                      "humanSummary": "Archive old epic",
                      "payload": { "epicName": "Legacy" }
                    }
                  ]
                }
                """.formatted(
                paymentApiTask.getId(), sprint4.getId(),
                paymentApiTask.getId(), devRahul.getId(),
                paymentApiTask.getId(),
                deletedTaskId, devRahul.getId()
        );

        when(geminiClient.generateJson(anyString(), anyString())).thenReturn(mockExtractionJson);

        MeetingAnalysisRequest req = new MeetingAnalysisRequest(
                "Sprint 4 Planning",
                "PM: Let's move Payment API to Sprint 4, assign Payment API to Rahul, and raise its priority to CRITICAL."
        );

        MvcResult extractRes = mockMvc.perform(post("/api/v1/projects/{id}/meetings", project.getId())
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.changes", hasSize(5)))
                .andExpect(jsonPath("$.changes[0].status", is("PENDING")))
                .andExpect(jsonPath("$.changes[4].status", is("UNSUPPORTED")))
                .andReturn();

        JsonNode root = objectMapper.readTree(extractRes.getResponse().getContentAsString());
        String meetingId = root.get("id").asText();

        // Real task MUST remain untouched until explicit approval
        Task beforeApply = taskRepository.findById(paymentApiTask.getId()).orElseThrow();
        assertEquals(sprint3.getId(), beforeApply.getSprint().getId());
        assertEquals(pmUser.getId(), beforeApply.getAssignee().getId());
        assertEquals(TaskPriority.MEDIUM, beforeApply.getPriority());

        // Developer CANNOT apply changes -> 403 Forbidden
        mockMvc.perform(post("/api/v1/meetings/{id}/apply-changes", meetingId)
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        // PM applies all pending changes: valid ones apply, deleted-task one fails cleanly without blocking batch
        mockMvc.perform(post("/api/v1/meetings/{id}/apply-changes", meetingId)
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changes[0].status", is("APPLIED")))
                .andExpect(jsonPath("$.changes[1].status", is("APPLIED")))
                .andExpect(jsonPath("$.changes[2].status", is("APPLIED")))
                .andExpect(jsonPath("$.changes[3].status", is("FAILED")))
                .andExpect(jsonPath("$.changes[4].status", is("UNSUPPORTED")));

        Task afterApply = taskRepository.findById(paymentApiTask.getId()).orElseThrow();
        assertEquals(sprint4.getId(), afterApply.getSprint().getId());
        assertEquals(devRahul.getId(), afterApply.getAssignee().getId());
        assertEquals(TaskPriority.CRITICAL, afterApply.getPriority());
    }

    @Test
    @DisplayName("Discard workflow marks pending changes DISCARDED and leaves real tasks untouched")
    void discardLeavesNoTraceOnTasks() throws Exception {
        String mockJson = """
                {
                  "summary": "Proposed priority change for Billing UI",
                  "changes": [
                    {
                      "changeType": "UPDATE_PRIORITY",
                      "humanSummary": "Raise Billing UI priority to HIGH",
                      "payload": { "taskId": "%s", "newPriority": "HIGH" }
                    }
                  ]
                }
                """.formatted(billingTask.getId());

        when(geminiClient.generateJson(anyString(), anyString())).thenReturn(mockJson);

        MvcResult res = mockMvc.perform(post("/api/v1/projects/{id}/meetings", project.getId())
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MeetingAnalysisRequest("Triage", "Raise Billing UI to HIGH."))))
                .andExpect(status().isCreated())
                .andReturn();

        String meetingId = objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(post("/api/v1/meetings/{id}/discard", meetingId)
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MeetingChangesActionRequest(null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changes[0].status", is("DISCARDED")));

        Task unchanged = taskRepository.findById(billingTask.getId()).orElseThrow();
        assertEquals(TaskPriority.LOW, unchanged.getPriority());
    }
}
