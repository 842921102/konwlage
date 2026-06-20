import request from '@/utils/request'

export function getHomeData() {
  return request({ url: '/kb/portal/home', method: 'get' })
}

export function listSuggestions(params) {
  return request({ url: '/kb/chat/suggestions', method: 'get', params })
}

export function listSpaces() {
  return request({ url: '/kb/portal/spaces', method: 'get' })
}

export function searchKnowledge(params) {
  return request({ url: '/kb/portal/search', method: 'get', params })
}

export function getStats() {
  return request({ url: '/kb/portal/stats', method: 'get' })
}

export function chat(data) {
  return request({ url: '/kb/portal/chat', method: 'post', data })
}

export function listChatSessions() {
  return request({ url: '/kb/portal/chat/sessions', method: 'get' })
}

export function getChatSession(sessionId) {
  return request({ url: '/kb/portal/chat/session/' + sessionId, method: 'get' })
}

export function listMyQuestions(params) {
  return request({ url: '/kb/portal/chat/myQuestions', method: 'get', params })
}

export function getChatReferences(messageId) {
  return request({ url: '/kb/portal/chat/references/' + messageId, method: 'get' })
}

export function getDocumentDetail(id) {
  return request({ url: '/kb/portal/document/' + id, method: 'get' })
}

export function submitFeedback(data) {
  return request({ url: '/kb/portal/feedback', method: 'post', data })
}

export function uploadDocument(data) {
  return request({
    url: '/kb/portal/document/upload',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function listPortalIssues(params) {
  return request({ url: '/kb/portal/issues', method: 'get', params })
}
