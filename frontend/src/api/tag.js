import api from './index'

export function searchTags(keyword) {
  return api.get('/tags', { params: { keyword } })
}

export function getHotTags() {
  return api.get('/tags/hot')
}
