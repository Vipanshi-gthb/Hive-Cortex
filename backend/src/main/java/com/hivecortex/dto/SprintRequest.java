package com.hivecortex.dto;

import com.hivecortex.entity.SprintStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class SprintRequest {

    @NotBlank(message = "Sprint name is required")
    @Size(max = 255, message = "Sprint name cannot exceed 255 characters")
    private String name;

    private LocalDate startDate;
    private LocalDate endDate;
    private SprintStatus status;

    public SprintRequest() {
    }

    public SprintRequest(String name, LocalDate startDate, LocalDate endDate, SprintStatus status) {
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public SprintStatus getStatus() {
        return status;
    }

    public void setStatus(SprintStatus status) {
        this.status = status;
    }
}
