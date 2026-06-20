import request from '@/utils/request'

export function getStorageConfig() {
  return request({ url: '/kb/system/storage/config', method: 'get' })
}

export function saveStorageConfig(data) {
  return request({ url: '/kb/system/storage/config', method: 'put', data })
}

export function testStorageConfig(data) {
  return request({ url: '/kb/system/storage/test', method: 'post', data })
}
