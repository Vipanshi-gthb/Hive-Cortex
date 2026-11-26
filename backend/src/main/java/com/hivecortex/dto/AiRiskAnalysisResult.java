package com.hivecortex.dto;

import java.util.List;

public class AiRiskAnalysisResult {

    private String overallSummary;
    private List<CategoryAiInsight> categoryInsights;

    public AiRiskAnalysisResult() {
    }

    public String getOverallSummary() {
        return overallSummary;
    }

    public void setOverallSummary(String overallSummary) {
        this.overallSummary = overallSummary;
    }

    public List<CategoryAiInsight> getCategoryInsights() {
        return categoryInsights;
    }

    public void setCategoryInsights(List<CategoryAiInsight> categoryInsights) {
        this.categoryInsights = categoryInsights;
    }

    public static class CategoryAiInsight {
        private String category; // SCHEDULE, WORKLOAD, DEPENDENCY, SCOPE, COMPLETION
        private String severity; // LOW, MEDIUM, HIGH, CRITICAL
        private String explanation;
        private String recommendation;
        private List<String> evidenceItemReferences;

        public CategoryAiInsight() {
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
    }
}
