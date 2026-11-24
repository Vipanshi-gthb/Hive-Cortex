import { request } from './client'

export async function getProjects() {
  return request('/api/v1/projects')
}

export async function getProject(id) {
  return request(`/api/v1/projects/${id}`)
}

export async function createProject(data) {
  return request('/api/v1/projects', {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export async function updateProject(id, data) {
  return request(`/api/v1/projects/${id}`, {
    method: 'PUT',
    body: JSON.stringify(data),
  })
}

export async function deleteProject(id) {
  return request(`/api/v1/projects/${id}`, {
    method: 'DELETE',
  })
}

// Members
export async function getProjectMembers(projectId) {
  return request(`/api/v1/projects/${projectId}/members`)
}

export async function addProjectMember(projectId, data) {
  return request(`/api/v1/projects/${projectId}/members`, {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export async function removeProjectMember(projectId, memberId) {
  return request(`/api/v1/projects/${projectId}/members/${memberId}`, {
    method: 'DELETE',
  })
}

// Epics
export async function getEpics(projectId) {
  return request(`/api/v1/projects/${projectId}/epics`)
}

export async function createEpic(projectId, data) {
  return request(`/api/v1/projects/${projectId}/epics`, {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export async function updateEpic(epicId, data) {
  return request(`/api/v1/epics/${epicId}`, {
    method: 'PUT',
    body: JSON.stringify(data),
  })
}

export async function deleteEpic(epicId) {
  return request(`/api/v1/epics/${epicId}`, {
    method: 'DELETE',
  })
}

// Sprints
export async function getSprints(projectId) {
  return request(`/api/v1/projects/${projectId}/sprints`)
}

export async function createSprint(projectId, data) {
  return request(`/api/v1/projects/${projectId}/sprints`, {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export async function updateSprint(sprintId, data) {
  return request(`/api/v1/sprints/${sprintId}`, {
    method: 'PUT',
    body: JSON.stringify(data),
  })
}

export async function deleteSprint(sprintId) {
  return request(`/api/v1/sprints/${sprintId}`, {
    method: 'DELETE',
  })
}

// Milestones
export async function getMilestones(projectId) {
  return request(`/api/v1/projects/${projectId}/milestones`)
}

export async function createMilestone(projectId, data) {
  return request(`/api/v1/projects/${projectId}/milestones`, {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export async function updateMilestone(milestoneId, data) {
  return request(`/api/v1/milestones/${milestoneId}`, {
    method: 'PUT',
    body: JSON.stringify(data),
  })
}

export async function deleteMilestone(milestoneId) {
  return request(`/api/v1/milestones/${milestoneId}`, {
    method: 'DELETE',
  })
}
