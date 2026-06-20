import request from '@/utils/request'
export function listfaq(query) { return request({ url: '/kb/space/faq/list', method: 'get', params: query }) }
export function getfaq(id) { return request({ url: '/kb/space/faq/' + id, method: 'get' }) }
export function addfaq(data) { return request({ url: '/kb/space/faq', method: 'post', data }) }
export function updatefaq(data) { return request({ url: '/kb/space/faq', method: 'put', data }) }
export function delfaq(id) { return request({ url: '/kb/space/faq/' + id, method: 'delete' }) }
