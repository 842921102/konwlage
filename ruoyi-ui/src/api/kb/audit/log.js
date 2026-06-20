import request from '@/utils/request'
export function listauditLog(query) { return request({ url: '/kb/audit/log/list', method: 'get', params: query }) }
export function getauditLog(id) { return request({ url: '/kb/audit/log/' + id, method: 'get' }) }
export function addauditLog(data) { return request({ url: '/kb/audit/log', method: 'post', data }) }
export function updateauditLog(data) { return request({ url: '/kb/audit/log', method: 'put', data }) }
export function delauditLog(id) { return request({ url: '/kb/audit/log/' + id, method: 'delete' }) }
