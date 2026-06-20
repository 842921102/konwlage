import request from '@/utils/request'

export function getEnterpriseInfo() {
  return request({ url: '/kb/system/enterprise/info', method: 'get' })
}

export function getEnterprisePublic() {
  return request({
    url: '/kb/portal/branding',
    method: 'get',
    headers: { isToken: false }
  })
}

export function getEnterprise(id) {
  return request({ url: '/kb/system/enterprise/' + id, method: 'get' })
}

export function updateEnterprise(data) {
  return request({ url: '/kb/system/enterprise', method: 'put', data })
}
