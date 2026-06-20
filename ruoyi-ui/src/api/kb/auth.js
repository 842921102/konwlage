import request from '@/utils/request'

export function listLoginProviders() {
  return request({ url: '/kb/auth/providers', method: 'get', headers: { isToken: false } })
}

export function getSocialLoginUrl(provider) {
  return request({ url: '/kb/auth/' + provider + '/login', method: 'get', headers: { isToken: false } })
}

export function listSocialBinds() {
  return request({ url: '/kb/auth/bind/list', method: 'get' })
}

export function bindSocialAccount(provider, data) {
  return request({ url: '/kb/auth/' + provider + '/bind', method: 'post', data })
}

export function unbindSocialAccount(provider) {
  return request({ url: '/kb/auth/' + provider + '/unbind', method: 'post' })
}
