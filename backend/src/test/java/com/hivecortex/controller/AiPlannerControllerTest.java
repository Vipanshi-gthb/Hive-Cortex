package com.hivecortex.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.config.JwtService;
import com.hivecortex.dto.PlanGenerationRequest;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class AiPlannerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private EpicRepository epicRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private AiGenerationDraftRepository draftRepository;

    private User pmUser;
    private User devUser;
    private String pmToken;
    private String devToken;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        draftRepository.deleteAll();
        taskRepository.deleteAll();
        epicRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();

        pmUser = userRepository.save(new User("pm-ai@test.com", "hash", "PM AI", Role.PROJECT_MANAGER));
        devUser = userRepository.save(new User("dev-ai@test.com", "hash", "Dev AI", Role.DEVELOPER));

        pmToken = jwtService.generateToken(pmUser.getEmail(), pmUser.getId(), pmUser.getRole());
        devToken = jwtService.generateToken(devUser.getEmail(), devUser.getId(), devUser.getRole());
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        draftRepository.deleteAll();
        taskRepository.deleteAll();
        epicRepository.deleteAll();
        projectRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Scenario 1: Well-specified idea produces staged draft without mutating live tables")
    void wellSpecifiedIdeaProducesStagedDraft() throws Exception {
        PlanGenerationRequest request = new PlanGenerationRequest(
                "Build a high-performance inventory tracking microservice with barcode scanner and Postgres"
        );

        long projectCountBefore = projectRepository.count();
        long epicCountBefore = epicRepository.count();
        long taskCountBefore = taskRepository.count();

        mockMvc.perform(post("/api/v1/ai/plan")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.draftId").isNotEmpty())
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.plan.projectName").isNotEmpty())
                .andExpect(jsonPath("$.plan.extractedRequirements", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.plan.epics", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.plan.milestones", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.plan.dependencies", hasSize(greaterThan(0))));

        // Confirm live domain tables were NOT modified (staged only)
        assertThat(projectRepository.count()).isEqualTo(projectCountBefore);
        assertThat(epicRepository.count()).isEqualTo(epicCountBefore);
        assertThat(taskRepository.count()).isEqualTo(taskCountBefore);

        // Confirm saved into ai_generation_drafts
        assertThat(draftRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Scenario 2: Vague idea still gracefully produces a structured plan")
    void vagueIdeaGracefullyProducesDraft() throws Exception {
        PlanGenerationRequest request = new PlanGenerationRequest("need an app");

        mockMvc.perform(post("/api/v1/ai/plan")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.plan.epics", hasSize(greaterThan(0))));
    }

    @Test
    @DisplayName("Scenario 3: Contradictory idea produces structured draft with detected gaps/risks")
    void contradictoryIdeaProducesDraftWithGaps() throws Exception {
        PlanGenerationRequest request = new PlanGenerationRequest(
                "We need a 100% serverless static website that also runs continuous background Java workers and raw UDP listeners"
        );

        mockMvc.perform(post("/api/v1/ai/plan")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PENDING")))
                .andExpect(jsonPath("$.plan.detectedGaps", hasSize(greaterThan(0))));
    }

    @Test
    @DisplayName("Developer role is forbidden from generating AI plans (PROJECT_MANAGER only)")
    void developerForbiddenFromGeneratingPlans() throws Exception {
        PlanGenerationRequest request = new PlanGenerationRequest("Some product idea");

        mockMvc.perform(post("/api/v1/ai/plan")
                        .header("Authorization", "Bearer " + devToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
