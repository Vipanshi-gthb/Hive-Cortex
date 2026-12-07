import { request } from './client'

export const analyzeMeetingTranscript = async (projectId, title, rawTranscript) => {
  return request(`/api/v1/projects/${projectId}/meetings`, {
    method: 'POST',
    body: JSON.stringify({ title, rawTranscript }),
  })
}

export const listProjectMeetings = async (projectId) => {
  return request(`/api/v1/projects/${projectId}/meetings`)
}

export const getMeeting = async (meetingId) => {
  return request(`/api/v1/meetings/${meetingId}`)
}

export const applyMeetingChanges = async (meetingId, changeIds = null) => {
  const payload = changeIds && changeIds.length > 0 ? { changeIds } : {}
  return request(`/api/v1/meetings/${meetingId}/apply-changes`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}

export const discardMeetingChanges = async (meetingId, changeIds = null) => {
  const payload = changeIds && changeIds.length > 0 ? { changeIds } : {}
  return request(`/api/v1/meetings/${meetingId}/discard`, {
    method: 'POST',
    body: JSON.stringify(payload),
  })
}
