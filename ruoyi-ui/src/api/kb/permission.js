import request from '@/utils/request'

export function getSpacePermissionList(spaceId) {
  return request({ url: '/kb/space/' + spaceId + '/permissions', method: 'get' })
}

export function saveSpacePermissions(spaceId, data) {
  return request({ url: '/kb/space/' + spaceId + '/permissions', method: 'post', data })
}

export function deleteSpacePermission(spaceId, id) {
  return request({ url: '/kb/space/' + spaceId + '/permissions/' + id, method: 'delete' })
}

export function getDocumentPermissionList(documentId) {
  return request({ url: '/kb/document/' + documentId + '/permissions', method: 'get' })
}

export function saveDocumentPermissions(documentId, data) {
  return request({ url: '/kb/document/' + documentId + '/permissions', method: 'post', data })
}

export function deleteDocumentPermission(documentId, id) {
  return request({ url: '/kb/document/' + documentId + '/permissions/' + id, method: 'delete' })
}

export function checkSpacePermission(spaceId) {
  return request({ url: '/kb/permission/space/' + spaceId, method: 'get' })
}

export function checkDocumentPermission(documentId) {
  return request({ url: '/kb/permission/document/' + documentId, method: 'get' })
}
