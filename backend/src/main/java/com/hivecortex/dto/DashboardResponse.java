package com.hivecortex.dto;

import com.hivecortex.entity.TaskPriority;
import com.hivecortex.entity.TaskStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DashboardResponse {

    private UUID projectId;
    private String projectName;

    // Task counts by status (TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE)
    private Map<String, Long> taskCountsByStatus;
    private long totalTasks;

    // Overdue tasks
    private long overdueTasksCount;
    private List<TaskSummaryDto> overdueTasks;

    // Tasks due in next 7 days
    private long tasksDueNext7DaysCount;
    private List<TaskSummaryDto> tasksDueNext7Days;

    // Milestone progress
    private long totalMilestones;
    private long completedMilestones;
    private double milestoneCompletionPercentage;

    // Health Score summary
    private HealthScoreResponse healthScore;

    public DashboardResponse() {
    }

    public DashboardResponse(
            UUID projectId,
            String projectName,
            Map<String, Long> taskCountsByStatus,
            long totalTasks,
            long overdueTasksCount,
            List<TaskSummaryDto> overdueTasks,
            long tasksDueNext7DaysCount,
            List<TaskSummaryDto> tasksDueNext7Days,
            long totalMilestones,
            long completedMilestones,
            double milestoneCompletionPercentage,
            HealthScoreResponse healthScore
    ) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.taskCountsByStatus = taskCountsByStatus;
        this.totalTasks = totalTasks;
        this.overdueTasksCount = overdueTasksCount;
        this.overdueTasks = overdueTasks;
        this.tasksDueNext7DaysCount = tasksDueNext7DaysCount;
        this.tasksDueNext7Days = tasksDueNext7Days;
        this.totalMilestones = totalMilestones;
        this.completedMilestones = completedMilestones;
        this.milestoneCompletionPercentage = milestoneCompletionPercentage;
        this.healthScore = healthScore;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public Map<String, Long> getTaskCountsByStatus() {
        return taskCountsByStatus;
    }

    public void setTaskCountsByStatus(Map<String, Long> taskCountsByStatus) {
        this.taskCountsByStatus = taskCountsByStatus;
    }

    public long getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(long totalTasks) {
        this.totalTasks = totalTasks;
    }

    public long getOverdueTasksCount() {
        return overdueTasksCount;
    }

    public void setOverdueTasksCount(long overdueTasksCount) {
        this.overdueTasksCount = overdueTasksCount;
    }

    public List<TaskSummaryDto> getOverdueTasks() {
        return overdueTasks;
    }

    public void setOverdueTasks(List<TaskSummaryDto> overdueTasks) {
        this.overdueTasks = overdueTasks;
    }

    public long getTasksDueNext7DaysCount() {
        return tasksDueNext7DaysCount;
    }

    public void setTasksDueNext7DaysCount(long tasksDueNext7DaysCount) {
        this.tasksDueNext7DaysCount = tasksDueNext7DaysCount;
    }

    public List<TaskSummaryDto> getTasksDueNext7Days() {
        return tasksDueNext7Days;
    }

    public void setTasksDueNext7Days(List<TaskSummaryDto> tasksDueNext7Days) {
        this.tasksDueNext7Days = tasksDueNext7Days;
    }

    public long getTotalMilestones() {
        return totalMilestones;
    }

    public void setTotalMilestones(long totalMilestones) {
        this.totalMilestones = totalMilestones;
    }

    public long getCompletedMilestones() {
        return completedMilestones;
    }

    public void setCompletedMilestones(long completedMilestones) {
        this.completedMilestones = completedMilestones;
    }

    public double getMilestoneCompletionPercentage() {
        return milestoneCompletionPercentage;
    }

    public void setMilestoneCompletionPercentage(double milestoneCompletionPercentage) {
        this.milestoneCompletionPercentage = milestoneCompletionPercentage;
    }

    public HealthScoreResponse getHealthScore() {
        return healthScore;
    }

    public void setHealthScore(HealthScoreResponse healthScore) {
        this.healthScore = healthScore;
    }

    public static class TaskSummaryDto {
        private UUID id;
        private String title;
        private TaskStatus status;
        private TaskPriority priority;
        private LocalDate dueDate;
        private String assigneeName;

        public TaskSummaryDto() {
        }

        public TaskSummaryDto(UUID id, String title, TaskStatus status, TaskPriority priority, LocalDate dueDate, String assigneeName) {
            this.id = id;
            this.title = title;
            this.status = status;
            this.priority = priority;
            this.dueDate = dueDate;
            this.assigneeName = assigneeName;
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

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }

        public String getAssigneeName() {
            return assigneeName;
        }

        public void setAssigneeName(String assigneeName) {
            this.assigneeName = assigneeName;
        }
    }
}
