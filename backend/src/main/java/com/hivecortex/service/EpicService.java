package com.hivecortex.service;

import com.hivecortex.dto.EpicRequest;
import com.hivecortex.dto.EpicResponse;
import com.hivecortex.entity.Epic;
import com.hivecortex.entity.Project;
import com.hivecortex.entity.User;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.EpicRepository;
import com.hivecortex.repository.ProjectRepository;
import com.hivecortex.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class EpicService {

    private final EpicRepository epicRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectService projectService;

    public EpicService(
            EpicRepository epicRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository,
            ProjectService projectService
    ) {
        this.epicRepository = epicRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.projectService = projectService;
    }

    @Transactional(readOnly = true)
    public List<EpicResponse> getEpics(UUID projectId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        projectService.validateAccess(project, currentUser);

        return epicRepository.findByProjectIdOrderByCreatedAtAsc(projectId).stream()
                .map(EpicResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public EpicResponse getEpicById(UUID epicId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new ResourceNotFoundException("Epic", epicId));

        projectService.validateAccess(epic.getProject(), currentUser);

        return EpicResponse.fromEntity(epic);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public EpicResponse createEpic(UUID projectId, EpicRequest request, String currentUserEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        Epic epic = new Epic(
                project,
                request.getTitle(),
                request.getDescription(),
                request.getStatus()
        );

        Epic savedEpic = epicRepository.save(epic);
        return EpicResponse.fromEntity(savedEpic);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public EpicResponse updateEpic(UUID epicId, EpicRequest request, String currentUserEmail) {
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new ResourceNotFoundException("Epic", epicId));

        epic.setTitle(request.getTitle());
        epic.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            epic.setStatus(request.getStatus());
        }

        Epic updatedEpic = epicRepository.save(epic);
        return EpicResponse.fromEntity(updatedEpic);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public void deleteEpic(UUID epicId, String currentUserEmail) {
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new ResourceNotFoundException("Epic", epicId));
        epicRepository.delete(epic);
    }
}
