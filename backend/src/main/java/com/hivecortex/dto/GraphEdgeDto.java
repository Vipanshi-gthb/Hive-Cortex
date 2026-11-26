package com.hivecortex.dto;

import com.hivecortex.entity.DependencyType;
import java.util.UUID;

public class GraphEdgeDto {

    private UUID id;
    private UUID sourceTaskId;
    private UUID targetTaskId;
    private DependencyType type;
    private boolean criticalPath;

    public GraphEdgeDto() {
    }

    public GraphEdgeDto(UUID id, UUID sourceTaskId, UUID targetTaskId, DependencyType type) {
        this.id = id;
        this.sourceTaskId = sourceTaskId;
        this.targetTaskId = targetTaskId;
        this.type = type;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getSourceTaskId() {
        return sourceTaskId;
    }

    public void setSourceTaskId(UUID sourceTaskId) {
        this.sourceTaskId = sourceTaskId;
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

    public boolean isCriticalPath() {
        return criticalPath;
    }

    public void setCriticalPath(boolean criticalPath) {
        this.criticalPath = criticalPath;
    }
}
