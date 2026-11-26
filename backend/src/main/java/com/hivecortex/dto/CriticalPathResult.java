package com.hivecortex.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CriticalPathResult {

    private List<UUID> pathTaskIds = new ArrayList<>();
    private List<UUID> pathEdgeIds = new ArrayList<>();
    private double totalDuration;

    public CriticalPathResult() {
    }

    public CriticalPathResult(List<UUID> pathTaskIds, List<UUID> pathEdgeIds, double totalDuration) {
        this.pathTaskIds = pathTaskIds != null ? pathTaskIds : new ArrayList<>();
        this.pathEdgeIds = pathEdgeIds != null ? pathEdgeIds : new ArrayList<>();
        this.totalDuration = totalDuration;
    }

    public List<UUID> getPathTaskIds() {
        return pathTaskIds;
    }

    public void setPathTaskIds(List<UUID> pathTaskIds) {
        this.pathTaskIds = pathTaskIds;
    }

    public List<UUID> getPathEdgeIds() {
        return pathEdgeIds;
    }

    public void setPathEdgeIds(List<UUID> pathEdgeIds) {
        this.pathEdgeIds = pathEdgeIds;
    }

    public double getTotalDuration() {
        return totalDuration;
    }

    public void setTotalDuration(double totalDuration) {
        this.totalDuration = totalDuration;
    }
}
