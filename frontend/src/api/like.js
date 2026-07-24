import api from './index'

export function like(scoreId) {
  return api.post(`/scores/${scoreId}/like`)
}

export function unlike(scoreId) {
  return api.delete(`/scores/${scoreId}/like`)
}

export function checkLikeStatus(scoreId) {
  return api.get(`/scores/${scoreId}/like/status`)
}
