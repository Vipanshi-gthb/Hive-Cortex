import { request } from './client'

export async function getTasks(projectId, filters = {}) {
  const query = new URLSearchParams()
  if (filters.status) query.append('status', filters.status)
  if (filters.priority) query.append('priority', filters.priority)
  if (filters.assigneeId) query.append('assigneeId', filters.assigneeId)
  if (filters.epicId) query.append('epicId', filters.epicId)
  if (filters.sprintId) query.append('sprintId', filters.sprintId)
  if (filters.milestoneId) query.append('milestoneId', filters.milestoneId)
  if (filters.q) query.append('q', filters.q)

  const queryString = query.toString() ? `?${query.toString()}` : ''
  return request(`/api/v1/projects/${projectId}/tasks${queryString}`)
}

export async function getTask(taskId) {
  return request(`/api/v1/tasks/${taskId}`)
}

export async function createTask(projectId, data) {
  return request(`/api/v1/projects/${projectId}/tasks`, {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export async function updateTask(taskId, data) {
  return request(`/api/v1/tasks/${taskId}`, {
    method: 'PUT',
    body: JSON.stringify(data),
  })
}

export async function deleteTask(taskId) {
  return request(`/api/v1/tasks/${taskId}`, {
    method: 'DELETE',
  })
}

// Comments
export async function getComments(taskId) {
  return request(`/api/v1/tasks/${taskId}/comments`)
}

export async function addComment(taskId, data) {
  return request(`/api/v1/tasks/${taskId}/comments`, {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export async function deleteComment(commentId) {
  return request(`/api/v1/comments/${commentId}`, {
    method: 'DELETE',
  })
}

// Dependencies
export async function getProjectDependencyGraph(projectId) {
  return request(`/api/v1/projects/${projectId}/dependency-graph`)
}

export async function getProjectCriticalPath(projectId) {
  return request(`/api/v1/projects/${projectId}/critical-path`)
}

export async function getTaskDependencies(taskId) {
  return request(`/api/v1/tasks/${taskId}/dependencies`)
}

export async function createTaskDependency(taskId, data) {
  return request(`/api/v1/tasks/${taskId}/dependencies`, {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export async function deleteTaskDependency(taskId, dependencyId) {
  return request(`/api/v1/tasks/${taskId}/dependencies/${dependencyId}`, {
    method: 'DELETE',
  })
}
