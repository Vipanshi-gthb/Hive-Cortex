package com.hivecortex.dto;

import com.hivecortex.entity.MilestoneStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class MilestoneRequest {

    @NotBlank(message = "Milestone title is required")
    @Size(max = 255, message = "Milestone title cannot exceed 255 characters")
    private String title;

    private LocalDate targetDate;
    private MilestoneStatus status;

    public MilestoneRequest() {
    }

    public MilestoneRequest(String title, LocalDate targetDate, MilestoneStatus status) {
        this.title = title;
        this.targetDate = targetDate;
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public MilestoneStatus getStatus() {
        return status;
    }

    public void setStatus(MilestoneStatus status) {
        this.status = status;
    }
}
