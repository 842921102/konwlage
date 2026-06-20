import request from '@/utils/request'
export function listchatReference(query) { return request({ url: '/kb/qa/reference/list', method: 'get', params: query }) }
export function getchatReference(id) { return request({ url: '/kb/qa/reference/' + id, method: 'get' }) }
export function addchatReference(data) { return request({ url: '/kb/qa/reference', method: 'post', data }) }
export function updatechatReference(data) { return request({ url: '/kb/qa/reference', method: 'put', data }) }
export function delchatReference(id) { return request({ url: '/kb/qa/reference/' + id, method: 'delete' }) }
