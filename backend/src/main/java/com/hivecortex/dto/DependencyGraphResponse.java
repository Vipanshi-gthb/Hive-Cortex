package com.hivecortex.dto;

import java.util.List;
import java.util.UUID;

public class DependencyGraphResponse {

    private UUID projectId;
    private List<GraphNodeDto> nodes;
    private List<GraphEdgeDto> edges;
    private List<UUID> criticalPathTaskIds;
    private List<UUID> criticalPathEdgeIds;
    private Double criticalPathDuration;

    public DependencyGraphResponse() {
    }

    public DependencyGraphResponse(UUID projectId, List<GraphNodeDto> nodes, List<GraphEdgeDto> edges) {
        this.projectId = projectId;
        this.nodes = nodes;
        this.edges = edges;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public List<GraphNodeDto> getNodes() {
        return nodes;
    }

    public void setNodes(List<GraphNodeDto> nodes) {
        this.nodes = nodes;
    }

    public List<GraphEdgeDto> getEdges() {
        return edges;
    }

    public void setEdges(List<GraphEdgeDto> edges) {
        this.edges = edges;
    }

    public List<UUID> getCriticalPathTaskIds() {
        return criticalPathTaskIds;
    }

    public void setCriticalPathTaskIds(List<UUID> criticalPathTaskIds) {
        this.criticalPathTaskIds = criticalPathTaskIds;
    }

    public List<UUID> getCriticalPathEdgeIds() {
        return criticalPathEdgeIds;
    }

    public void setCriticalPathEdgeIds(List<UUID> criticalPathEdgeIds) {
        this.criticalPathEdgeIds = criticalPathEdgeIds;
    }

    public Double getCriticalPathDuration() {
        return criticalPathDuration;
    }

    public void setCriticalPathDuration(Double criticalPathDuration) {
        this.criticalPathDuration = criticalPathDuration;
    }
}
