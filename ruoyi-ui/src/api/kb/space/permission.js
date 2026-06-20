import request from '@/utils/request'
export function listspacePermission(query) { return request({ url: '/kb/space/permission/list', method: 'get', params: query }) }
export function getspacePermission(id) { return request({ url: '/kb/space/permission/' + id, method: 'get' }) }
export function addspacePermission(data) { return request({ url: '/kb/space/permission', method: 'post', data }) }
export function updatespacePermission(data) { return request({ url: '/kb/space/permission', method: 'put', data }) }
export function delspacePermission(id) { return request({ url: '/kb/space/permission/' + id, method: 'delete' }) }
