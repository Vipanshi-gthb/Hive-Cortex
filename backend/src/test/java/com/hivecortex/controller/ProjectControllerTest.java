package com.hivecortex.controller;

import com.hivecortex.config.JwtService;
import com.hivecortex.entity.Epic;
import com.hivecortex.entity.EpicStatus;
import com.hivecortex.entity.Project;
import com.hivecortex.entity.ProjectStatus;
import com.hivecortex.entity.Role;
import com.hivecortex.entity.User;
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
class ProjectControllerTest {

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
    }

    @Test
    void projectManagerCanCreateProject() throws Exception {
        String requestJson = """
                {
                    "name": "Neural Core Engine",
                    "description": "Next-gen intelligence engine",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Neural Core Engine")))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.createdBy.email", is("pm@hivecortex.com")));
    }

    @Test
    void developerCannotCreateProject() throws Exception {
        String requestJson = """
                {
                    "name": "Unauthorized Project",
                    "description": "Should fail",
                    "status": "PLANNING"
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + devMemberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isForbidden());
    }

    @Test
    void membershipAccessControlWorkflow() throws Exception {
        // 1. PM creates a project
        Project project = projectRepository.save(new Project(
                "Alpha Platform",
                "Enterprise Core",
                ProjectStatus.ACTIVE,
                LocalDate.now(),
                LocalDate.now().plusMonths(6),
                pmUser
        ));

        // 2. Non-member Developer attempts to view project -> 403 Forbidden
        mockMvc.perform(get("/api/v1/projects/" + project.getId())
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isForbidden());

        // 3. PM adds Developer as a member
        String memberJson = String.format("""
                {
                    "userId": "%s",
                    "projectRole": "Lead Backend Engineer"
                }
                """, devMemberUser.getId());

        mockMvc.perform(post("/api/v1/projects/" + project.getId() + "/members")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(memberJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId", is(devMemberUser.getId().toString())))
                .andExpect(jsonPath("$.projectRole", is("Lead Backend Engineer")));

        // 4. Now member Developer CAN view the project -> 200 OK
        mockMvc.perform(get("/api/v1/projects/" + project.getId())
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Alpha Platform")));

        // 5. Still non-member Developer CANNOT view the project -> 403 Forbidden
        mockMvc.perform(get("/api/v1/projects/" + project.getId())
                        .header("Authorization", "Bearer " + devNonMemberToken))
                .andExpect(status().isForbidden());

        // 6. Member Developer attempts to delete project -> 403 Forbidden
        mockMvc.perform(delete("/api/v1/projects/" + project.getId())
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isForbidden());

        // 7. Member Developer attempts to update project -> 403 Forbidden
        String updateJson = """
                {
                    "name": "Tampered",
                    "description": "Desc",
                    "status": "COMPLETED"
                }
                """;
        mockMvc.perform(put("/api/v1/projects/" + project.getId())
                        .header("Authorization", "Bearer " + devMemberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isForbidden());
    }

    @Test
    void epicCrudAndAccessControlWorkflow() throws Exception {
        // PM creates a project
        Project project = projectRepository.save(new Project(
                "Beta Pipeline",
                "Data ingestion",
                ProjectStatus.ACTIVE,
                LocalDate.now(),
                LocalDate.now().plusMonths(4),
                pmUser
        ));

        // PM creates an Epic
        String epicJson = """
                {
                    "title": "Authentication & SSO",
                    "description": "Implement OAuth2",
                    "status": "PLANNING"
                }
                """;
        mockMvc.perform(post("/api/v1/projects/" + project.getId() + "/epics")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(epicJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Authentication & SSO")));

        Epic createdEpic = epicRepository.findByProjectIdOrderByCreatedAtAsc(project.getId()).get(0);
        UUID epicId = createdEpic.getId();

        // Non-member Developer attempts to list epics -> 403 Forbidden
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/epics")
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isForbidden());

        // PM adds Developer to project
        String addMemberJson = String.format("""
                {
                    "userId": "%s",
                    "projectRole": "Dev"
                }
                """, devMemberUser.getId());
        mockMvc.perform(post("/api/v1/projects/" + project.getId() + "/members")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addMemberJson))
                .andExpect(status().isCreated());

        // Now member Developer CAN view epics -> 200 OK
        mockMvc.perform(get("/api/v1/projects/" + project.getId() + "/epics")
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Authentication & SSO")));

        // Member Developer cannot update epic -> 403 Forbidden
        String hackJson = """
                {
                    "title": "Hacked",
                    "description": "Desc",
                    "status": "COMPLETED"
                }
                """;
        mockMvc.perform(put("/api/v1/epics/" + epicId)
                        .header("Authorization", "Bearer " + devMemberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(hackJson))
                .andExpect(status().isForbidden());

        // PM can update epic -> 200 OK
        String updateEpicJson = """
                {
                    "title": "Updated SSO",
                    "description": "Updated Desc",
                    "status": "IN_PROGRESS"
                }
                """;
        mockMvc.perform(put("/api/v1/epics/" + epicId)
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateEpicJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Updated SSO")))
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")));

        // PM deletes epic -> 204 No Content
        mockMvc.perform(delete("/api/v1/epics/" + epicId)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isNoContent());

        // PM deletes project -> 204 No Content
        mockMvc.perform(delete("/api/v1/projects/" + project.getId())
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isNoContent());
    }
}
