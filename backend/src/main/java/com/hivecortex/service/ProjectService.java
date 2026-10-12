package com.hivecortex.service;

import com.hivecortex.dto.ProjectMemberRequest;
import com.hivecortex.dto.ProjectMemberResponse;
import com.hivecortex.dto.ProjectRequest;
import com.hivecortex.dto.ProjectResponse;
import com.hivecortex.entity.Project;
import com.hivecortex.entity.ProjectMember;
import com.hivecortex.entity.Role;
import com.hivecortex.entity.User;
import com.hivecortex.exception.BusinessRuleViolationException;
import com.hivecortex.exception.ResourceNotFoundException;
import com.hivecortex.repository.ProjectMemberRepository;
import com.hivecortex.repository.ProjectRepository;
import com.hivecortex.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ProjectResponse createProject(ProjectRequest request, String currentUserEmail) {
        User creator = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Project project = new Project(
                request.getName(),
                request.getDescription(),
                request.getStatus(),
                request.getStartDate(),
                request.getTargetEndDate(),
                creator
        );

        // Automatically add creator as a project member with Project Manager role
        ProjectMember managerMembership = new ProjectMember(project, creator, "Project Manager");
        project.addMember(managerMembership);

        Project savedProject = projectRepository.save(project);
        return ProjectResponse.fromEntity(savedProject);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjects(String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        List<Project> projects;
        if (currentUser.getRole() == Role.PROJECT_MANAGER) {
            projects = projectRepository.findAllByOrderByCreatedAtDesc();
        } else {
            projects = projectRepository.findDistinctByMembersUserId(currentUser.getId());
        }

        return projects.stream().map(ProjectResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(UUID projectId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        validateAccess(project, currentUser);
        return ProjectResponse.fromEntity(project);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ProjectResponse updateProject(UUID projectId, ProjectRequest request, String currentUserEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            project.setStatus(request.getStatus());
        }
        project.setStartDate(request.getStartDate());
        project.setTargetEndDate(request.getTargetEndDate());

        Project updatedProject = projectRepository.save(project);
        return ProjectResponse.fromEntity(updatedProject);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public void deleteProject(UUID projectId, String currentUserEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
        projectRepository.delete(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectMemberResponse> getProjectMembers(UUID projectId, String currentUserEmail) {
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", currentUserEmail));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        validateAccess(project, currentUser);
        return projectMemberRepository.findByProjectId(projectId).stream()
                .map(ProjectMemberResponse::fromEntity)
                .toList();
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ProjectMemberResponse addMember(UUID projectId, ProjectMemberRequest request, String currentUserEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        User targetUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        if (projectMemberRepository.existsByProjectIdAndUserId(projectId, targetUser.getId())) {
            throw new BusinessRuleViolationException(
                    "USER_ALREADY_MEMBER",
                    String.format("User '%s' is already a member of this project.", targetUser.getEmail())
            );
        }

        ProjectMember member = new ProjectMember(
                project,
                targetUser,
                request.getProjectRole() != null ? request.getProjectRole() : targetUser.getRole().name()
        );

        ProjectMember savedMember = projectMemberRepository.save(member);
        return ProjectMemberResponse.fromEntity(savedMember);
    }

    @Transactional
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public void removeMember(UUID projectId, UUID memberOrUserId, String currentUserEmail) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project", projectId);
        }

        // Check if memberOrUserId is project_member ID or user ID
        ProjectMember member = projectMemberRepository.findById(memberOrUserId)
                .or(() -> projectMemberRepository.findByProjectIdAndUserId(projectId, memberOrUserId))
                .orElseThrow(() -> new ResourceNotFoundException("ProjectMember", memberOrUserId));

        if (!member.getProject().getId().equals(projectId)) {
            throw new BusinessRuleViolationException(
                    "INVALID_MEMBERSHIP",
                    "Member does not belong to the specified project."
            );
        }

        projectMemberRepository.delete(member);
    }

    /**
     * Checks whether the current user is authorized to view the project.
     * PROJECT_MANAGER has global access; DEVELOPER and STAKEHOLDER must be project members.
     */
    public void validateAccess(Project project, User user) {
        if (user.getRole() == Role.PROJECT_MANAGER) {
            return;
        }

        boolean isMember = projectRepository.isUserMemberOfProject(project.getId(), user.getId());
        if (!isMember) {
            throw new AccessDeniedException("Access denied: You are not a member of this project.");
        }
    }
}
