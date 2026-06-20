import request from '@/utils/request'
export function listdifyConfig(query) { return request({ url: '/kb/model/dify/list', method: 'get', params: query }) }
export function getdifyConfig(id) { return request({ url: '/kb/model/dify/' + id, method: 'get' }) }
export function adddifyConfig(data) { return request({ url: '/kb/model/dify', method: 'post', data }) }
export function updatedifyConfig(data) { return request({ url: '/kb/model/dify', method: 'put', data }) }
export function deldifyConfig(id) { return request({ url: '/kb/model/dify/' + id, method: 'delete' }) }
