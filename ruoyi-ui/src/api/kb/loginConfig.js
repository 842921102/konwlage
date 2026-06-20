import request from '@/utils/request'

export function listLoginConfig() {
  return request({ url: '/kb/login-config/list', method: 'get' })
}

export function getLoginConfig(provider) {
  return request({ url: '/kb/login-config/' + provider, method: 'get' })
}

export function updateLoginConfig(data) {
  return request({ url: '/kb/login-config', method: 'put', data })
}

export function testLoginConfig(provider) {
  return request({ url: '/kb/login-config/test/' + provider, method: 'post' })
}
