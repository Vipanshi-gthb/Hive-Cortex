package com.hivecortex.dto;

import com.hivecortex.entity.DependencyType;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class DependencyRequest {

    @NotNull(message = "Target task ID is required")
    private UUID targetTaskId;

    @NotNull(message = "Dependency type is required (BLOCKS or RELATES_TO)")
    private DependencyType type;

    public DependencyRequest() {
    }

    public DependencyRequest(UUID targetTaskId, DependencyType type) {
        this.targetTaskId = targetTaskId;
        this.type = type;
    }

    public UUID getTargetTaskId() {
        return targetTaskId;
    }

    public void setTargetTaskId(UUID targetTaskId) {
        this.targetTaskId = targetTaskId;
    }

    public DependencyType getType() {
        return type;
    }

    public void setType(DependencyType type) {
        this.type = type;
    }
}
