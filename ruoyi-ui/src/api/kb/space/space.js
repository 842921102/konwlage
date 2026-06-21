import request from '@/utils/request'
export function listspace(query) { return request({ url: '/kb/space/space/list', method: 'get', params: query }) }
export function listUploadableSpaces(query) { return request({ url: '/kb/space/space/uploadable', method: 'get', params: query }) }
export function getspace(id) { return request({ url: '/kb/space/space/' + id, method: 'get' }) }
export function addspace(data) { return request({ url: '/kb/space/space', method: 'post', data }) }
export function updatespace(data) { return request({ url: '/kb/space/space', method: 'put', data }) }
export function delspace(id) { return request({ url: '/kb/space/space/' + id, method: 'delete' }) }
