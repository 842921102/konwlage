import request from '@/utils/request'
export function listmodelConfig(query) { return request({ url: '/kb/model/config/list', method: 'get', params: query }) }
export function getmodelConfig(id) { return request({ url: '/kb/model/config/' + id, method: 'get' }) }
export function addmodelConfig(data) { return request({ url: '/kb/model/config', method: 'post', data }) }
export function updatemodelConfig(data) { return request({ url: '/kb/model/config', method: 'put', data }) }
export function delmodelConfig(id) { return request({ url: '/kb/model/config/' + id, method: 'delete' }) }
