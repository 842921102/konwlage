import request from '@/utils/request'
export function listissue(query) { return request({ url: '/kb/feedback/issue/list', method: 'get', params: query }) }
export function getissue(id) { return request({ url: '/kb/feedback/issue/' + id, method: 'get' }) }
export function addissue(data) { return request({ url: '/kb/feedback/issue', method: 'post', data }) }
export function updateissue(data) { return request({ url: '/kb/feedback/issue', method: 'put', data }) }
export function delissue(id) { return request({ url: '/kb/feedback/issue/' + id, method: 'delete' }) }
