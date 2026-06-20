import request from '@/utils/request'
export function listcategory(query) { return request({ url: '/kb/space/category/list', method: 'get', params: query }) }
export function getcategory(id) { return request({ url: '/kb/space/category/' + id, method: 'get' }) }
export function addcategory(data) { return request({ url: '/kb/space/category', method: 'post', data }) }
export function updatecategory(data) { return request({ url: '/kb/space/category', method: 'put', data }) }
export function delcategory(id) { return request({ url: '/kb/space/category/' + id, method: 'delete' }) }
