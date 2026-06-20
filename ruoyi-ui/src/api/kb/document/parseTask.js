import request from '@/utils/request'
export function listparseTask(query) { return request({ url: '/kb/document/parseTask/list', method: 'get', params: query }) }
export function getparseTask(id) { return request({ url: '/kb/document/parseTask/' + id, method: 'get' }) }
export function addparseTask(data) { return request({ url: '/kb/document/parseTask', method: 'post', data }) }
export function updateparseTask(data) { return request({ url: '/kb/document/parseTask', method: 'put', data }) }
export function delparseTask(id) { return request({ url: '/kb/document/parseTask/' + id, method: 'delete' }) }
