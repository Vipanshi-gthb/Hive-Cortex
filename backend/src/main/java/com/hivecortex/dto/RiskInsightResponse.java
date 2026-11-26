package com.hivecortex.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RiskInsightResponse {

    private UUID projectId;
    private String projectName;
    private int healthScore;
    private String healthStatus;
    private String overallAiSummary;
    private boolean aiAvailable;
    private List<RiskCategoryInsight> risks;

    public RiskInsightResponse() {
    }

    public RiskInsightResponse(
            UUID projectId,
            String projectName,
            int healthScore,
            String healthStatus,
            String overallAiSummary,
            boolean aiAvailable,
            List<RiskCategoryInsight> risks
    ) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.healthScore = healthScore;
        this.healthStatus = healthStatus;
        this.overallAiSummary = overallAiSummary;
        this.aiAvailable = aiAvailable;
        this.risks = risks;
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

    public int getHealthScore() {
        return healthScore;
    }

    public void setHealthScore(int healthScore) {
        this.healthScore = healthScore;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }

    public String getOverallAiSummary() {
        return overallAiSummary;
    }

    public void setOverallAiSummary(String overallAiSummary) {
        this.overallAiSummary = overallAiSummary;
    }

    public boolean isAiAvailable() {
        return aiAvailable;
    }

    public void setAiAvailable(boolean aiAvailable) {
        this.aiAvailable = aiAvailable;
    }

    public List<RiskCategoryInsight> getRisks() {
        return risks;
    }

    public void setRisks(List<RiskCategoryInsight> risks) {
        this.risks = risks;
    }

    public static class RiskCategoryInsight {
        private String category; // SCHEDULE, WORKLOAD, DEPENDENCY, SCOPE, COMPLETION
        private String severity; // LOW, MEDIUM, HIGH, CRITICAL
        private double scoreImpact; // Contribution to risk or health penalty
        private String explanation; // AI explanation grounded in evidence (or null/fallback if AI unavailable)
        private String recommendation; // Actionable AI recommendation (or null/fallback if AI unavailable)
        private List<String> evidenceItemReferences; // Specific evidence keys/items cited
        private Map<String, Object> deterministicEvidence; // Raw deterministic evidence metrics

        public RiskCategoryInsight() {
        }

        public RiskCategoryInsight(
                String category,
                String severity,
                double scoreImpact,
                String explanation,
                String recommendation,
                List<String> evidenceItemReferences,
                Map<String, Object> deterministicEvidence
        ) {
            this.category = category;
            this.severity = severity;
            this.scoreImpact = scoreImpact;
            this.explanation = explanation;
            this.recommendation = recommendation;
            this.evidenceItemReferences = evidenceItemReferences;
            this.deterministicEvidence = deterministicEvidence;
        }

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public String getSeverity() {
            return severity;
        }

        public void setSeverity(String severity) {
            this.severity = severity;
        }

        public double getScoreImpact() {
            return scoreImpact;
        }

        public void setScoreImpact(double scoreImpact) {
            this.scoreImpact = scoreImpact;
        }

        public String getExplanation() {
            return explanation;
        }

        public void setExplanation(String explanation) {
            this.explanation = explanation;
        }

        public String getRecommendation() {
            return recommendation;
        }

        public void setRecommendation(String recommendation) {
            this.recommendation = recommendation;
        }

        public List<String> getEvidenceItemReferences() {
            return evidenceItemReferences;
        }

        public void setEvidenceItemReferences(List<String> evidenceItemReferences) {
            this.evidenceItemReferences = evidenceItemReferences;
        }

        public Map<String, Object> getDeterministicEvidence() {
            return deterministicEvidence;
        }

        public void setDeterministicEvidence(Map<String, Object> deterministicEvidence) {
            this.deterministicEvidence = deterministicEvidence;
        }
    }
}
