import request from '@/utils/request'

export function getVersionInfo() {
  return request({ url: '/kb/ops/version/info', method: 'get' })
}
