import request from '@/utils/request'
export function listdocumentTag(query) { return request({ url: '/kb/document/tag/list', method: 'get', params: query }) }
export function getdocumentTag(id) { return request({ url: '/kb/document/tag/' + id, method: 'get' }) }
export function adddocumentTag(data) { return request({ url: '/kb/document/tag', method: 'post', data }) }
export function updatedocumentTag(data) { return request({ url: '/kb/document/tag', method: 'put', data }) }
export function deldocumentTag(id) { return request({ url: '/kb/document/tag/' + id, method: 'delete' }) }
