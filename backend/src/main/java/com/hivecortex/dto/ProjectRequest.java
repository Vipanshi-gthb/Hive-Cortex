package com.hivecortex.dto;

import com.hivecortex.entity.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class ProjectRequest {

    @NotBlank(message = "Project name is required")
    @Size(max = 255, message = "Project name cannot exceed 255 characters")
    private String name;

    private String description;

    private ProjectStatus status;

    private LocalDate startDate;

    private LocalDate targetEndDate;

    public ProjectRequest() {
    }

    public ProjectRequest(String name, String description, ProjectStatus status, LocalDate startDate, LocalDate targetEndDate) {
        this.name = name;
        this.description = description;
        this.status = status;
        this.startDate = startDate;
        this.targetEndDate = targetEndDate;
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
}
