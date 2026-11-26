package com.hivecortex.service;

import com.hivecortex.dto.WorkloadAnalysisResponse;
import com.hivecortex.entity.*;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorkloadAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(WorkloadAnalysisService.class);

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public WorkloadAnalysisService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            TaskRepository taskRepository,
            UserRepository userRepository
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public WorkloadAnalysisResponse getProjectWorkload(UUID projectId, String userEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User currentUser = getUserByEmail(userEmail);
        validateProjectAccess(projectId, currentUser);

        List<ProjectMember> members = projectMemberRepository.findByProjectId(projectId);
        List<Task> tasks = taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId);

        // Group active tasks (status != DONE) by assignee ID
        Map<UUID, List<Task>> tasksByAssignee = tasks.stream()
                .filter(t -> t.getStatus() != TaskStatus.DONE && t.getAssignee() != null)
                .collect(Collectors.groupingBy(t -> t.getAssignee().getId()));

        List<WorkloadCalculator.MemberRawWorkload> rawMembers = new ArrayList<>();

        for (ProjectMember pm : members) {
            User u = pm.getUser();
            List<Task> assignedActiveTasks = tasksByAssignee.getOrDefault(u.getId(), Collections.emptyList());

            long count = assignedActiveTasks.size();
            double hours = assignedActiveTasks.stream()
                    .mapToDouble(t -> t.getEstimateHours() != null ? t.getEstimateHours().doubleValue() : 0.0)
                    .sum();

            rawMembers.add(new WorkloadCalculator.MemberRawWorkload(
                    u.getId(),
                    u.getFullName(),
                    u.getEmail(),
                    pm.getProjectRole(),
                    count,
                    hours
            ));
        }

        return WorkloadCalculator.calculate(projectId, project.getName(), rawMembers);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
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
