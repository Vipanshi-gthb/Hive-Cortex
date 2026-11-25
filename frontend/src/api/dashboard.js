import { request } from './client'

export async function getProjectDashboard(projectId) {
  return request(`/api/v1/projects/${projectId}/dashboard`)
}

export async function getProjectHealthScore(projectId) {
  return request(`/api/v1/projects/${projectId}/health-score`)
}

export async function getProjectWorkload(projectId) {
  return request(`/api/v1/projects/${projectId}/workload`)
}
