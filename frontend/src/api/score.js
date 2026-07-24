import api from './index'

export function listScores(params) {
  return api.get('/scores', { params })
}

export function getScoreDetail(id) {
  return api.get(`/scores/${id}`)
}

export function createScore(formData) {
  return api.post('/scores', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function updateScore(id, data) {
  return api.put(`/scores/${id}`, data)
}

export function deleteScore(id) {
  return api.delete(`/scores/${id}`)
}

export function getTxtContent(id) {
  return api.get(`/scores/${id}/txt/content`, { responseType: 'text' })
}

export function getMidiDataUrl(id) {
  return `/api/v1/scores/${id}/midi/data`
}
