package com.hivecortex.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.config.JwtService;
import com.hivecortex.dto.DependencyRequest;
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
class DependencyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper = new ObjectMapper();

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
    private DependencyRepository dependencyRepository;

    @Autowired
    private CommentRepository commentRepository;

    private User pmUser;
    private User devMemberUser;
    private User devNonMemberUser;

    private Project project;
    private Task taskA;
    private Task taskB;
    private Task taskC;

    private String pmToken;
    private String devMemberToken;
    private String devNonMemberToken;

    @BeforeEach
    void setUp() {
        dependencyRepository.deleteAll();
        commentRepository.deleteAll();
        taskRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm-dep@test.com", "hashed", "PM Dep", Role.PROJECT_MANAGER));
        devMemberUser = userRepository.save(new User("dev-dep@test.com", "hashed", "Dev Dep", Role.DEVELOPER));
        devNonMemberUser = userRepository.save(new User("nonmember-dep@test.com", "hashed", "Non Member", Role.DEVELOPER));

        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());
        devMemberToken = jwtService.generateToken(devMemberUser.getEmail(), devMemberUser.getId(), devMemberUser.getRole());
        devNonMemberToken = jwtService.generateToken(devNonMemberUser.getEmail(), devNonMemberUser.getId(), devNonMemberUser.getRole());

        project = projectRepository.save(new Project(
                "Dependency Test Project",
                "Project for testing dependencies",
                ProjectStatus.ACTIVE,
                LocalDate.now(),
                LocalDate.now().plusMonths(2),
                pmUser
        ));

        projectMemberRepository.save(new ProjectMember(project, pmUser, "Project Manager"));
        projectMemberRepository.save(new ProjectMember(project, devMemberUser, "Developer"));

        taskA = taskRepository.save(new Task(project, null, null, null, devMemberUser, "Task A", "Desc A", TaskStatus.TODO, TaskPriority.HIGH, 4.0, LocalDate.now().plusDays(2)));
        taskB = taskRepository.save(new Task(project, null, null, null, devMemberUser, "Task B", "Desc B", TaskStatus.IN_PROGRESS, TaskPriority.MEDIUM, 6.0, LocalDate.now().plusDays(5)));
        taskC = taskRepository.save(new Task(project, null, null, null, devMemberUser, "Task C", "Desc C", TaskStatus.TODO, TaskPriority.LOW, 2.0, LocalDate.now().plusDays(10)));
    }

    @Test
    @DisplayName("Create valid dependency A -> B succeeds")
    void createDependencySucceeds() throws Exception {
        DependencyRequest request = new DependencyRequest(taskB.getId(), DependencyType.BLOCKS);

        mockMvc.perform(post("/api/v1/tasks/{id}/dependencies", taskA.getId())
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sourceTaskId", is(taskA.getId().toString())))
                .andExpect(jsonPath("$.targetTaskId", is(taskB.getId().toString())))
                .andExpect(jsonPath("$.type", is("BLOCKS")));
    }

    @Test
    @DisplayName("Circular dependency rejection: chain A -> B -> C, then attempt C -> A returns 409")
    void circularDependencyRejectedWithConflict() throws Exception {
        // Step 1: Create A -> B
        DependencyRequest reqAB = new DependencyRequest(taskB.getId(), DependencyType.BLOCKS);

        mockMvc.perform(post("/api/v1/tasks/{id}/dependencies", taskA.getId())
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqAB)))
                .andExpect(status().isCreated());

        // Step 2: Create B -> C
        DependencyRequest reqBC = new DependencyRequest(taskC.getId(), DependencyType.BLOCKS);

        mockMvc.perform(post("/api/v1/tasks/{id}/dependencies", taskB.getId())
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqBC)))
                .andExpect(status().isCreated());

        // Step 3: Attempt C -> A (Creates cycle: A -> B -> C -> A)
        DependencyRequest reqCA = new DependencyRequest(taskA.getId(), DependencyType.BLOCKS);

        mockMvc.perform(post("/api/v1/tasks/{id}/dependencies", taskC.getId())
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqCA)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.message").value(org.hamcrest.Matchers.containsString("Circular dependency detected")));
    }

    @Test
    @DisplayName("Self dependency A -> A is rejected with 409")
    void selfDependencyRejected() throws Exception {
        DependencyRequest request = new DependencyRequest(taskA.getId(), DependencyType.BLOCKS);

        mockMvc.perform(post("/api/v1/tasks/{id}/dependencies", taskA.getId())
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Duplicate dependency edge returns 409 Conflict")
    void duplicateDependencyRejected() throws Exception {
        DependencyRequest request = new DependencyRequest(taskB.getId(), DependencyType.BLOCKS);

        mockMvc.perform(post("/api/v1/tasks/{id}/dependencies", taskA.getId())
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // Attempt exact duplicate
        mockMvc.perform(post("/api/v1/tasks/{id}/dependencies", taskA.getId())
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("List and delete dependency for a task")
    void listAndDeleteDependency() throws Exception {
        Dependency dep = dependencyRepository.save(new Dependency(taskA, taskB, DependencyType.BLOCKS));

        // Member can list
        mockMvc.perform(get("/api/v1/tasks/{id}/dependencies", taskA.getId())
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(dep.getId().toString())));

        // Member can delete
        mockMvc.perform(delete("/api/v1/tasks/{taskId}/dependencies/{dependencyId}", taskA.getId(), dep.getId())
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isNoContent());

        // Confirm deleted
        mockMvc.perform(get("/api/v1/tasks/{id}/dependencies", taskA.getId())
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Non-member access is rejected with 403 Forbidden")
    void nonMemberAccessForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/{id}/dependencies", taskA.getId())
                        .header("Authorization", "Bearer " + devNonMemberToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Dependency graph endpoint returns formatted nodes and edges with critical path")
    void getProjectDependencyGraphReturnsNodesAndEdges() throws Exception {
        dependencyRepository.save(new Dependency(taskA, taskB, DependencyType.BLOCKS));

        mockMvc.perform(get("/api/v1/projects/{id}/dependency-graph", project.getId())
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId", is(project.getId().toString())))
                .andExpect(jsonPath("$.nodes", hasSize(3)))
                .andExpect(jsonPath("$.edges", hasSize(1)))
                .andExpect(jsonPath("$.edges[0].sourceTaskId", is(taskA.getId().toString())))
                .andExpect(jsonPath("$.edges[0].targetTaskId", is(taskB.getId().toString())))
                .andExpect(jsonPath("$.edges[0].type", is("BLOCKS")))
                .andExpect(jsonPath("$.criticalPathTaskIds", hasSize(2)))
                .andExpect(jsonPath("$.criticalPathEdgeIds", hasSize(1)));
    }

    @Test
    @DisplayName("Dedicated critical path endpoint returns task and edge IDs and total duration")
    void getProjectCriticalPathReturnsResult() throws Exception {
        dependencyRepository.save(new Dependency(taskA, taskB, DependencyType.BLOCKS));

        mockMvc.perform(get("/api/v1/projects/{id}/critical-path", project.getId())
                        .header("Authorization", "Bearer " + devMemberToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pathTaskIds", hasSize(2)))
                .andExpect(jsonPath("$.pathEdgeIds", hasSize(1)));
    }
}
