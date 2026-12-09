import { request } from './client'

export const runWhatIfSimulation = async (projectId, payload) => {
  return request(`/api/v1/projects/${projectId}/simulate`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
