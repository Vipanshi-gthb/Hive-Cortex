package com.hivecortex.dto;

import com.hivecortex.entity.EpicStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EpicRequest {

    @NotBlank(message = "Epic title is required")
    @Size(max = 255, message = "Epic title cannot exceed 255 characters")
    private String title;

    private String description;

    private EpicStatus status;

    public EpicRequest() {
    }

    public EpicRequest(String title, String description, EpicStatus status) {
        this.title = title;
        this.description = description;
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public EpicStatus getStatus() {
        return status;
    }

    public void setStatus(EpicStatus status) {
        this.status = status;
    }
}
