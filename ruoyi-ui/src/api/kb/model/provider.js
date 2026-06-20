import request from '@/utils/request'
export function listmodelProvider(query) { return request({ url: '/kb/model/provider/list', method: 'get', params: query }) }
export function getmodelProvider(id) { return request({ url: '/kb/model/provider/' + id, method: 'get' }) }
export function addmodelProvider(data) { return request({ url: '/kb/model/provider', method: 'post', data }) }
export function updatemodelProvider(data) { return request({ url: '/kb/model/provider', method: 'put', data }) }
export function delmodelProvider(id) { return request({ url: '/kb/model/provider/' + id, method: 'delete' }) }
