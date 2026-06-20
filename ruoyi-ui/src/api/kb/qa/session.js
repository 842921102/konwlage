import request from '@/utils/request'
export function listchatSession(query) { return request({ url: '/kb/qa/session/list', method: 'get', params: query }) }
export function getchatSession(id) { return request({ url: '/kb/qa/session/' + id, method: 'get' }) }
export function addchatSession(data) { return request({ url: '/kb/qa/session', method: 'post', data }) }
export function updatechatSession(data) { return request({ url: '/kb/qa/session', method: 'put', data }) }
export function delchatSession(id) { return request({ url: '/kb/qa/session/' + id, method: 'delete' }) }
