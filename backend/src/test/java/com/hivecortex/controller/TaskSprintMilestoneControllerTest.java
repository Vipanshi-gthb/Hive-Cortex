package com.hivecortex.controller;

import com.hivecortex.config.JwtService;
import com.hivecortex.entity.*;
import com.hivecortex.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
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
class TaskSprintMilestoneControllerTest {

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
    private User devMemberUser;
    private User devNonMemberUser;
    private Project project;

    private String pmToken;
    private String devMemberToken;
    private String devNonMemberToken;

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

        pmUser = userRepository.save(new User(
                "pm@hivecortex.com",
                "hash123",
                "Patricia Manager",
                Role.PROJECT_MANAGER
        ));

        devMemberUser = userRepository.save(new User(
                "dev1@hivecortex.com",
                "hash123",
                "Dave Developer",
                Role.DEVELOPER
        ));

        devNonMemberUser = userRepository.save(new User(
                "dev2@hivecortex.com",
                "hash123",
                "Nina Nonmember",
                Role.DEVELOPER
        ));

        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());
        devMemberToken = jwtService.generateToken(devMemberUser.getEmail(), devMemberUser.getId(), devMemberUser.getRole());
        devNonMemberToken = jwtService.generateToken(devNonMemberUser.getEmail(), devNonMemberUser.getId(), devNonMemberUser.getRole());

        project = projectRepository.save(new Project(
                "Neural Core Engine",
                "AI-driven engine",
                ProjectStatus.ACTIVE,
                LocalDate.now(),
                LocalDate.now().plusMonths(3),
                pmUser
        ));

        projectMemberRepository.save(new ProjectMember(project, pmUser, "Project Manager"));
        projectMemberRepository.save(new ProjectMember(project, devMemberUser, "Backend Developer"));
    }

    @Test
    void sprintCrudWorkflow() throws Exception {
        // 1. PM creates sprint
        String createJson = """
                {
                    "name": "Sprint 1: Genesis",
                    "startDate": "2026-11-01",
                    "endDate": "2026-11-14",
                    "status": "PLANNED"
                }
                """;

        String response = mockMvc.perform(post("/api/v1/projects/" + project.getId() + "/sprints")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Sprint 1: Genesis")))
                .andExpect(jsonPath("$.status", is("PLANNED")))
                .andReturn().getResponse().getContentAsString();

        String sprintId = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        // 2. Member lists sprints
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/sprints")
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Sprint 1: Genesis")));

        // 3. Member gets sprint by ID
        mockMvc.perform(get("/api/v1/sprints/" + sprintId)
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(sprintId)));

        // 4. PM updates sprint
        String updateJson = """
                {
                    "name": "Sprint 1: Genesis (Active)",
                    "startDate": "2026-11-01",
                    "endDate": "2026-11-14",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(put("/api/v1/sprints/" + sprintId)
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.name", is("Sprint 1: Genesis (Active)")));

        // 5. PM deletes sprint
        mockMvc.perform(delete("/api/v1/sprints/" + sprintId)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isNoContent());

        // 6. Sprint should not be found
        mockMvc.perform(get("/api/v1/sprints/" + sprintId)
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void milestoneCrudWorkflow() throws Exception {
        // 1. PM creates milestone
        String createJson = """
                {
                    "title": "MVP Launch",
                    "targetDate": "2026-12-01",
                    "status": "PENDING"
                }
                """;

        String response = mockMvc.perform(post("/api/v1/projects/" + project.getId() + "/milestones")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("MVP Launch")))
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andReturn().getResponse().getContentAsString();

        String milestoneId = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        // 2. Member lists milestones
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/milestones")
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // 3. PM updates milestone
        String updateJson = """
                {
                    "title": "MVP Launch v1",
                    "targetDate": "2026-12-10",
                    "status": "AT_RISK"
                }
                """;

        mockMvc.perform(put("/api/v1/milestones/" + milestoneId)
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("AT_RISK")))
                .andExpect(jsonPath("$.title", is("MVP Launch v1")));

        // 4. PM deletes milestone
        mockMvc.perform(delete("/api/v1/milestones/" + milestoneId)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void taskCrudAndAssignmentWorkflow() throws Exception {
        Epic epic = epicRepository.save(new Epic(project, "Auth Epic", "Auth module", EpicStatus.PLANNING));
        Sprint sprint = sprintRepository.save(new Sprint(project, "Sprint 1", LocalDate.now(), LocalDate.now().plusWeeks(2), SprintStatus.ACTIVE));
        Milestone milestone = milestoneRepository.save(new Milestone(project, "Beta", LocalDate.now().plusMonths(1), MilestoneStatus.PENDING));

        // 1. PM creates task assigned to devMemberUser
        String createJson = String.format("""
                {
                    "title": "Implement JWT Filter",
                    "description": "Intercept requests and parse token",
                    "status": "TODO",
                    "priority": "HIGH",
                    "epicId": "%s",
                    "sprintId": "%s",
                    "milestoneId": "%s",
                    "assigneeId": "%s",
                    "estimateHours": 6.5,
                    "dueDate": "2026-11-10"
                }
                """, epic.getId(), sprint.getId(), milestone.getId(), devMemberUser.getId());

        String response = mockMvc.perform(post("/api/v1/projects/" + project.getId() + "/tasks")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Implement JWT Filter")))
                .andExpect(jsonPath("$.status", is("TODO")))
                .andExpect(jsonPath("$.priority", is("HIGH")))
                .andExpect(jsonPath("$.assigneeEmail", is("dev1@hivecortex.com")))
                .andExpect(jsonPath("$.epicTitle", is("Auth Epic")))
                .andExpect(jsonPath("$.sprintName", is("Sprint 1")))
                .andExpect(jsonPath("$.milestoneTitle", is("Beta")))
                .andReturn().getResponse().getContentAsString();

        String taskId = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        // 2. Member views task by ID
        mockMvc.perform(get("/api/v1/tasks/" + taskId)
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(taskId)))
                .andExpect(jsonPath("$.assigneeName", is("Dave Developer")));

        // 3. Member lists project tasks
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/tasks")
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // 4. Update task status to IN_PROGRESS
        String updateJson = String.format("""
                {
                    "title": "Implement JWT Filter",
                    "description": "Intercept requests and parse token (WIP)",
                    "status": "IN_PROGRESS",
                    "priority": "HIGH",
                    "epicId": "%s",
                    "sprintId": "%s",
                    "milestoneId": "%s",
                    "assigneeId": "%s",
                    "estimateHours": 4.0,
                    "dueDate": "2026-11-10"
                }
                """, epic.getId(), sprint.getId(), milestone.getId(), devMemberUser.getId());

        mockMvc.perform(put("/api/v1/tasks/" + taskId)
                        .header("Authorization", "Bearer " + devMemberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")))
                .andExpect(jsonPath("$.estimateHours", is(4.0)));

        // 5. PM deletes task
        mockMvc.perform(delete("/api/v1/tasks/" + taskId)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isNoContent());

        // 6. Verify task is deleted
        mockMvc.perform(get("/api/v1/tasks/" + taskId)
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void assigningNonMemberIsRejected() throws Exception {
        String createJson = String.format("""
                {
                    "title": "Implement JWT Filter",
                    "description": "Task for non-member",
                    "status": "TODO",
                    "priority": "MEDIUM",
                    "assigneeId": "%s"
                }
                """, devNonMemberUser.getId());

        mockMvc.perform(post("/api/v1/projects/" + project.getId() + "/tasks")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code", is("INVALID_ASSIGNEE")));
    }

    @Test
    void nonMemberAccessIsDenied() throws Exception {
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/tasks")
                        .header("Authorization", "Bearer " + devNonMemberToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/sprints")
                        .header("Authorization", "Bearer " + devNonMemberToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/milestones")
                        .header("Authorization", "Bearer " + devNonMemberToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void developerCannotCreateOrDeleteTaskOrSprint() throws Exception {
        String sprintJson = """
                {
                    "name": "Dev Sprint",
                    "status": "PLANNED"
                }
                """;

        mockMvc.perform(post("/api/v1/projects/" + project.getId() + "/sprints")
                        .header("Authorization", "Bearer " + devMemberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sprintJson))
                .andExpect(status().isForbidden());

        String taskJson = """
                {
                    "title": "Dev Created Task",
                    "status": "TODO",
                    "priority": "LOW"
                }
                """;

        mockMvc.perform(post("/api/v1/projects/" + project.getId() + "/tasks")
                        .header("Authorization", "Bearer " + devMemberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson))
                .andExpect(status().isForbidden());
    }
}
