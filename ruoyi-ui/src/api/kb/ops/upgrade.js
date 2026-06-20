import request from '@/utils/request'

export function listUpgradeRecords(query) {
  return request({ url: '/kb/ops/upgrade/list', method: 'get', params: query })
}

export function uploadUpgradePackage(data) {
  return request({ url: '/kb/ops/upgrade/upload', method: 'post', data, headers: { 'Content-Type': 'multipart/form-data' } })
}

export function checkUpgradePackage(data) {
  return request({ url: '/kb/ops/upgrade/check', method: 'post', data, headers: { 'Content-Type': 'multipart/form-data' } })
}

export function executeUpgrade(id) {
  return request({ url: '/kb/ops/upgrade/execute/' + id, method: 'post' })
}

export function rollbackUpgrade(id) {
  return request({ url: '/kb/ops/upgrade/rollback/' + id, method: 'post' })
}

export function triggerBackup(data) {
  return request({ url: '/kb/ops/backup/trigger', method: 'post', data })
}

export function restoreBackup(id) {
  return request({ url: '/kb/ops/backup/restore/' + id, method: 'post' })
}
