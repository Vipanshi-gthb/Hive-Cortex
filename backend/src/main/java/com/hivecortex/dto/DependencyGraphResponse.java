package com.hivecortex.dto;

import java.util.List;
import java.util.UUID;

public class DependencyGraphResponse {

    private UUID projectId;
    private List<GraphNodeDto> nodes;
    private List<GraphEdgeDto> edges;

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
}
