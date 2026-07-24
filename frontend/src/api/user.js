import api from './index'

export function getCurrentUser() {
  return api.get('/user/me')
}

export function updateProfile(data) {
  return api.put('/user/me', data)
}

export function getUserProfile(id) {
  return api.get(`/user/${id}`)
}
