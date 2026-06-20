import request from '@/utils/request'

export function syncSpaceDify(id) {
  return request({ url: '/kb/space/space/sync-dify/' + id, method: 'post' })
}

export function uploadDocument(data) {
  return request({
    url: '/kb/document/upload',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 120000
  })
}

export function refreshParseStatus(id) {
  return request({ url: '/kb/document/' + id + '/parse-status', method: 'get' })
}

export function resyncDocument(id) {
  return request({ url: '/kb/document/' + id + '/resync', method: 'post', timeout: 120000 })
}

export function publishDocument(id) {
  return request({ url: '/kb/document/' + id + '/publish', method: 'post' })
}

export function disableDocument(id) {
  return request({ url: '/kb/document/' + id + '/disable', method: 'post' })
}
