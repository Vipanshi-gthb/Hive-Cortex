package com.hivecortex.service;

import com.hivecortex.dto.MemberWorkloadDto;
import com.hivecortex.dto.RootCauseResponse;
import com.hivecortex.dto.RootCauseResponse.BlockerNodeDto;
import com.hivecortex.dto.WorkloadAnalysisResponse;
import com.hivecortex.entity.*;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RootCauseService {

    private static final Logger log = LoggerFactory.getLogger(RootCauseService.class);

    private final MilestoneRepository milestoneRepository;
    private final TaskRepository taskRepository;
    private final DependencyRepository dependencyRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final WorkloadAnalysisService workloadAnalysisService;

    public RootCauseService(
            MilestoneRepository milestoneRepository,
            TaskRepository taskRepository,
            DependencyRepository dependencyRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository,
            WorkloadAnalysisService workloadAnalysisService
    ) {
        this.milestoneRepository = milestoneRepository;
        this.taskRepository = taskRepository;
        this.dependencyRepository = dependencyRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.workloadAnalysisService = workloadAnalysisService;
    }

    @Transactional(readOnly = true)
    public RootCauseResponse investigateMilestone(UUID milestoneId, String userEmail) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found with id: " + milestoneId));

        Project project = milestone.getProject();
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + userEmail));

        validateProjectAccess(project.getId(), currentUser);

        LocalDate today = LocalDate.now();
        boolean isDelayed = milestone.getStatus() != MilestoneStatus.COMPLETED
                && milestone.getTargetDate() != null
                && milestone.getTargetDate().isBefore(today);

        // Fetch tasks attached to this milestone
        List<Task> milestoneTasks = taskRepository.findByProjectIdAndMilestoneIdOrderByCreatedAtDesc(project.getId(), milestoneId);

        // Also fetch project workload to detect overloaded assignees
        WorkloadAnalysisResponse workload = workloadAnalysisService.getProjectWorkload(project.getId(), userEmail);
        Set<UUID> overloadedUserIds = workload.getMembers() != null
                ? workload.getMembers().stream()
                .filter(m -> "OVERLOADED".equalsIgnoreCase(m.getWorkloadStatus()))
                .map(MemberWorkloadDto::getUserId)
                .collect(Collectors.toSet())
                : Collections.emptySet();

        // Trace deterministic blocker chain:
        // 1. Identify overdue or incomplete tasks under this milestone
        // 2. Identify upstream blocking tasks (even if from other epics/milestones in the same project)
        List<BlockerNodeDto> blockerNodes = new ArrayList<>();
        Set<UUID> visitedTaskIds = new HashSet<>();
        Queue<Task> queue = new LinkedList<>();

        for (Task t : milestoneTasks) {
            if (t.getStatus() != TaskStatus.DONE) {
                queue.add(t);
                visitedTaskIds.add(t.getId());
            }
        }

        while (!queue.isEmpty()) {
            Task current = queue.poll();
            boolean isOverdue = current.getDueDate() != null && current.getDueDate().isBefore(today);
            boolean isOverloaded = current.getAssignee() != null && overloadedUserIds.contains(current.getAssignee().getId());

            // Find all tasks that block 'current' (current is targetTask in Dependency where type is BLOCKS)
            List<Dependency> incomingDeps = dependencyRepository.findByTargetTaskId(current.getId());
            List<UUID> blockedBy = new ArrayList<>();

            for (Dependency dep : incomingDeps) {
                if (dep.getType() == DependencyType.BLOCKS) {
                    Task blocker = dep.getSourceTask();
                    if (blocker.getStatus() != TaskStatus.DONE) {
                        blockedBy.add(blocker.getId());
                        if (visitedTaskIds.add(blocker.getId())) {
                            queue.add(blocker);
                        }
                    }
                }
            }

            blockerNodes.add(new BlockerNodeDto(
                    current.getId(),
                    current.getTitle(),
                    current.getStatus().name(),
                    current.getDueDate(),
                    isOverdue,
                    current.getAssignee() != null ? current.getAssignee().getFullName() : "Unassigned",
                    isOverloaded,
                    blockedBy
            ));
        }

        boolean blockersIdentified = !blockerNodes.isEmpty();
        String summary;
        String narrative;

        if (!isDelayed && !blockersIdentified) {
            summary = "Milestone is on track with no identified blockers.";
            narrative = "No delay or upstream blocking tasks were found for milestone '" + milestone.getTitle() + "'.";
        } else if (blockersIdentified) {
            long overdueCount = blockerNodes.stream().filter(BlockerNodeDto::isOverdue).count();
            long overloadedCount = blockerNodes.stream().filter(BlockerNodeDto::isAssigneeOverloaded).count();
            summary = String.format("Milestone delivery is impacted by %d incomplete task(s) in the dependency chain (%d overdue, %d assigned to overloaded members).",
                    blockerNodes.size(), overdueCount, overloadedCount);
            narrative = summary + " Upstream tasks must be completed before downstream milestones can be reached.";
        } else {
            summary = "Milestone target date has passed, but no incomplete tasks remain linked to it.";
            narrative = "The milestone target date of " + milestone.getTargetDate() + " has elapsed without active task blockers identified. Review milestone status or linked deliverables.";
        }

        return new RootCauseResponse(
                milestone.getId(),
                milestone.getTitle(),
                milestone.getStatus().name(),
                milestone.getTargetDate(),
                isDelayed,
                blockersIdentified,
                summary,
                narrative,
                blockerNodes
        );
    }

    private void validateProjectAccess(UUID projectId, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }
        boolean isMember = projectMemberRepository.findByProjectIdAndUserId(projectId, user.getId()).isPresent();
        if (!isMember) {
            throw new AccessDeniedException("User is not a member of project " + projectId);
        }
    }
}
