import request from '@/utils/request'
export function listdocument(query) { return request({ url: '/kb/document/document/list', method: 'get', params: query }) }
export function getdocument(id) { return request({ url: '/kb/document/document/' + id, method: 'get' }) }
export function adddocument(data) { return request({ url: '/kb/document/document', method: 'post', data }) }
export function updatedocument(data) { return request({ url: '/kb/document/document', method: 'put', data }) }
export function deldocument(id) { return request({ url: '/kb/document/document/' + id, method: 'delete' }) }
