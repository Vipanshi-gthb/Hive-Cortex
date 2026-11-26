package com.hivecortex.dto;

import java.util.UUID;

public class PlanApprovalResponse {

    private UUID draftId;
    private UUID projectId;
    private String status;
    private int epicsCreated;
    private int tasksCreated;
    private int milestonesCreated;
    private int dependenciesCreated;

    public PlanApprovalResponse() {
    }

    public PlanApprovalResponse(UUID draftId, UUID projectId, String status, int epicsCreated, int tasksCreated, int milestonesCreated, int dependenciesCreated) {
        this.draftId = draftId;
        this.projectId = projectId;
        this.status = status;
        this.epicsCreated = epicsCreated;
        this.tasksCreated = tasksCreated;
        this.milestonesCreated = milestonesCreated;
        this.dependenciesCreated = dependenciesCreated;
    }

    public UUID getDraftId() {
        return draftId;
    }

    public void setDraftId(UUID draftId) {
        this.draftId = draftId;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getEpicsCreated() {
        return epicsCreated;
    }

    public void setEpicsCreated(int epicsCreated) {
        this.epicsCreated = epicsCreated;
    }

    public int getTasksCreated() {
        return tasksCreated;
    }

    public void setTasksCreated(int tasksCreated) {
        this.tasksCreated = tasksCreated;
    }

    public int getMilestonesCreated() {
        return milestonesCreated;
    }

    public void setMilestonesCreated(int milestonesCreated) {
        this.milestonesCreated = milestonesCreated;
    }

    public int getDependenciesCreated() {
        return dependenciesCreated;
    }

    public void setDependenciesCreated(int dependenciesCreated) {
        this.dependenciesCreated = dependenciesCreated;
    }
}
