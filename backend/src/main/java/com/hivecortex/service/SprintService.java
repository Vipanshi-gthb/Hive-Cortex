package com.hivecortex.service;

import com.hivecortex.dto.SprintRequest;
import com.hivecortex.dto.SprintResponse;
import com.hivecortex.entity.Project;
import com.hivecortex.entity.Sprint;
import com.hivecortex.entity.SprintStatus;
import com.hivecortex.entity.User;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.ProjectRepository;
import com.hivecortex.repository.SprintRepository;
import com.hivecortex.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SprintService {

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectService projectService;

    public SprintService(
            SprintRepository sprintRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            ProjectService projectService
    ) {
        this.sprintRepository = sprintRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.projectService = projectService;
    }

    @Transactional(readOnly = true)
    public List<SprintResponse> getSprints(UUID projectId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        projectService.validateAccess(project, currentUser);

        return sprintRepository.findByProjectIdOrderByCreatedAtAsc(projectId).stream()
                .map(SprintResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public SprintResponse getSprintById(UUID sprintId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint", sprintId));

        projectService.validateAccess(sprint.getProject(), currentUser);

        return SprintResponse.fromEntity(sprint);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public SprintResponse createSprint(UUID projectId, SprintRequest request, String currentUserEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        Sprint sprint = new Sprint(
                project,
                request.getName(),
                request.getStartDate(),
                request.getEndDate(),
                request.getStatus() != null ? request.getStatus() : SprintStatus.PLANNED
        );

        Sprint savedSprint = sprintRepository.save(sprint);
        return SprintResponse.fromEntity(savedSprint);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public SprintResponse updateSprint(UUID sprintId, SprintRequest request, String currentUserEmail) {
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint", sprintId));

        sprint.setName(request.getName());
        sprint.setStartDate(request.getStartDate());
        sprint.setEndDate(request.getEndDate());
        if (request.getStatus() != null) {
            sprint.setStatus(request.getStatus());
        }

        Sprint updatedSprint = sprintRepository.save(sprint);
        return SprintResponse.fromEntity(updatedSprint);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public void deleteSprint(UUID sprintId, String currentUserEmail) {
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new ResourceNotFoundException("Sprint", sprintId));

        sprintRepository.delete(sprint);
    }
}
