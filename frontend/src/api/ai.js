import { request } from './client'

export const generatePlan = async (ideaText, projectId = null) => {
  const payload = { ideaText }
  if (projectId) {
    payload.projectId = projectId
  }
  return request('/api/v1/ai/plan', {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export const getPlanDraft = async (draftId) => {
  return request(`/api/v1/ai/plan-drafts/${draftId}`)
}

export const approvePlanDraft = async (draftId, editedPlan = null) => {
  const payload = editedPlan ? { editedPlan } : {}
  return request(`/api/v1/ai/plan-drafts/${draftId}/approve`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export const discardPlanDraft = async (draftId) => {
  return request(`/api/v1/ai/plan-drafts/${draftId}/discard`, {
    method: 'POST',
  })
}

export const getProjectRisks = async (projectId) => {
  return request(`/api/v1/projects/${projectId}/risks`)
}

export const getMilestoneRootCause = async (milestoneId) => {
  return request(`/api/v1/milestones/${milestoneId}/root-cause`)
}

export const getProjectScopeCreep = async (projectId) => {
  return request(`/api/v1/projects/${projectId}/scope-creep`)
}

export const captureProjectBaseline = async (projectId, snapshotName = null) => {
  const payload = snapshotName ? { snapshotName } : {}
  return request(`/api/v1/projects/${projectId}/baseline`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
