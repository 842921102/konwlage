import request from '@/utils/request'

export function getEnterpriseInfo() {
  return request({ url: '/kb/system/enterprise/info', method: 'get' })
}

export function getEnterprise(id) {
  return request({ url: '/kb/system/enterprise/' + id, method: 'get' })
}

export function updateEnterprise(data) {
  return request({ url: '/kb/system/enterprise', method: 'put', data })
}
