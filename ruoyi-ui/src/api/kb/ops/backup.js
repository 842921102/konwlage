import request from '@/utils/request'
export function listbackupRecord(query) { return request({ url: '/kb/ops/backup/list', method: 'get', params: query }) }
export function getbackupRecord(id) { return request({ url: '/kb/ops/backup/' + id, method: 'get' }) }
export function addbackupRecord(data) { return request({ url: '/kb/ops/backup', method: 'post', data }) }
export function updatebackupRecord(data) { return request({ url: '/kb/ops/backup', method: 'put', data }) }
export function delbackupRecord(id) { return request({ url: '/kb/ops/backup/' + id, method: 'delete' }) }
