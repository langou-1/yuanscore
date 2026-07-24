import api from './index'

export function getPlatforms() {
  return api.get('/auth/platforms')
}

export function getAuthorizeUrl(platform) {
  return api.get(`/auth/${platform}/authorize`)
}
