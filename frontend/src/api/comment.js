import api from './index'

export function createComment(scoreId, content) {
  return api.post(`/scores/${scoreId}/comments`, { content })
}

export function listComments(scoreId, page = 1, size = 20) {
  return api.get(`/scores/${scoreId}/comments`, { params: { page, size } })
}

export function deleteComment(commentId) {
  return api.delete(`/comments/${commentId}`)
}
