package com.hivecortex.dto;

import com.hivecortex.entity.Project;
import com.hivecortex.entity.ProjectStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ProjectResponse {

    private UUID id;
    private String name;
    private String description;
    private ProjectStatus status;
    private LocalDate startDate;
    private LocalDate targetEndDate;
    private UserResponse createdBy;
    private LocalDateTime createdAt;
    private List<ProjectMemberResponse> members;

    public ProjectResponse() {
    }

    public ProjectResponse(UUID id, String name, String description, ProjectStatus status, LocalDate startDate, LocalDate targetEndDate, UserResponse createdBy, LocalDateTime createdAt, List<ProjectMemberResponse> members) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
        this.startDate = startDate;
        this.targetEndDate = targetEndDate;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.members = members;
    }

    public static ProjectResponse fromEntity(Project project) {
        List<ProjectMemberResponse> memberResponses = project.getMembers() != null
                ? project.getMembers().stream().map(ProjectMemberResponse::fromEntity).toList()
                : List.of();

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStatus(),
                project.getStartDate(),
                project.getTargetEndDate(),
                UserResponse.fromEntity(project.getCreatedBy()),
                project.getCreatedAt(),
                memberResponses
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getTargetEndDate() {
        return targetEndDate;
    }

    public void setTargetEndDate(LocalDate targetEndDate) {
        this.targetEndDate = targetEndDate;
    }

    public UserResponse getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserResponse createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<ProjectMemberResponse> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberResponse> members) {
        this.members = members;
    }
}
