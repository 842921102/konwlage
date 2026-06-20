import request from '@/utils/request'
export function listchatMessage(query) { return request({ url: '/kb/qa/message/list', method: 'get', params: query }) }
export function getchatMessage(id) { return request({ url: '/kb/qa/message/' + id, method: 'get' }) }
export function addchatMessage(data) { return request({ url: '/kb/qa/message', method: 'post', data }) }
export function updatechatMessage(data) { return request({ url: '/kb/qa/message', method: 'put', data }) }
export function delchatMessage(id) { return request({ url: '/kb/qa/message/' + id, method: 'delete' }) }
