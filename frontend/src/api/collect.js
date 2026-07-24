import api from './index'

export function collect(scoreId) {
  return api.post(`/scores/${scoreId}/collect`)
}

export function uncollect(scoreId) {
  return api.delete(`/scores/${scoreId}/collect`)
}

export function checkCollectStatus(scoreId) {
  return api.get(`/scores/${scoreId}/collect/status`)
}
