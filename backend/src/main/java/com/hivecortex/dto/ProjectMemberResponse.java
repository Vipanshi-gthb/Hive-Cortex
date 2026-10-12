package com.hivecortex.dto;

import com.hivecortex.entity.ProjectMember;
import com.hivecortex.entity.Role;

import java.time.LocalDateTime;
import java.util.UUID;

public class ProjectMemberResponse {

    private UUID id;
    private UUID userId;
    private String email;
    private String fullName;
    private Role systemRole;
    private String projectRole;
    private LocalDateTime createdAt;

    public ProjectMemberResponse() {
    }

    public ProjectMemberResponse(UUID id, UUID userId, String email, String fullName, Role systemRole, String projectRole, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
        this.systemRole = systemRole;
        this.projectRole = projectRole;
        this.createdAt = createdAt;
    }

    public static ProjectMemberResponse fromEntity(ProjectMember member) {
        return new ProjectMemberResponse(
                member.getId(),
                member.getUser().getId(),
                member.getUser().getEmail(),
                member.getUser().getFullName(),
                member.getUser().getRole(),
                member.getProjectRole(),
                member.getCreatedAt()
        );
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Role getSystemRole() {
        return systemRole;
    }

    public void setSystemRole(Role systemRole) {
        this.systemRole = systemRole;
    }

    public String getProjectRole() {
        return projectRole;
    }

    public void setProjectRole(String projectRole) {
        this.projectRole = projectRole;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
