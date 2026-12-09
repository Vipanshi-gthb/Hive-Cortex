import { request } from './client'

export const generateRetrospective = async (projectId, sprintId = null) => {
  const query = sprintId ? `?sprintId=${encodeURIComponent(sprintId)}` : ''
  return request(`/api/v1/projects/${projectId}/retrospective${query}`)
}

export const listPastRetrospectives = async (projectId) => {
  return request(`/api/v1/projects/${projectId}/retrospectives`)
}
