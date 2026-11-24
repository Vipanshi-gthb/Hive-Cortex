package com.hivecortex.service;

import com.hivecortex.dto.MilestoneRequest;
import com.hivecortex.dto.MilestoneResponse;
import com.hivecortex.entity.Milestone;
import com.hivecortex.entity.MilestoneStatus;
import com.hivecortex.entity.Project;
import com.hivecortex.entity.User;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.MilestoneRepository;
import com.hivecortex.repository.ProjectRepository;
import com.hivecortex.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MilestoneService {

    private final MilestoneRepository milestoneRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectService projectService;

    public MilestoneService(
            MilestoneRepository milestoneRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            ProjectService projectService
    ) {
        this.milestoneRepository = milestoneRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.projectService = projectService;
    }

    @Transactional(readOnly = true)
    public List<MilestoneResponse> getMilestones(UUID projectId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        projectService.validateAccess(project, currentUser);

        return milestoneRepository.findByProjectIdOrderByCreatedAtAsc(projectId).stream()
                .map(MilestoneResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public MilestoneResponse getMilestoneById(UUID milestoneId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone", milestoneId));

        projectService.validateAccess(milestone.getProject(), currentUser);

        return MilestoneResponse.fromEntity(milestone);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public MilestoneResponse createMilestone(UUID projectId, MilestoneRequest request, String currentUserEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        Milestone milestone = new Milestone(
                project,
                request.getTitle(),
                request.getTargetDate(),
                request.getStatus() != null ? request.getStatus() : MilestoneStatus.PENDING
        );

        Milestone savedMilestone = milestoneRepository.save(milestone);
        return MilestoneResponse.fromEntity(savedMilestone);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public MilestoneResponse updateMilestone(UUID milestoneId, MilestoneRequest request, String currentUserEmail) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone", milestoneId));

        milestone.setTitle(request.getTitle());
        milestone.setTargetDate(request.getTargetDate());
        if (request.getStatus() != null) {
            milestone.setStatus(request.getStatus());
        }

        Milestone updatedMilestone = milestoneRepository.save(milestone);
        return MilestoneResponse.fromEntity(updatedMilestone);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public void deleteMilestone(UUID milestoneId, String currentUserEmail) {
        Milestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone", milestoneId));

        milestoneRepository.delete(milestone);
    }
}
