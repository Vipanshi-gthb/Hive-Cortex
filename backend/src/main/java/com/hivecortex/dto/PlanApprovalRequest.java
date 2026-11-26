package com.hivecortex.dto;

import jakarta.validation.Valid;

public class PlanApprovalRequest {

    /**
     * Optional edited plan structure. If null, the original staged draft payload is used.
     */
    @Valid
    private GeneratedPlanStructure editedPlan;

    public PlanApprovalRequest() {
    }

    public PlanApprovalRequest(GeneratedPlanStructure editedPlan) {
        this.editedPlan = editedPlan;
    }

    public GeneratedPlanStructure getEditedPlan() {
        return editedPlan;
    }

    public void setEditedPlan(GeneratedPlanStructure editedPlan) {
        this.editedPlan = editedPlan;
    }
}
