import client from './client'

export const generatePlan = async (ideaText, projectId = null) => {
  const payload = { ideaText }
  if (projectId) {
    payload.projectId = projectId
  }
  const response = await client.post('/api/v1/ai/plan', payload)
  return response.data
}

export const getPlanDraft = async (draftId) => {
  const response = await client.get(`/api/v1/ai/plan-drafts/${draftId}`)
  return response.data
}

export const approvePlanDraft = async (draftId, editedPlan = null) => {
  const payload = editedPlan ? { editedPlan } : {}
  const response = await client.post(`/api/v1/ai/plan-drafts/${draftId}/approve`, payload)
  return response.data
}

export const discardPlanDraft = async (draftId) => {
  const response = await client.post(`/api/v1/ai/plan-drafts/${draftId}/discard`)
  return response.data
}

export const getProjectRisks = async (projectId) => {
  const response = await client.get(`/api/v1/projects/${projectId}/risks`)
  return response.data
}
