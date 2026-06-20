import request from '@/utils/request'
export function listlicense(query) { return request({ url: '/kb/license/info/list', method: 'get', params: query }) }
export function getlicense(id) { return request({ url: '/kb/license/info/' + id, method: 'get' }) }
export function addlicense(data) { return request({ url: '/kb/license/info', method: 'post', data }) }
export function updatelicense(data) { return request({ url: '/kb/license/info', method: 'put', data }) }
export function dellicense(id) { return request({ url: '/kb/license/info/' + id, method: 'delete' }) }
