import request from '@/utils/request'



export function kbSearch(params) {

  return request({ url: '/kb/search', method: 'get', params })

}



export function submitSearchSuggestion(data) {

  return request({ url: '/kb/portal/search/suggest', method: 'post', data })

}



export function sendChat(data) {

  return request({ url: '/kb/chat/send', method: 'post', data, timeout: 120000 })

}



export function listChatSpaces() {

  return request({ url: '/kb/chat/spaces', method: 'get' })

}



export function listChatSessions() {

  return request({ url: '/kb/chat/sessions', method: 'get' })

}



export function getChatSession(sessionId) {

  return request({ url: '/kb/chat/session/' + sessionId, method: 'get' })

}



export function getChatReferences(messageId) {

  return request({ url: '/kb/chat/references/' + messageId, method: 'get' })

}



export function getReferenceDetail(referenceId) {

  return request({ url: '/kb/chat/reference/' + referenceId, method: 'get' })

}



export function viewChatDocument(id) {

  return request({ url: '/kb/chat/document/' + id + '/view', method: 'get' })

}



export function submitChatFeedback(data) {

  return request({ url: '/kb/feedback/fromChat', method: 'post', data })

}



export function getChatStatus() {

  return request({ url: '/kb/chat/status', method: 'get' })

}



export function listChatSuggestions(params) {

  return request({ url: '/kb/chat/suggestions', method: 'get', params })

}



export function createChatSession(data) {

  return request({ url: '/kb/chat/session', method: 'post', data })

}



export function deleteChatSession(sessionId) {

  return request({ url: '/kb/chat/session/' + sessionId, method: 'delete' })

}



export function getAnalysisOverview() {

  return request({ url: '/kb/analysis/overview', method: 'get' })

}



export function getHotQuestions() {

  return request({ url: '/kb/analysis/hot-questions', method: 'get' })

}



export function getKnowledgeGaps() {

  return request({ url: '/kb/analysis/knowledge-gaps', method: 'get' })

}



export function getHotDocuments() {

  return request({ url: '/kb/analysis/hot-documents', method: 'get' })

}



export function getSpaceUsage() {

  return request({ url: '/kb/analysis/space-usage', method: 'get' })

}



export function listFeedback(params) {

  return request({ url: '/kb/feedback/list', method: 'get', params })

}



export function listMyFeedback(params) {

  return request({ url: '/kb/feedback/my', method: 'get', params })

}



export function handleFeedback(data) {

  return request({ url: '/kb/feedback/handle', method: 'post', data })

}



export function getFeedbackDetail(id) {

  return request({ url: '/kb/feedback/' + id, method: 'get' })

}



export function updateFeedback(data) {

  return request({ url: '/kb/feedback', method: 'put', data })

}



export function getSpacePermissions(spaceId) {

  return request({ url: '/kb/portal/space/' + spaceId + '/permissions', method: 'get' })

}

