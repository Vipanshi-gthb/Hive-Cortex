import { request } from './client'

export const listProjectDocuments = async (projectId) => {
  return request(`/api/v1/projects/${projectId}/documents`)
}

export const uploadProjectDocument = async (projectId, file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request(`/api/v1/projects/${projectId}/documents`, {
    method: 'POST',
    body: formData,
  })
}

export const deleteProjectDocument = async (documentId) => {
  return request(`/api/v1/documents/${documentId}`, {
    method: 'DELETE',
  })
}

export const retryProjectEmbeddings = async (projectId) => {
  return request(`/api/v1/projects/${projectId}/documents/retry-embeddings`, {
    method: 'POST',
  })
}

export const queryProjectBrain = async (projectId, question, topK = 5) => {
  return request(`/api/v1/projects/${projectId}/brain/query`, {
    method: 'POST',
    body: JSON.stringify({ question, topK }),
  })
}
