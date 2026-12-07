package com.hivecortex.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hivecortex.dto.MeetingAnalysisRequest;
import com.hivecortex.dto.MeetingExtractedChangeDto;
import com.hivecortex.dto.MeetingResponse;
import com.hivecortex.entity.*;
import com.hivecortex.exception.BusinessRuleViolationException;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import com.hivecortex.service.GraphCycleDetector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Meeting Transcript Extraction & Review/Apply Workflow (Prompts 038 & 039).
 *
 * <p>Transaction Strategy: Uses a per-change independent sub-transaction
 * (PROPAGATION_REQUIRES_NEW via TransactionTemplate) during applyChanges.
 * If applying one change fails (e.g., referencing a deleted task or creating a dependency cycle),
 * only that change rolls back and is marked FAILED with an explanatory note, without blocking
 * valid sibling changes in the same batch.</p>
 *
 * <p>Security Policy: Any PM or Developer member can submit transcripts for staged extraction;
 * applying or discarding changes onto live project entities is restricted strictly to PROJECT_MANAGER.</p>
 */
@Service
public class MeetingAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(MeetingAnalysisService.class);

    private static final Set<String> SUPPORTED_CHANGE_TYPES = Set.of(
            "REASSIGN",
            "MOVE_SPRINT",
            "UPDATE_PRIORITY",
            "UPDATE_STATUS",
            "UPDATE_DUE_DATE",
            "ADD_DEPENDENCY",
            "CREATE_TASK"
    );

    private final MeetingRepository meetingRepository;
    private final MeetingExtractedChangeRepository changeRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskRepository taskRepository;
    private final SprintRepository sprintRepository;
    private final DependencyRepository dependencyRepository;
    private final UserRepository userRepository;
    private final StructuredOutputService structuredOutputService;
    private final PlatformTransactionManager transactionManager;
    private final ObjectMapper objectMapper;

    public static class AiExtractedChangeItem {
        private String changeType;
        private String humanSummary;
        private Map<String, Object> payload;

        public String getChangeType() {
            return changeType;
        }

        public void setChangeType(String changeType) {
            this.changeType = changeType;
        }

        public String getHumanSummary() {
            return humanSummary;
        }

        public void setHumanSummary(String humanSummary) {
            this.humanSummary = humanSummary;
        }

        public Map<String, Object> getPayload() {
            return payload;
        }

        public void setPayload(Map<String, Object> payload) {
            this.payload = payload;
        }
    }

    public static class AiMeetingExtractionResult {
        private String summary;
        private List<AiExtractedChangeItem> changes;

        public String getSummary() {
            return summary;
        }

        public void setSummary(String summary) {
            this.summary = summary;
        }

        public List<AiExtractedChangeItem> getChanges() {
            return changes;
        }

        public void setChanges(List<AiExtractedChangeItem> changes) {
            this.changes = changes;
        }
    }

    public MeetingAnalysisService(
            MeetingRepository meetingRepository,
            MeetingExtractedChangeRepository changeRepository,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            TaskRepository taskRepository,
            SprintRepository sprintRepository,
            DependencyRepository dependencyRepository,
            UserRepository userRepository,
            StructuredOutputService structuredOutputService,
            PlatformTransactionManager transactionManager
    ) {
        this.meetingRepository = meetingRepository;
        this.changeRepository = changeRepository;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.taskRepository = taskRepository;
        this.sprintRepository = sprintRepository;
        this.dependencyRepository = dependencyRepository;
        this.userRepository = userRepository;
        this.structuredOutputService = structuredOutputService;
        this.transactionManager = transactionManager;
        this.objectMapper = new ObjectMapper();
    }

    @Transactional
    public MeetingResponse analyzeTranscript(UUID projectId, MeetingAnalysisRequest request, String userEmail) {
        User currentUser = getUserByEmail(userEmail);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        validateTranscriptSubmitPermission(projectId, currentUser);

        List<Task> tasks = taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
        List<Sprint> sprints = sprintRepository.findByProjectIdOrderByCreatedAtAsc(projectId);
        List<ProjectMember> members = projectMemberRepository.findByProjectId(projectId);

        AiMeetingExtractionResult extraction = callGeminiExtraction(project, request.getRawTranscript(), tasks, sprints, members);

        String meetingTitle = (request.getTitle() != null && !request.getTitle().isBlank())
                ? request.getTitle().trim()
                : "Meeting Analysis " + LocalDate.now();

        Meeting meeting = new Meeting(
                project,
                meetingTitle,
                request.getRawTranscript(),
                extraction.getSummary(),
                currentUser
        );
        meeting = meetingRepository.save(meeting);

        List<MeetingExtractedChange> persistedChanges = new ArrayList<>();
        if (extraction.getChanges() != null) {
            for (AiExtractedChangeItem item : extraction.getChanges()) {
                String type = item.getChangeType() != null ? item.getChangeType().trim().toUpperCase(Locale.ROOT) : "UNKNOWN";
                String summary = item.getHumanSummary() != null && !item.getHumanSummary().isBlank()
                        ? item.getHumanSummary().trim()
                        : type + " proposed change";
                String payloadJson = serializePayload(item.getPayload());

                boolean supported = SUPPORTED_CHANGE_TYPES.contains(type);
                MeetingChangeStatus initialStatus = supported ? MeetingChangeStatus.PENDING : MeetingChangeStatus.UNSUPPORTED;
                String note = supported ? null : "Unsupported changeType '" + type + "' flagged for manual handling.";

                persistedChanges.add(new MeetingExtractedChange(
                        meeting,
                        type,
                        summary,
                        payloadJson,
                        initialStatus,
                        note
                ));
            }
        }
        persistedChanges = changeRepository.saveAll(persistedChanges);
        meeting.setChanges(persistedChanges);

        log.info("Extracted {} staged changes from meeting '{}' ({}) for project {}",
                persistedChanges.size(), meetingTitle, meeting.getId(), projectId);

        return mapToResponse(meeting);
    }

    @Transactional(readOnly = true)
    public List<MeetingResponse> listProjectMeetings(UUID projectId, String userEmail) {
        User currentUser = getUserByEmail(userEmail);
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found with id: " + projectId);
        }
        validateReadPermission(projectId, currentUser);

        return meetingRepository.findByProjectIdOrderByProcessedAtDesc(projectId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MeetingResponse getMeeting(UUID meetingId, String userEmail) {
        User currentUser = getUserByEmail(userEmail);
        Meeting meeting = meetingRepository.findById(meetingId)
                .orElseThrow(() -> new ResourceNotFoundException("Meeting not found with id: " + meetingId));
        validateReadPermission(meeting.getProject().getId(), currentUser);
        return mapToResponse(meeting);
    }

    /**
     * Applies approved extracted changes onto real project entities using independent
     * REQUIRES_NEW sub-transactions per change so a deleted/invalid target only fails
     * that specific change without rolling back valid sibling changes.
     */
    public MeetingResponse applyChanges(UUID meetingId, List<UUID> changeIds, String userEmail) {
        TransactionTemplate readOnlyTx = new TransactionTemplate(transactionManager);
        readOnlyTx.setReadOnly(true);

        UUID projectId = readOnlyTx.execute(status -> {
            User currentUser = getUserByEmail(userEmail);
            if (currentUser.getRole() != Role.PROJECT_MANAGER) {
                throw new AccessDeniedException("Only a Project Manager can apply extracted meeting changes.");
            }
            Meeting meeting = meetingRepository.findById(meetingId)
                    .orElseThrow(() -> new ResourceNotFoundException("Meeting not found with id: " + meetingId));
            return meeting.getProject().getId();
        });

        List<MeetingExtractedChange> candidates = changeRepository.findByMeetingId(meetingId);
        Set<UUID> targetSet = (changeIds != null && !changeIds.isEmpty())
                ? new HashSet<>(changeIds)
                : null;

        TransactionTemplate requiresNewTx = new TransactionTemplate(transactionManager);
        requiresNewTx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        for (MeetingExtractedChange candidate : candidates) {
            if (targetSet != null && !targetSet.contains(candidate.getId())) {
                continue;
            }
            if (candidate.getStatus() != MeetingChangeStatus.PENDING) {
                continue;
            }

            UUID changeId = candidate.getId();
            try {
                requiresNewTx.executeWithoutResult(status ->
                        applySingleChangeInTransaction(changeId, projectId)
                );
            } catch (Exception ex) {
                log.warn("Applying meeting change {} failed cleanly without blocking batch: {}", changeId, ex.getMessage());
                requiresNewTx.executeWithoutResult(status ->
                        markChangeFailed(changeId, ex.getMessage())
                );
            }
        }

        return readOnlyTx.execute(status -> getMeeting(meetingId, userEmail));
    }

    @Transactional
    public MeetingResponse discardChanges(UUID meetingId, List<UUID> changeIds, String userEmail) {
        User currentUser = getUserByEmail(userEmail);
        if (currentUser.getRole() != Role.PROJECT_MANAGER) {
            throw new AccessDeniedException("Only a Project Manager can discard extracted meeting changes.");
        }

        Meeting meeting = meetingRepository.findById(meetingId)
                .orElseThrow(() -> new ResourceNotFoundException("Meeting not found with id: " + meetingId));

        Set<UUID> targetSet = (changeIds != null && !changeIds.isEmpty())
                ? new HashSet<>(changeIds)
                : null;

        for (MeetingExtractedChange change : changeRepository.findByMeetingId(meetingId)) {
            if (targetSet != null && !targetSet.contains(change.getId())) {
                continue;
            }
            if (change.getStatus() == MeetingChangeStatus.PENDING || change.getStatus() == MeetingChangeStatus.UNSUPPORTED) {
                change.setStatus(MeetingChangeStatus.DISCARDED);
                change.setResolutionNote("Discarded by " + currentUser.getFullName());
                changeRepository.save(change);
            }
        }

        return mapToResponse(meetingRepository.findById(meeting.getId()).orElse(meeting));
    }

    private void applySingleChangeInTransaction(UUID changeId, UUID projectId) {
        MeetingExtractedChange change = changeRepository.findById(changeId)
                .orElseThrow(() -> new ResourceNotFoundException("Change not found: " + changeId));

        String type = change.getChangeType() != null ? change.getChangeType().toUpperCase(Locale.ROOT) : "";
        if (!SUPPORTED_CHANGE_TYPES.contains(type)) {
            change.setStatus(MeetingChangeStatus.UNSUPPORTED);
            change.setResolutionNote("Unsupported change type '" + type + "' — requires manual action.");
            changeRepository.save(change);
            return;
        }

        Map<String, Object> payload = parsePayload(change.getPayload());
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

        switch (type) {
            case "REASSIGN" -> applyReassign(projectId, payload);
            case "MOVE_SPRINT" -> applyMoveSprint(projectId, payload);
            case "UPDATE_PRIORITY" -> applyUpdatePriority(projectId, payload);
            case "UPDATE_STATUS" -> applyUpdateStatus(projectId, payload);
            case "UPDATE_DUE_DATE" -> applyUpdateDueDate(projectId, payload);
            case "ADD_DEPENDENCY" -> applyAddDependency(projectId, payload);
            case "CREATE_TASK" -> applyCreateTask(project, payload);
            default -> throw new IllegalArgumentException("Unsupported changeType: " + type);
        }

        change.setStatus(MeetingChangeStatus.APPLIED);
        change.setAppliedAt(LocalDateTime.now());
        change.setResolutionNote("Applied successfully.");
        changeRepository.save(change);
    }

    private void markChangeFailed(UUID changeId, String reason) {
        changeRepository.findById(changeId).ifPresent(c -> {
            if (c.getStatus() == MeetingChangeStatus.PENDING) {
                c.setStatus(MeetingChangeStatus.FAILED);
                c.setResolutionNote("Failed to apply: " + (reason != null ? reason : "Target entity unavailable."));
                changeRepository.save(c);
            }
        });
    }

    private void applyReassign(UUID projectId, Map<String, Object> payload) {
        Task task = resolveTask(projectId, payload, "taskId", "taskTitle");
        User newAssignee = resolveMemberUser(projectId, payload, "newAssigneeId", "newAssigneeName");
        task.setAssignee(newAssignee);
        taskRepository.save(task);
    }

    private void applyMoveSprint(UUID projectId, Map<String, Object> payload) {
        Task task = resolveTask(projectId, payload, "taskId", "taskTitle");
        Sprint sprint = resolveSprint(projectId, payload, "sprintId", "sprintName");
        task.setSprint(sprint);
        taskRepository.save(task);
    }

    private void applyUpdatePriority(UUID projectId, Map<String, Object> payload) {
        Task task = resolveTask(projectId, payload, "taskId", "taskTitle");
        String prioStr = asString(payload.get("newPriority"));
        if (prioStr == null) {
            throw new IllegalArgumentException("Missing newPriority in payload.");
        }
        task.setPriority(TaskPriority.valueOf(prioStr.trim().toUpperCase(Locale.ROOT)));
        taskRepository.save(task);
    }

    private void applyUpdateStatus(UUID projectId, Map<String, Object> payload) {
        Task task = resolveTask(projectId, payload, "taskId", "taskTitle");
        String statusStr = asString(payload.get("newStatus"));
        if (statusStr == null) {
            throw new IllegalArgumentException("Missing newStatus in payload.");
        }
        task.setStatus(TaskStatus.valueOf(statusStr.trim().toUpperCase(Locale.ROOT)));
        taskRepository.save(task);
    }

    private void applyUpdateDueDate(UUID projectId, Map<String, Object> payload) {
        Task task = resolveTask(projectId, payload, "taskId", "taskTitle");
        String dateStr = asString(payload.get("newDueDate"));
        if (dateStr == null) {
            throw new IllegalArgumentException("Missing newDueDate in payload.");
        }
        task.setDueDate(LocalDate.parse(dateStr.trim()));
        taskRepository.save(task);
    }

    private void applyAddDependency(UUID projectId, Map<String, Object> payload) {
        Task source = resolveTask(projectId, payload, "sourceTaskId", "sourceTaskTitle");
        Task target = resolveTask(projectId, payload, "targetTaskId", "targetTaskTitle");
        if (source.getId().equals(target.getId())) {
            throw new BusinessRuleViolationException("SELF_DEPENDENCY", "Task cannot depend on itself.");
        }
        if (dependencyRepository.existsBySourceTaskIdAndTargetTaskId(source.getId(), target.getId())) {
            throw new BusinessRuleViolationException("DUPLICATE_DEPENDENCY", "Dependency already exists.");
        }

        List<Dependency> existingDeps = dependencyRepository.findAllByProjectId(projectId);
        Map<UUID, Set<UUID>> adj = new HashMap<>();
        for (Dependency dep : existingDeps) {
            adj.computeIfAbsent(dep.getSourceTask().getId(), k -> new HashSet<>()).add(dep.getTargetTask().getId());
        }
        if (GraphCycleDetector.detectCycleOnAddEdge(adj, source.getId(), target.getId()).isPresent()) {
            throw new BusinessRuleViolationException("CIRCULAR_DEPENDENCY", "Adding this dependency would create a cycle.");
        }

        String typeStr = asString(payload.get("dependencyType"));
        DependencyType depType = typeStr != null
                ? DependencyType.valueOf(typeStr.trim().toUpperCase(Locale.ROOT))
                : DependencyType.BLOCKS;

        dependencyRepository.save(new Dependency(source, target, depType));
    }

    private void applyCreateTask(Project project, Map<String, Object> payload) {
        String title = asString(payload.get("title"));
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Missing title for CREATE_TASK.");
        }
        String description = asString(payload.get("description"));
        String prioStr = asString(payload.get("priority"));
        TaskPriority priority = prioStr != null ? TaskPriority.valueOf(prioStr.trim().toUpperCase(Locale.ROOT)) : TaskPriority.MEDIUM;

        User assignee = null;
        if (payload.get("assigneeId") != null || payload.get("assigneeName") != null) {
            assignee = resolveMemberUser(project.getId(), payload, "assigneeId", "assigneeName");
        }
        Sprint sprint = null;
        if (payload.get("sprintId") != null || payload.get("sprintName") != null) {
            sprint = resolveSprint(project.getId(), payload, "sprintId", "sprintName");
        }

        Double estimate = payload.get("estimateHours") instanceof Number n ? n.doubleValue() : null;
        LocalDate dueDate = asString(payload.get("dueDate")) != null ? LocalDate.parse(asString(payload.get("dueDate"))) : null;

        Task task = new Task(project, null, sprint, null, assignee, title.trim(), description, TaskStatus.TODO, priority, estimate, dueDate);
        taskRepository.save(task);
    }

    private Task resolveTask(UUID projectId, Map<String, Object> payload, String idKey, String titleKey) {
        String idStr = asString(payload.get(idKey));
        if (idStr != null && !idStr.isBlank()) {
            UUID id = UUID.fromString(idStr.trim());
            return taskRepository.findByIdAndProjectId(id, projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Task " + id + " no longer exists in project."));
        }
        String title = asString(payload.get(titleKey));
        if (title != null && !title.isBlank()) {
            return taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                    .filter(t -> t.getTitle().equalsIgnoreCase(title.trim()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Task titled '" + title + "' not found in project."));
        }
        throw new ResourceNotFoundException("Task reference missing (" + idKey + "/" + titleKey + ").");
    }

    private Sprint resolveSprint(UUID projectId, Map<String, Object> payload, String idKey, String nameKey) {
        String idStr = asString(payload.get(idKey));
        if (idStr != null && !idStr.isBlank()) {
            UUID id = UUID.fromString(idStr.trim());
            return sprintRepository.findByIdAndProjectId(id, projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Sprint " + id + " not found in project."));
        }
        String name = asString(payload.get(nameKey));
        if (name != null && !name.isBlank()) {
            return sprintRepository.findByProjectIdOrderByCreatedAtAsc(projectId).stream()
                    .filter(s -> s.getName().equalsIgnoreCase(name.trim()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Sprint '" + name + "' not found in project."));
        }
        throw new ResourceNotFoundException("Sprint reference missing (" + idKey + "/" + nameKey + ").");
    }

    private User resolveMemberUser(UUID projectId, Map<String, Object> payload, String idKey, String nameKey) {
        String idStr = asString(payload.get(idKey));
        if (idStr != null && !idStr.isBlank()) {
            UUID userId = UUID.fromString(idStr.trim());
            return projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                    .map(ProjectMember::getUser)
                    .orElseThrow(() -> new ResourceNotFoundException("Member " + userId + " not found in project."));
        }
        String name = asString(payload.get(nameKey));
        if (name != null && !name.isBlank()) {
            return projectMemberRepository.findByProjectId(projectId).stream()
                    .map(ProjectMember::getUser)
                    .filter(u -> u.getFullName().equalsIgnoreCase(name.trim())
                            || u.getFullName().toLowerCase(Locale.ROOT).contains(name.trim().toLowerCase(Locale.ROOT)))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Project member '" + name + "' not found."));
        }
        throw new ResourceNotFoundException("Assignee reference missing (" + idKey + "/" + nameKey + ").");
    }

    private AiMeetingExtractionResult callGeminiExtraction(
            Project project,
            String transcript,
            List<Task> tasks,
            List<Sprint> sprints,
            List<ProjectMember> members
    ) {
        String systemInstruction = """
                You are Hive-Cortex Meeting Analyst. Extract ONLY clear, unambiguous, actionable project changes from a meeting transcript.
                
                RULES:
                1. Prioritize concrete decisions & action items (task reassignments, sprint moves, priority/status/due-date updates, new tasks, clear dependencies).
                2. Match existing tasks, sprints, and team members using the IDs provided in the Project Context when confident.
                3. Omit ambiguous, speculative, or vague discussion rather than guessing.
                4. Supported changeType values:
                   - "REASSIGN": payload { "taskId": "...", "taskTitle": "...", "newAssigneeId": "...", "newAssigneeName": "..." }
                   - "MOVE_SPRINT": payload { "taskId": "...", "taskTitle": "...", "sprintId": "...", "sprintName": "..." }
                   - "UPDATE_PRIORITY": payload { "taskId": "...", "taskTitle": "...", "newPriority": "LOW|MEDIUM|HIGH|CRITICAL" }
                   - "UPDATE_STATUS": payload { "taskId": "...", "taskTitle": "...", "newStatus": "TODO|IN_PROGRESS|BLOCKED|IN_REVIEW|DONE" }
                   - "UPDATE_DUE_DATE": payload { "taskId": "...", "taskTitle": "...", "newDueDate": "YYYY-MM-DD" }
                   - "ADD_DEPENDENCY": payload { "sourceTaskId": "...", "sourceTaskTitle": "...", "targetTaskId": "...", "targetTaskTitle": "...", "dependencyType": "BLOCKS|RELATES_TO" }
                   - "CREATE_TASK": payload { "title": "...", "description": "...", "priority": "MEDIUM", "assigneeId": "...", "sprintId": "..." }
                
                Return ONLY valid JSON matching:
                {
                  "summary": "1-2 sentence summary of concrete decisions reached",
                  "changes": [
                    {
                      "changeType": "MOVE_SPRINT",
                      "humanSummary": "Move Payment API to Sprint 4",
                      "payload": { "taskId": "...", "taskTitle": "Payment API", "sprintId": "...", "sprintName": "Sprint 4" }
                    }
                  ]
                }
                """;

        Map<String, Object> contextPayload = new LinkedHashMap<>();
        contextPayload.put("projectName", project.getName());
        contextPayload.put("tasks", tasks.stream().map(t -> Map.of(
                "id", t.getId(),
                "title", t.getTitle(),
                "status", t.getStatus(),
                "priority", t.getPriority(),
                "assignee", t.getAssignee() != null ? t.getAssignee().getFullName() : "Unassigned",
                "sprint", t.getSprint() != null ? t.getSprint().getName() : "Backlog"
        )).toList());
        contextPayload.put("sprints", sprints.stream().map(s -> Map.of("id", s.getId(), "name", s.getName())).toList());
        contextPayload.put("members", members.stream().map(m -> Map.of("userId", m.getUser().getId(), "fullName", m.getUser().getFullName())).toList());

        String contextJson;
        try {
            contextJson = objectMapper.writeValueAsString(contextPayload);
        } catch (Exception e) {
            contextJson = "{}";
        }

        String userPrompt = "Project Context:\n" + contextJson + "\n\nMeeting Transcript:\n" + transcript;

        return structuredOutputService.execute(
                systemInstruction,
                userPrompt,
                AiMeetingExtractionResult.class,
                res -> res.getChanges() != null
        );
    }

    private String serializePayload(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload != null ? payload : Collections.emptyMap());
        } catch (Exception e) {
            return "{}";
        }
    }

    private Map<String, Object> parsePayload(String payloadJson) {
        if (payloadJson == null || payloadJson.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(payloadJson, new TypeReference<>() {
            });
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private String asString(Object val) {
        return val != null ? String.valueOf(val) : null;
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private void validateReadPermission(UUID projectId, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }
        if (projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId()).isEmpty()) {
            throw new AccessDeniedException("User is not a member of project " + projectId);
        }
    }

    private void validateTranscriptSubmitPermission(UUID projectId, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }
        if (user.getRole() == Role.STAKEHOLDER) {
            throw new AccessDeniedException("Stakeholders have read-only access and cannot analyze transcripts.");
        }
        if (projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId()).isEmpty()) {
            throw new AccessDeniedException("User is not a member of project " + projectId);
        }
    }

    private MeetingResponse mapToResponse(Meeting meeting) {
        List<MeetingExtractedChangeDto> changeDtos = changeRepository.findByMeetingId(meeting.getId())
                .stream()
                .map(c -> new MeetingExtractedChangeDto(
                        c.getId(),
                        c.getChangeType(),
                        c.getHumanSummary(),
                        parsePayload(c.getPayload()),
                        c.getStatus(),
                        c.getResolutionNote(),
                        c.getAppliedAt()
                ))
                .collect(Collectors.toList());

        return new MeetingResponse(
                meeting.getId(),
                meeting.getProject().getId(),
                meeting.getTitle(),
                meeting.getRawTranscript(),
                meeting.getSummary(),
                meeting.getCreatedBy().getId(),
                meeting.getCreatedBy().getFullName(),
                meeting.getProcessedAt(),
                changeDtos
        );
    }
}
