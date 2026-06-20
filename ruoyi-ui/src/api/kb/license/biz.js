import request from '@/utils/request'

export function getLicenseCurrent() {
  return request({ url: '/kb/license/current', method: 'get' })
}

export function getMachineCode() {
  return request({ url: '/kb/license/machine-code', method: 'get' })
}

export function uploadLicense(data) {
  return request({ url: '/kb/license/upload', method: 'post', data })
}

export function uploadLicenseFile(data) {
  return request({ url: '/kb/license/upload-file', method: 'post', data, headers: { 'Content-Type': 'multipart/form-data' } })
}

export function verifyLicense(data) {
  return request({ url: '/kb/license/verify', method: 'post', data })
}

export function getLicenseStatus() {
  return request({ url: '/kb/license/status', method: 'get' })
}
