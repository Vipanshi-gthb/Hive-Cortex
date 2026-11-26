package com.hivecortex.dto;

import com.hivecortex.entity.TaskPriority;
import com.hivecortex.entity.TaskStatus;
import java.time.LocalDate;
import java.util.UUID;

public class GraphNodeDto {

    private UUID id;
    private String title;
    private TaskStatus status;
    private TaskPriority priority;
    private UUID assigneeId;
    private String assigneeName;
    private LocalDate dueDate;
    private Double estimateHours;
    private UUID epicId;
    private String epicTitle;
    private boolean criticalPath;

    public GraphNodeDto() {
    }

    public GraphNodeDto(UUID id, String title, TaskStatus status, TaskPriority priority, UUID assigneeId, String assigneeName, LocalDate dueDate, Double estimateHours, UUID epicId, String epicTitle) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.priority = priority;
        this.assigneeId = assigneeId;
        this.assigneeName = assigneeName;
        this.dueDate = dueDate;
        this.estimateHours = estimateHours;
        this.epicId = epicId;
        this.epicTitle = epicTitle;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public UUID getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(UUID assigneeId) {
        this.assigneeId = assigneeId;
    }

    public String getAssigneeName() {
        return assigneeName;
    }

    public void setAssigneeName(String assigneeName) {
        this.assigneeName = assigneeName;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Double getEstimateHours() {
        return estimateHours;
    }

    public void setEstimateHours(Double estimateHours) {
        this.estimateHours = estimateHours;
    }

    public UUID getEpicId() {
        return epicId;
    }

    public void setEpicId(UUID epicId) {
        this.epicId = epicId;
    }

    public String getEpicTitle() {
        return epicTitle;
    }

    public void setEpicTitle(String epicTitle) {
        this.epicTitle = epicTitle;
    }

    public boolean isCriticalPath() {
        return criticalPath;
    }

    public void setCriticalPath(boolean criticalPath) {
        this.criticalPath = criticalPath;
    }
}
