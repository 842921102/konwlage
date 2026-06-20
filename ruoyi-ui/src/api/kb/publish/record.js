import request from '@/utils/request'
export function listpublishRecord(query) { return request({ url: '/kb/publish/record/list', method: 'get', params: query }) }
export function getpublishRecord(id) { return request({ url: '/kb/publish/record/' + id, method: 'get' }) }
export function addpublishRecord(data) { return request({ url: '/kb/publish/record', method: 'post', data }) }
export function updatepublishRecord(data) { return request({ url: '/kb/publish/record', method: 'put', data }) }
export function delpublishRecord(id) { return request({ url: '/kb/publish/record/' + id, method: 'delete' }) }
