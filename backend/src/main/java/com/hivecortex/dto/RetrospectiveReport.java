package com.hivecortex.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RetrospectiveReport {

    private UUID id;
    private UUID projectId;
    private UUID sprintId;
    private String scopeLabel;
    private boolean sufficientData;
    private boolean aiAvailable;
    private LocalDateTime generatedAt;
    private EvidenceSummary evidenceSummary;
    private String executiveSummary;
    private List<String> wentWell = new ArrayList<>();
    private List<String> wentWrong = new ArrayList<>();
    private List<String> bottlenecks = new ArrayList<>();
    private List<String> rootCauses = new ArrayList<>();
    private List<String> workloadIssues = new ArrayList<>();
    private List<String> scopeIssues = new ArrayList<>();
    private List<String> lessonsLearned = new ArrayList<>();
    private List<String> recommendations = new ArrayList<>();

    public RetrospectiveReport() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public UUID getSprintId() {
        return sprintId;
    }

    public void setSprintId(UUID sprintId) {
        this.sprintId = sprintId;
    }

    public String getScopeLabel() {
        return scopeLabel;
    }

    public void setScopeLabel(String scopeLabel) {
        this.scopeLabel = scopeLabel;
    }

    public boolean isSufficientData() {
        return sufficientData;
    }

    public void setSufficientData(boolean sufficientData) {
        this.sufficientData = sufficientData;
    }

    public boolean isAiAvailable() {
        return aiAvailable;
    }

    public void setAiAvailable(boolean aiAvailable) {
        this.aiAvailable = aiAvailable;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }

    public EvidenceSummary getEvidenceSummary() {
        return evidenceSummary;
    }

    public void setEvidenceSummary(EvidenceSummary evidenceSummary) {
        this.evidenceSummary = evidenceSummary;
    }

    public String getExecutiveSummary() {
        return executiveSummary;
    }

    public void setExecutiveSummary(String executiveSummary) {
        this.executiveSummary = executiveSummary;
    }

    public List<String> getWentWell() {
        return wentWell;
    }

    public void setWentWell(List<String> wentWell) {
        this.wentWell = wentWell != null ? wentWell : new ArrayList<>();
    }

    public List<String> getWentWrong() {
        return wentWrong;
    }

    public void setWentWrong(List<String> wentWrong) {
        this.wentWrong = wentWrong != null ? wentWrong : new ArrayList<>();
    }

    public List<String> getBottlenecks() {
        return bottlenecks;
    }

    public void setBottlenecks(List<String> bottlenecks) {
        this.bottlenecks = bottlenecks != null ? bottlenecks : new ArrayList<>();
    }

    public List<String> getRootCauses() {
        return rootCauses;
    }

    public void setRootCauses(List<String> rootCauses) {
        this.rootCauses = rootCauses != null ? rootCauses : new ArrayList<>();
    }

    public List<String> getWorkloadIssues() {
        return workloadIssues;
    }

    public void setWorkloadIssues(List<String> workloadIssues) {
        this.workloadIssues = workloadIssues != null ? workloadIssues : new ArrayList<>();
    }

    public List<String> getScopeIssues() {
        return scopeIssues;
    }

    public void setScopeIssues(List<String> scopeIssues) {
        this.scopeIssues = scopeIssues != null ? scopeIssues : new ArrayList<>();
    }

    public List<String> getLessonsLearned() {
        return lessonsLearned;
    }

    public void setLessonsLearned(List<String> lessonsLearned) {
        this.lessonsLearned = lessonsLearned != null ? lessonsLearned : new ArrayList<>();
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations != null ? recommendations : new ArrayList<>();
    }

    public static class EvidenceSummary {
        private int totalTasks;
        private int completedTasks;
        private int delayedTasks;
        private int blockedTasks;
        private int scopeAddedTasks;
        private double scopeGrowthPercent;
        private int overloadedMembersCount;
        private int meetingsCount;
        private int appliedMeetingChangesCount;
        private int highSeverityRisksCount;
        private int healthScore;

        public EvidenceSummary() {
        }

        public int getTotalTasks() {
            return totalTasks;
        }

        public void setTotalTasks(int totalTasks) {
            this.totalTasks = totalTasks;
        }

        public int getCompletedTasks() {
            return completedTasks;
        }

        public void setCompletedTasks(int completedTasks) {
            this.completedTasks = completedTasks;
        }

        public int getDelayedTasks() {
            return delayedTasks;
        }

        public void setDelayedTasks(int delayedTasks) {
            this.delayedTasks = delayedTasks;
        }

        public int getBlockedTasks() {
            return blockedTasks;
        }

        public void setBlockedTasks(int blockedTasks) {
            this.blockedTasks = blockedTasks;
        }

        public int getScopeAddedTasks() {
            return scopeAddedTasks;
        }

        public void setScopeAddedTasks(int scopeAddedTasks) {
            this.scopeAddedTasks = scopeAddedTasks;
        }

        public double getScopeGrowthPercent() {
            return scopeGrowthPercent;
        }

        public void setScopeGrowthPercent(double scopeGrowthPercent) {
            this.scopeGrowthPercent = scopeGrowthPercent;
        }

        public int getOverloadedMembersCount() {
            return overloadedMembersCount;
        }

        public void setOverloadedMembersCount(int overloadedMembersCount) {
            this.overloadedMembersCount = overloadedMembersCount;
        }

        public int getMeetingsCount() {
            return meetingsCount;
        }

        public void setMeetingsCount(int meetingsCount) {
            this.meetingsCount = meetingsCount;
        }

        public int getAppliedMeetingChangesCount() {
            return appliedMeetingChangesCount;
        }

        public void setAppliedMeetingChangesCount(int appliedMeetingChangesCount) {
            this.appliedMeetingChangesCount = appliedMeetingChangesCount;
        }

        public int getHighSeverityRisksCount() {
            return highSeverityRisksCount;
        }

        public void setHighSeverityRisksCount(int highSeverityRisksCount) {
            this.highSeverityRisksCount = highSeverityRisksCount;
        }

        public int getHealthScore() {
            return healthScore;
        }

        public void setHealthScore(int healthScore) {
            this.healthScore = healthScore;
        }
    }
}
