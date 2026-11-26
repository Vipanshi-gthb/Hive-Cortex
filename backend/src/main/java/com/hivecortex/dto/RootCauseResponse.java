package com.hivecortex.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class RootCauseResponse {

    private UUID milestoneId;
    private String milestoneTitle;
    private String milestoneStatus;
    private LocalDate targetDate;
    private boolean delayed;
    private boolean blockersIdentified;
    private String rootCauseSummary;
    private String aiNarrative;
    private List<BlockerNodeDto> blockerChain;

    public RootCauseResponse() {
    }

    public RootCauseResponse(
            UUID milestoneId,
            String milestoneTitle,
            String milestoneStatus,
            LocalDate targetDate,
            boolean delayed,
            boolean blockersIdentified,
            String rootCauseSummary,
            String aiNarrative,
            List<BlockerNodeDto> blockerChain
    ) {
        this.milestoneId = milestoneId;
        this.milestoneTitle = milestoneTitle;
        this.milestoneStatus = milestoneStatus;
        this.targetDate = targetDate;
        this.delayed = delayed;
        this.blockersIdentified = blockersIdentified;
        this.rootCauseSummary = rootCauseSummary;
        this.aiNarrative = aiNarrative;
        this.blockerChain = blockerChain;
    }

    public UUID getMilestoneId() {
        return milestoneId;
    }

    public void setMilestoneId(UUID milestoneId) {
        this.milestoneId = milestoneId;
    }

    public String getMilestoneTitle() {
        return milestoneTitle;
    }

    public void setMilestoneTitle(String milestoneTitle) {
        this.milestoneTitle = milestoneTitle;
    }

    public String getMilestoneStatus() {
        return milestoneStatus;
    }

    public void setMilestoneStatus(String milestoneStatus) {
        this.milestoneStatus = milestoneStatus;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public boolean isDelayed() {
        return delayed;
    }

    public void setDelayed(boolean delayed) {
        this.delayed = delayed;
    }

    public boolean isBlockersIdentified() {
        return blockersIdentified;
    }

    public void setBlockersIdentified(boolean blockersIdentified) {
        this.blockersIdentified = blockersIdentified;
    }

    public String getRootCauseSummary() {
        return rootCauseSummary;
    }

    public void setRootCauseSummary(String rootCauseSummary) {
        this.rootCauseSummary = rootCauseSummary;
    }

    public String getAiNarrative() {
        return aiNarrative;
    }

    public void setAiNarrative(String aiNarrative) {
        this.aiNarrative = aiNarrative;
    }

    public List<BlockerNodeDto> getBlockerChain() {
        return blockerChain;
    }

    public void setBlockerChain(List<BlockerNodeDto> blockerChain) {
        this.blockerChain = blockerChain;
    }

    public static class BlockerNodeDto {
        private UUID taskId;
        private String taskTitle;
        private String taskStatus;
        private LocalDate dueDate;
        private boolean overdue;
        private String assigneeName;
        private boolean assigneeOverloaded;
        private List<UUID> blockedByTaskIds;

        public BlockerNodeDto() {
        }

        public BlockerNodeDto(
                UUID taskId,
                String taskTitle,
                String taskStatus,
                LocalDate dueDate,
                boolean overdue,
                String assigneeName,
                boolean assigneeOverloaded,
                List<UUID> blockedByTaskIds
        ) {
            this.taskId = taskId;
            this.taskTitle = taskTitle;
            this.taskStatus = taskStatus;
            this.dueDate = dueDate;
            this.overdue = overdue;
            this.assigneeName = assigneeName;
            this.assigneeOverloaded = assigneeOverloaded;
            this.blockedByTaskIds = blockedByTaskIds;
        }

        public UUID getTaskId() {
            return taskId;
        }

        public void setTaskId(UUID taskId) {
            this.taskId = taskId;
        }

        public String getTaskTitle() {
            return taskTitle;
        }

        public void setTaskTitle(String taskTitle) {
            this.taskTitle = taskTitle;
        }

        public String getTaskStatus() {
            return taskStatus;
        }

        public void setTaskStatus(String taskStatus) {
            this.taskStatus = taskStatus;
        }

        public LocalDate getDueDate() {
            return dueDate;
        }

        public void setDueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
        }

        public boolean isOverdue() {
            return overdue;
        }

        public void setOverdue(boolean overdue) {
            this.overdue = overdue;
        }

        public String getAssigneeName() {
            return assigneeName;
        }

        public void setAssigneeName(String assigneeName) {
            this.assigneeName = assigneeName;
        }

        public boolean isAssigneeOverloaded() {
            return assigneeOverloaded;
        }

        public void setAssigneeOverloaded(boolean assigneeOverloaded) {
            this.assigneeOverloaded = assigneeOverloaded;
        }

        public List<UUID> getBlockedByTaskIds() {
            return blockedByTaskIds;
        }

        public void setBlockedByTaskIds(List<UUID> blockedByTaskIds) {
            this.blockedByTaskIds = blockedByTaskIds;
        }
    }
}
