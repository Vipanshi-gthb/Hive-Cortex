package com.hivecortex.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SimulationResult {

    private UUID projectId;
    private String projectName;
    private String scenarioType;
    private String scenarioSummary;
    private int delayDays;
    private List<ShiftedTaskDto> affectedTasks = new ArrayList<>();
    private List<ShiftedMilestoneDto> affectedMilestones = new ArrayList<>();
    private double baselineCriticalPathDuration;
    private double simulatedCriticalPathDuration;
    private String aiNarration;
    private boolean aiAvailable;

    public SimulationResult() {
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

    public String getScenarioType() {
        return scenarioType;
    }

    public void setScenarioType(String scenarioType) {
        this.scenarioType = scenarioType;
    }

    public String getScenarioSummary() {
        return scenarioSummary;
    }

    public void setScenarioSummary(String scenarioSummary) {
        this.scenarioSummary = scenarioSummary;
    }

    public int getDelayDays() {
        return delayDays;
    }

    public void setDelayDays(int delayDays) {
        this.delayDays = delayDays;
    }

    public List<ShiftedTaskDto> getAffectedTasks() {
        return affectedTasks;
    }

    public void setAffectedTasks(List<ShiftedTaskDto> affectedTasks) {
        this.affectedTasks = affectedTasks;
    }

    public List<ShiftedMilestoneDto> getAffectedMilestones() {
        return affectedMilestones;
    }

    public void setAffectedMilestones(List<ShiftedMilestoneDto> affectedMilestones) {
        this.affectedMilestones = affectedMilestones;
    }

    public double getBaselineCriticalPathDuration() {
        return baselineCriticalPathDuration;
    }

    public void setBaselineCriticalPathDuration(double baselineCriticalPathDuration) {
        this.baselineCriticalPathDuration = baselineCriticalPathDuration;
    }

    public double getSimulatedCriticalPathDuration() {
        return simulatedCriticalPathDuration;
    }

    public void setSimulatedCriticalPathDuration(double simulatedCriticalPathDuration) {
        this.simulatedCriticalPathDuration = simulatedCriticalPathDuration;
    }

    public String getAiNarration() {
        return aiNarration;
    }

    public void setAiNarration(String aiNarration) {
        this.aiNarration = aiNarration;
    }

    public boolean isAiAvailable() {
        return aiAvailable;
    }

    public void setAiAvailable(boolean aiAvailable) {
        this.aiAvailable = aiAvailable;
    }

    public static class ShiftedTaskDto {
        private UUID taskId;
        private String title;
        private String assigneeName;
        private boolean criticalPath;
        private LocalDate originalDueDate;
        private LocalDate projectedDueDate;
        private long shiftDays;
        private String reason;

        public ShiftedTaskDto() {
        }

        public ShiftedTaskDto(
                UUID taskId,
                String title,
                String assigneeName,
                boolean criticalPath,
                LocalDate originalDueDate,
                LocalDate projectedDueDate,
                long shiftDays,
                String reason
        ) {
            this.taskId = taskId;
            this.title = title;
            this.assigneeName = assigneeName;
            this.criticalPath = criticalPath;
            this.originalDueDate = originalDueDate;
            this.projectedDueDate = projectedDueDate;
            this.shiftDays = shiftDays;
            this.reason = reason;
        }

        public UUID getTaskId() {
            return taskId;
        }

        public void setTaskId(UUID taskId) {
            this.taskId = taskId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getAssigneeName() {
            return assigneeName;
        }

        public void setAssigneeName(String assigneeName) {
            this.assigneeName = assigneeName;
        }

        public boolean isCriticalPath() {
            return criticalPath;
        }

        public void setCriticalPath(boolean criticalPath) {
            this.criticalPath = criticalPath;
        }

        public LocalDate getOriginalDueDate() {
            return originalDueDate;
        }

        public void setOriginalDueDate(LocalDate originalDueDate) {
            this.originalDueDate = originalDueDate;
        }

        public LocalDate getProjectedDueDate() {
            return projectedDueDate;
        }

        public void setProjectedDueDate(LocalDate projectedDueDate) {
            this.projectedDueDate = projectedDueDate;
        }

        public long getShiftDays() {
            return shiftDays;
        }

        public void setShiftDays(long shiftDays) {
            this.shiftDays = shiftDays;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }

    public static class ShiftedMilestoneDto {
        private UUID milestoneId;
        private String title;
        private LocalDate originalTargetDate;
        private LocalDate projectedTargetDate;
        private long shiftDays;

        public ShiftedMilestoneDto() {
        }

        public ShiftedMilestoneDto(
                UUID milestoneId,
                String title,
                LocalDate originalTargetDate,
                LocalDate projectedTargetDate,
                long shiftDays
        ) {
            this.milestoneId = milestoneId;
            this.title = title;
            this.originalTargetDate = originalTargetDate;
            this.projectedTargetDate = projectedTargetDate;
            this.shiftDays = shiftDays;
        }

        public UUID getMilestoneId() {
            return milestoneId;
        }

        public void setMilestoneId(UUID milestoneId) {
            this.milestoneId = milestoneId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public LocalDate getOriginalTargetDate() {
            return originalTargetDate;
        }

        public void setOriginalTargetDate(LocalDate originalTargetDate) {
            this.originalTargetDate = originalTargetDate;
        }

        public LocalDate getProjectedTargetDate() {
            return projectedTargetDate;
        }

        public void setProjectedTargetDate(LocalDate projectedTargetDate) {
            this.projectedTargetDate = projectedTargetDate;
        }

        public long getShiftDays() {
            return shiftDays;
        }

        public void setShiftDays(long shiftDays) {
            this.shiftDays = shiftDays;
        }
    }
}
