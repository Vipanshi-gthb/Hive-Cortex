package com.hivecortex.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public class ProjectMemberRequest {

    @NotNull(message = "User ID is required")
    private UUID userId;

    @Size(max = 100, message = "Project role cannot exceed 100 characters")
    private String projectRole;

    public ProjectMemberRequest() {
    }

    public ProjectMemberRequest(UUID userId, String projectRole) {
        this.userId = userId;
        this.projectRole = projectRole;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getProjectRole() {
        return projectRole;
    }

    public void setProjectRole(String projectRole) {
        this.projectRole = projectRole;
    }
}
