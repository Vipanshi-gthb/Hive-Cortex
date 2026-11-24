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
class CommentControllerTest {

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
    private CommentRepository commentRepository;

    private User pmUser;
    private User devMemberUser1;
    private User devMemberUser2;
    private User devNonMemberUser;
    private Project project;
    private Task task;

    private String pmToken;
    private String dev1Token;
    private String dev2Token;
    private String nonMemberToken;

    @BeforeEach
    void setUp() {
        commentRepository.deleteAll();
        taskRepository.deleteAll();
        projectMemberRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm@hivecortex.com", "hash", "Patricia PM", Role.PROJECT_MANAGER));
        devMemberUser1 = userRepository.save(new User("dev1@hivecortex.com", "hash", "Dave Dev1", Role.DEVELOPER));
        devMemberUser2 = userRepository.save(new User("dev2@hivecortex.com", "hash", "Dana Dev2", Role.DEVELOPER));
        devNonMemberUser = userRepository.save(new User("nonmember@hivecortex.com", "hash", "Ned NonMember", Role.DEVELOPER));

        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());
        dev1Token = jwtService.generateToken(devMemberUser1.getEmail(), devMemberUser1.getId(), devMemberUser1.getRole());
        dev2Token = jwtService.generateToken(devMemberUser2.getEmail(), devMemberUser2.getId(), devMemberUser2.getRole());
        nonMemberToken = jwtService.generateToken(devNonMemberUser.getEmail(), devNonMemberUser.getId(), devNonMemberUser.getRole());

        project = projectRepository.save(new Project("Project Alpha", "Description", ProjectStatus.ACTIVE, LocalDate.now(), LocalDate.now().plusMonths(2), pmUser));

        projectMemberRepository.save(new ProjectMember(project, pmUser, "Project Manager"));
        projectMemberRepository.save(new ProjectMember(project, devMemberUser1, "Developer"));
        projectMemberRepository.save(new ProjectMember(project, devMemberUser2, "Developer"));

        task = taskRepository.save(new Task(project, null, null, null, devMemberUser1, "Task 1", "Desc", TaskStatus.TODO, TaskPriority.HIGH, 4.0, LocalDate.now().plusDays(5)));
    }

    @Test
    void addAndListCommentsWorkflow() throws Exception {
        String comment1Json = """
                {
                    "content": "Looking into this task now."
                }
                """;

        mockMvc.perform(post("/api/v1/tasks/" + task.getId() + "/comments")
                        .header("Authorization", "Bearer " + dev1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comment1Json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.content", is("Looking into this task now.")))
                .andExpect(jsonPath("$.authorEmail", is("dev1@hivecortex.com")));

        String comment2Json = """
                {
                    "content": "Please prioritize this before Friday."
                }
                """;

        mockMvc.perform(post("/api/v1/tasks/" + task.getId() + "/comments")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comment2Json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.authorEmail", is("pm@hivecortex.com")));

        mockMvc.perform(get("/api/v1/tasks/" + task.getId() + "/comments")
                        .header("Authorization", "Bearer " + dev2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].content", is("Looking into this task now.")))
                .andExpect(jsonPath("$[1].content", is("Please prioritize this before Friday.")));
    }

    @Test
    void developerCannotDeleteAnotherUsersComment() throws Exception {
        Comment comment = commentRepository.save(new Comment(task, devMemberUser1, "Dave's note"));

        mockMvc.perform(delete("/api/v1/comments/" + comment.getId())
                        .header("Authorization", "Bearer " + dev2Token))
                .andExpect(status().isForbidden());
    }

    @Test
    void developerCanDeleteOwnComment() throws Exception {
        Comment comment = commentRepository.save(new Comment(task, devMemberUser1, "Dave's note to delete"));

        mockMvc.perform(delete("/api/v1/comments/" + comment.getId())
                        .header("Authorization", "Bearer " + dev1Token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/tasks/" + task.getId() + "/comments")
                        .header("Authorization", "Bearer " + dev1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void projectManagerCanDeleteAnyComment() throws Exception {
        Comment comment = commentRepository.save(new Comment(task, devMemberUser1, "Dave's note"));

        mockMvc.perform(delete("/api/v1/comments/" + comment.getId())
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void emptyCommentIsRejected() throws Exception {
        String invalidJson = """
                {
                    "content": "   "
                }
                """;

        mockMvc.perform(post("/api/v1/tasks/" + task.getId() + "/comments")
                        .header("Authorization", "Bearer " + dev1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code", is("VALIDATION_FAILED")));
    }

    @Test
    void nonMemberCannotAccessComments() throws Exception {
        mockMvc.perform(get("/api/v1/tasks/" + task.getId() + "/comments")
                        .header("Authorization", "Bearer " + nonMemberToken))
                .andExpect(status().isForbidden());

        String json = """
                {
                    "content": "Intruder comment"
                }
                """;

        mockMvc.perform(post("/api/v1/tasks/" + task.getId() + "/comments")
                        .header("Authorization", "Bearer " + nonMemberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden());
    }
}
