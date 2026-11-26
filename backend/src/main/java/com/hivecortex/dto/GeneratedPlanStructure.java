package com.hivecortex.dto;

import java.util.List;

public class GeneratedPlanStructure {

    private String projectName;
    private String projectDescription;
    private List<String> extractedRequirements;
    private List<String> detectedGaps;
    private List<String> features;
    private List<GeneratedEpic> epics;
    private List<GeneratedMilestone> milestones;
    private List<GeneratedDependency> dependencies;

    public GeneratedPlanStructure() {
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public List<String> getExtractedRequirements() {
        return extractedRequirements;
    }

    public void setExtractedRequirements(List<String> extractedRequirements) {
        this.extractedRequirements = extractedRequirements;
    }

    public List<String> getDetectedGaps() {
        return detectedGaps;
    }

    public void setDetectedGaps(List<String> detectedGaps) {
        this.detectedGaps = detectedGaps;
    }

    public List<String> getFeatures() {
        return features;
    }

    public void setFeatures(List<String> features) {
        this.features = features;
    }

    public List<GeneratedEpic> getEpics() {
        return epics;
    }

    public void setEpics(List<GeneratedEpic> epics) {
        this.epics = epics;
    }

    public List<GeneratedMilestone> getMilestones() {
        return milestones;
    }

    public void setMilestones(List<GeneratedMilestone> milestones) {
        this.milestones = milestones;
    }

    public List<GeneratedDependency> getDependencies() {
        return dependencies;
    }

    public void setDependencies(List<GeneratedDependency> dependencies) {
        this.dependencies = dependencies;
    }

    public static class GeneratedEpic {
        private String title;
        private String description;
        private List<GeneratedTask> tasks;

        public GeneratedEpic() {}

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public List<GeneratedTask> getTasks() { return tasks; }
        public void setTasks(List<GeneratedTask> tasks) { this.tasks = tasks; }
    }

    public static class GeneratedTask {
        private String tempId; // Temporary ID for dependency linking, e.g. "T1"
        private String title;
        private String description;
        private String priority; // "LOW", "MEDIUM", "HIGH", "CRITICAL"
        private Double estimateHours;

        public GeneratedTask() {}

        public String getTempId() { return tempId; }
        public void setTempId(String tempId) { this.tempId = tempId; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        public Double getEstimateHours() { return estimateHours; }
        public void setEstimateHours(Double estimateHours) { this.estimateHours = estimateHours; }
    }

    public static class GeneratedMilestone {
        private String title;
        private Integer targetDayOffset; // e.g. 14 for 2 weeks from start

        public GeneratedMilestone() {}

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public Integer getTargetDayOffset() { return targetDayOffset; }
        public void setTargetDayOffset(Integer targetDayOffset) { this.targetDayOffset = targetDayOffset; }
    }

    public static class GeneratedDependency {
        private String sourceTempId; // e.g. "T1"
        private String targetTempId; // e.g. "T2"
        private String type; // "BLOCKS", "RELATES_TO"

        public GeneratedDependency() {}

        public String getSourceTempId() { return sourceTempId; }
        public void setSourceTempId(String sourceTempId) { this.sourceTempId = sourceTempId; }
        public String getTargetTempId() { return targetTempId; }
        public void setTargetTempId(String targetTempId) { this.targetTempId = targetTempId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }
}
