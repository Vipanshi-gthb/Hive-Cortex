package com.hivecortex.ai;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.ai.exception.AiResponseException;
import com.hivecortex.dto.*;
import com.hivecortex.entity.*;
import com.hivecortex.exception.BusinessRuleViolationException;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class AiPlannerService {

    private static final Logger log = LoggerFactory.getLogger(AiPlannerService.class);

    private final StructuredOutputService structuredOutputService;
    private final GeminiClient geminiClient;
    private final AiGenerationDraftRepository draftRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final EpicRepository epicRepository;
    private final TaskRepository taskRepository;
    private final MilestoneRepository milestoneRepository;
    private final DependencyRepository dependencyRepository;
    private final ProjectBaselineRepository projectBaselineRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public AiPlannerService(
            StructuredOutputService structuredOutputService,
            GeminiClient geminiClient,
            AiGenerationDraftRepository draftRepository,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            EpicRepository epicRepository,
            TaskRepository taskRepository,
            MilestoneRepository milestoneRepository,
            DependencyRepository dependencyRepository,
            ProjectBaselineRepository projectBaselineRepository,
            UserRepository userRepository
    ) {
        this.structuredOutputService = structuredOutputService;
        this.geminiClient = geminiClient;
        this.draftRepository = draftRepository;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.epicRepository = epicRepository;
        this.taskRepository = taskRepository;
        this.milestoneRepository = milestoneRepository;
        this.dependencyRepository = dependencyRepository;
        this.projectBaselineRepository = projectBaselineRepository;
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

    public PlanDraftResponse getDraft(UUID draftId, String userEmail) {
        AiGenerationDraft draft = draftRepository.findById(draftId)
                .orElseThrow(() -> new ResourceNotFoundException("Draft not found with id: " + draftId));

        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        verifyDraftAccess(draft, currentUser);

        GeneratedPlanStructure plan;
        try {
            plan = objectMapper.readValue(draft.getGeneratedPayload(), GeneratedPlanStructure.class);
        } catch (JsonProcessingException e) {
            throw new AiResponseException("DRAFT_DESERIALIZATION_FAILED", "Failed to deserialize draft payload", e);
        }

        return new PlanDraftResponse(
                draft.getId(),
                draft.getProject() != null ? draft.getProject().getId() : null,
                draft.getPromptText(),
                draft.getStatus(),
                plan,
                draft.getCreatedAt()
        );
    }

    @Transactional
    public PlanApprovalResponse approveDraft(UUID draftId, PlanApprovalRequest approvalRequest, String userEmail) {
        AiGenerationDraft draft = draftRepository.findById(draftId)
                .orElseThrow(() -> new ResourceNotFoundException("Draft not found with id: " + draftId));

        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        verifyDraftAccess(draft, currentUser);

        if (draft.getStatus() != DraftStatus.PENDING) {
            throw new BusinessRuleViolationException(
                    "DRAFT_ALREADY_PROCESSED",
                    "Draft has already been " + draft.getStatus() + " and cannot be approved."
            );
        }

        // Determine the plan structure to persist (edited or original staged payload)
        GeneratedPlanStructure planToPersist;
        if (approvalRequest != null && approvalRequest.getEditedPlan() != null) {
            planToPersist = approvalRequest.getEditedPlan();
        } else {
            try {
                planToPersist = objectMapper.readValue(draft.getGeneratedPayload(), GeneratedPlanStructure.class);
            } catch (JsonProcessingException e) {
                throw new AiResponseException("DRAFT_DESERIALIZATION_FAILED", "Failed to parse staged draft payload", e);
            }
        }

        // 1. Resolve or create Project
        Project project = draft.getProject();
        if (project == null) {
            String projectName = planToPersist.getProjectName();
            if (projectName == null || projectName.isBlank()) {
                projectName = "AI Project " + LocalDate.now();
            }
            String projectDesc = planToPersist.getProjectDescription();
            project = new Project(
                    projectName,
                    projectDesc,
                    ProjectStatus.PLANNING,
                    LocalDate.now(),
                    LocalDate.now().plusMonths(3),
                    currentUser
            );
            project = projectRepository.save(project);

            // Add creator as ProjectMember
            ProjectMember member = new ProjectMember(project, currentUser, "PROJECT_MANAGER");
            projectMemberRepository.save(member);
        }

        int epicsCreated = 0;
        int tasksCreated = 0;
        int milestonesCreated = 0;
        int dependenciesCreated = 0;

        // Map temporary IDs (e.g., "T1") to persisted Task entities
        Map<String, Task> tempIdToTaskMap = new HashMap<>();

        // 2. Persist Epics and their nested Tasks
        if (planToPersist.getEpics() != null) {
            for (GeneratedPlanStructure.GeneratedEpic epicDto : planToPersist.getEpics()) {
                if (epicDto.getTitle() == null || epicDto.getTitle().isBlank()) continue;

                Epic epic = new Epic(project, epicDto.getTitle(), epicDto.getDescription(), EpicStatus.PLANNING);
                Epic savedEpic = epicRepository.save(epic);
                epicsCreated++;

                if (epicDto.getTasks() != null) {
                    for (GeneratedPlanStructure.GeneratedTask taskDto : epicDto.getTasks()) {
                        if (taskDto.getTitle() == null || taskDto.getTitle().isBlank()) continue;

                        TaskPriority priority = TaskPriority.MEDIUM;
                        if (taskDto.getPriority() != null) {
                            try {
                                priority = TaskPriority.valueOf(taskDto.getPriority().toUpperCase());
                            } catch (IllegalArgumentException ignored) {}
                        }

                        Task task = new Task(
                                project,
                                savedEpic,
                                null, // sprint
                                null, // milestone (linked later if applicable)
                                null, // assignee
                                taskDto.getTitle(),
                                taskDto.getDescription(),
                                TaskStatus.TODO,
                                priority,
                                taskDto.getEstimateHours(),
                                LocalDate.now().plusDays(14)
                        );
                        Task savedTask = taskRepository.save(task);
                        tasksCreated++;

                        if (taskDto.getTempId() != null && !taskDto.getTempId().isBlank()) {
                            tempIdToTaskMap.put(taskDto.getTempId().trim(), savedTask);
                        }
                    }
                }
            }
        }

        // 3. Persist Milestones
        if (planToPersist.getMilestones() != null) {
            for (GeneratedPlanStructure.GeneratedMilestone mDto : planToPersist.getMilestones()) {
                if (mDto.getTitle() == null || mDto.getTitle().isBlank()) continue;

                int offsetDays = (mDto.getTargetDayOffset() != null && mDto.getTargetDayOffset() > 0)
                        ? mDto.getTargetDayOffset()
                        : 30;
                LocalDate targetDate = LocalDate.now().plusDays(offsetDays);

                Milestone milestone = new Milestone(project, mDto.getTitle(), targetDate, MilestoneStatus.PENDING);
                milestoneRepository.save(milestone);
                milestonesCreated++;
            }
        }

        // 4. Persist Dependencies
        if (planToPersist.getDependencies() != null) {
            for (GeneratedPlanStructure.GeneratedDependency depDto : planToPersist.getDependencies()) {
                if (depDto.getSourceTempId() == null || depDto.getTargetTempId() == null) continue;

                Task source = tempIdToTaskMap.get(depDto.getSourceTempId().trim());
                Task target = tempIdToTaskMap.get(depDto.getTargetTempId().trim());

                if (source != null && target != null && !source.getId().equals(target.getId())) {
                    DependencyType depType = DependencyType.BLOCKS;
                    if (depDto.getType() != null) {
                        try {
                            depType = DependencyType.valueOf(depDto.getType().toUpperCase());
                        } catch (IllegalArgumentException ignored) {}
                    }

                    if (!dependencyRepository.existsBySourceTaskIdAndTargetTaskId(source.getId(), target.getId())) {
                        Dependency dependency = new Dependency(source, target, depType);
                        dependencyRepository.save(dependency);
                        dependenciesCreated++;
                    }
                }
            }
        }

        // 5. Update Draft status and payload to reflect final persisted plan
        draft.setStatus(DraftStatus.APPROVED);
        draft.setProject(project);
        try {
            draft.setGeneratedPayload(objectMapper.writeValueAsString(planToPersist));
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize updated plan into draft payload", e);
        }
        draftRepository.save(draft);

        // 6. Capture initial Project Baseline Snapshot from approved plan (Phase 14 Scope Creep baseline)
        double totalEstimateHours = 0.0;
        if (planToPersist.getEpics() != null) {
            for (GeneratedPlanStructure.GeneratedEpic e : planToPersist.getEpics()) {
                if (e.getTasks() != null) {
                    for (GeneratedPlanStructure.GeneratedTask t : e.getTasks()) {
                        if (t.getEstimateHours() != null && t.getEstimateHours() > 0) {
                            totalEstimateHours += t.getEstimateHours();
                        }
                    }
                }
            }
        }
        ProjectBaseline baseline = new ProjectBaseline(
                project,
                "Initial Approved Plan Baseline",
                tasksCreated,
                totalEstimateHours,
                currentUser
        );
        projectBaselineRepository.save(baseline);

        log.info("Draft {} approved and committed into project {}. Entities created: epics={}, tasks={}, milestones={}, dependencies={}",
                draft.getId(), project.getId(), epicsCreated, tasksCreated, milestonesCreated, dependenciesCreated);

        return new PlanApprovalResponse(
                draft.getId(),
                project.getId(),
                draft.getStatus().name(),
                epicsCreated,
                tasksCreated,
                milestonesCreated,
                dependenciesCreated
        );
    }

    @Transactional
    public PlanDraftResponse discardDraft(UUID draftId, String userEmail) {
        AiGenerationDraft draft = draftRepository.findById(draftId)
                .orElseThrow(() -> new ResourceNotFoundException("Draft not found with id: " + draftId));

        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        verifyDraftAccess(draft, currentUser);

        if (draft.getStatus() != DraftStatus.PENDING) {
            throw new BusinessRuleViolationException(
                    "DRAFT_ALREADY_PROCESSED",
                    "Draft has already been " + draft.getStatus() + " and cannot be discarded."
            );
        }

        draft.setStatus(DraftStatus.DISCARDED);
        AiGenerationDraft saved = draftRepository.save(draft);

        GeneratedPlanStructure plan;
        try {
            plan = objectMapper.readValue(saved.getGeneratedPayload(), GeneratedPlanStructure.class);
        } catch (JsonProcessingException e) {
            throw new AiResponseException("DRAFT_DESERIALIZATION_FAILED", "Failed to deserialize draft payload", e);
        }

        log.info("Draft {} successfully marked as DISCARDED by user {}", draftId, userEmail);

        return new PlanDraftResponse(
                saved.getId(),
                saved.getProject() != null ? saved.getProject().getId() : null,
                saved.getPromptText(),
                saved.getStatus(),
                plan,
                saved.getCreatedAt()
        );
    }

    private void verifyDraftAccess(AiGenerationDraft draft, User currentUser) {
        // Restricted to the draft's creator or a PROJECT_MANAGER on the eventual project (or global PROJECT_MANAGER)
        boolean isCreator = draft.getCreatedBy() != null && draft.getCreatedBy().getId().equals(currentUser.getId());
        boolean isProjectManager = currentUser.getRole() == Role.PROJECT_MANAGER;

        if (!isCreator && !isProjectManager) {
            throw new AccessDeniedException("You do not have permission to view or modify this draft.");
        }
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
