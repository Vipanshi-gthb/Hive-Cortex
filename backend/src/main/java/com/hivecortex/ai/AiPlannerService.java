package com.hivecortex.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.ai.exception.AiResponseException;
import com.hivecortex.dto.*;
import com.hivecortex.entity.*;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.AiGenerationDraftRepository;
import com.hivecortex.repository.ProjectRepository;
import com.hivecortex.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AiPlannerService {

    private static final Logger log = LoggerFactory.getLogger(AiPlannerService.class);

    private final StructuredOutputService structuredOutputService;
    private final GeminiClient geminiClient;
    private final AiGenerationDraftRepository draftRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public AiPlannerService(
            StructuredOutputService structuredOutputService,
            GeminiClient geminiClient,
            AiGenerationDraftRepository draftRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository
    ) {
        this.structuredOutputService = structuredOutputService;
        this.geminiClient = geminiClient;
        this.draftRepository = draftRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.objectMapper = new ObjectMapper();
    }

    @Transactional
    public PlanDraftResponse generatePlan(PlanGenerationRequest request, String userEmail) {
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        // Authorization: only users who can create projects (PROJECT_MANAGER) can generate plans
        if (currentUser.getRole() != Role.PROJECT_MANAGER) {
            throw new AccessDeniedException("Only Project Managers can generate project plans.");
        }

        Project project = null;
        if (request.getProjectId() != null) {
            project = projectRepository.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + request.getProjectId()));
        }

        GeneratedPlanStructure plan;

        if (geminiClient.isConfigured()) {
            plan = callGeminiForPlan(request.getIdeaText());
        } else {
            log.info("Gemini API key is not configured. Using deterministic best-effort fallback generator.");
            plan = generateDeterministicFallbackPlan(request.getIdeaText());
        }

        // Stage in ai_generation_drafts (DO NOT touch live projects/epics/tasks/sprints/milestones tables)
        String payloadJson;
        try {
            payloadJson = objectMapper.writeValueAsString(plan);
        } catch (JsonProcessingException e) {
            throw new AiResponseException("DRAFT_SERIALIZATION_FAILED", "Failed to serialize generated plan draft", e);
        }

        AiGenerationDraft draft = new AiGenerationDraft(
                project,
                request.getIdeaText(),
                payloadJson,
                currentUser
        );
        AiGenerationDraft savedDraft = draftRepository.save(draft);

        log.info("Successfully generated and staged AI plan draft {} for user {}", savedDraft.getId(), userEmail);

        return new PlanDraftResponse(
                savedDraft.getId(),
                project != null ? project.getId() : null,
                savedDraft.getPromptText(),
                savedDraft.getStatus(),
                plan,
                savedDraft.getCreatedAt()
        );
    }

    private GeneratedPlanStructure callGeminiForPlan(String ideaText) {
        String systemInstruction = """
                You are Hive-Cortex AI Project Builder, an expert Technical Project Manager.
                Analyze the user's project idea, perform requirement extraction, gap detection, feature breakdown,
                and decompose the idea into a structured project plan with Epics, Tasks, suggested Dependencies, and Milestones.
                
                You MUST return ONLY valid JSON matching this schema:
                {
                  "projectName": "Short descriptive name",
                  "projectDescription": "Clear summary of the project scope",
                  "extractedRequirements": ["Req 1", "Req 2"],
                  "detectedGaps": ["Potential gap or risk 1", "Missing requirement 2"],
                  "features": ["Feature A", "Feature B"],
                  "epics": [
                    {
                      "title": "Epic Title",
                      "description": "Epic description",
                      "tasks": [
                        {
                          "tempId": "T1",
                          "title": "Task title",
                          "description": "Task description",
                          "priority": "HIGH", // one of LOW, MEDIUM, HIGH, CRITICAL
                          "estimateHours": 8.0
                        }
                      ]
                    }
                  ],
                  "milestones": [
                    {
                      "title": "Milestone title",
                      "targetDayOffset": 14
                    }
                  ],
                  "dependencies": [
                    {
                      "sourceTempId": "T1",
                      "targetTempId": "T2",
                      "type": "BLOCKS" // BLOCKS or RELATES_TO
                    }
                  ]
                }
                """;

        String userPrompt = "Generate a project plan for the following idea:\n" + ideaText;

        return structuredOutputService.execute(
                systemInstruction,
                userPrompt,
                GeneratedPlanStructure.class,
                plan -> plan.getProjectName() != null && !plan.getProjectName().isBlank() && plan.getEpics() != null
        );
    }

    /**
     * Deterministic best-effort plan generator used when GEMINI_API_KEY is absent
     * or for reliable CI testing of the staging pipeline.
     */
    public GeneratedPlanStructure generateDeterministicFallbackPlan(String ideaText) {
        GeneratedPlanStructure plan = new GeneratedPlanStructure();

        String trimmed = ideaText != null ? ideaText.trim() : "New Project";
        String firstLine = trimmed.split("\n")[0];
        if (firstLine.length() > 50) firstLine = firstLine.substring(0, 50) + "...";

        plan.setProjectName("AI Plan: " + firstLine);
        plan.setProjectDescription("AI-generated project outline based on: " + trimmed);

        plan.setExtractedRequirements(List.of(
                "Core functionality based on prompt input",
                "User management and authentication workflows",
                "Automated integration testing and validation"
        ));

        plan.setDetectedGaps(List.of(
                "Need clarification on external third-party integrations",
                "Performance benchmarks and latency SLA not specified"
        ));

        plan.setFeatures(List.of("Architecture Foundation", "Core Business Flow", "Quality Assurance & Deployment"));

        // Epic 1
        GeneratedPlanStructure.GeneratedEpic epic1 = new GeneratedPlanStructure.GeneratedEpic();
        epic1.setTitle("Phase 1: Architecture & Setup");
        epic1.setDescription("Setup repository, database schema, and initial entities.");

        GeneratedPlanStructure.GeneratedTask t1 = new GeneratedPlanStructure.GeneratedTask();
        t1.setTempId("T1");
        t1.setTitle("Initialize Database Schema");
        t1.setDescription("Create migrations and JPA entities");
        t1.setPriority("HIGH");
        t1.setEstimateHours(6.0);

        GeneratedPlanStructure.GeneratedTask t2 = new GeneratedPlanStructure.GeneratedTask();
        t2.setTempId("T2");
        t2.setTitle("Configure Security & Auth");
        t2.setDescription("Stateless authentication and RBAC filters");
        t2.setPriority("HIGH");
        t2.setEstimateHours(8.0);

        epic1.setTasks(List.of(t1, t2));

        // Epic 2
        GeneratedPlanStructure.GeneratedEpic epic2 = new GeneratedPlanStructure.GeneratedEpic();
        epic2.setTitle("Phase 2: Core Domain Features");
        epic2.setDescription("Implement domain services and business endpoints.");

        GeneratedPlanStructure.GeneratedTask t3 = new GeneratedPlanStructure.GeneratedTask();
        t3.setTempId("T3");
        t3.setTitle("Build CRUD Endpoints");
        t3.setDescription("Implement REST controller and validation");
        t3.setPriority("MEDIUM");
        t3.setEstimateHours(12.0);

        epic2.setTasks(List.of(t3));

        plan.setEpics(List.of(epic1, epic2));

        // Milestones
        GeneratedPlanStructure.GeneratedMilestone m1 = new GeneratedPlanStructure.GeneratedMilestone();
        m1.setTitle("MVP Architecture Signoff");
        m1.setTargetDayOffset(14);

        GeneratedPlanStructure.GeneratedMilestone m2 = new GeneratedPlanStructure.GeneratedMilestone();
        m2.setTitle("Production Deployment Ready");
        m2.setTargetDayOffset(30);

        plan.setMilestones(List.of(m1, m2));

        // Dependencies: T1 blocks T2, T2 blocks T3
        GeneratedPlanStructure.GeneratedDependency d1 = new GeneratedPlanStructure.GeneratedDependency();
        d1.setSourceTempId("T1");
        d1.setTargetTempId("T2");
        d1.setType("BLOCKS");

        GeneratedPlanStructure.GeneratedDependency d2 = new GeneratedPlanStructure.GeneratedDependency();
        d2.setSourceTempId("T2");
        d2.setTargetTempId("T3");
        d2.setType("BLOCKS");

        plan.setDependencies(List.of(d1, d2));

        return plan;
    }
}
