import request from '@/utils/request'
import { kbId } from '@/utils/kbUi'

export function syncSpaceDify(id) {
  return request({ url: '/kb/space/space/sync-dify/' + kbId(id), method: 'post' })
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
  return request({ url: '/kb/document/' + kbId(id) + '/parse-status', method: 'get' })
}

export function resyncDocument(id) {
  return request({ url: '/kb/document/' + kbId(id) + '/resync', method: 'post', timeout: 120000 })
}

export function publishDocument(id) {
  return request({ url: '/kb/document/' + kbId(id) + '/publish', method: 'post' })
}

export function disableDocument(id) {
  return request({ url: '/kb/document/' + kbId(id) + '/disable', method: 'post' })
}

export function getDocumentView(id) {
  return request({ url: '/kb/document/document/' + kbId(id) + '/view', method: 'get' })
}

export function listDocumentSegments(id, params) {
  return request({ url: '/kb/document/document/' + kbId(id) + '/segments', method: 'get', params })
}

export function updateDocumentSegment(documentId, segmentId, data) {
  return request({ url: '/kb/document/document/' + kbId(documentId) + '/segments/' + segmentId, method: 'post', data })
}
