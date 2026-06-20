import request from '@/utils/request'

function toPayload(data) {
  if (!data) return data
  const payload = { ...data }
  if (payload.serviceAddress != null && payload.difyBaseUrl == null) {
    payload.difyBaseUrl = payload.serviceAddress
  }
  if (payload.chatApiKey != null && payload.apiKey == null) {
    payload.apiKey = payload.chatApiKey
  }
  delete payload.serviceAddress
  delete payload.chatApiKey
  delete payload.chatApiKeyConfigured
  delete payload.datasetApiKeyConfigured
  delete payload.apiKeyConfigured
  delete payload.ready
  return payload
}

export function listAiEngineConfig(query) {
  return request({ url: '/kb/ai-engine/config/list', method: 'get', params: query })
}

export function getAiEngineConfig(id) {
  return request({ url: '/kb/ai-engine/config/' + id, method: 'get' })
}

export function addAiEngineConfig(data) {
  return request({ url: '/kb/ai-engine/config', method: 'post', data: toPayload(data) })
}

export function updateAiEngineConfig(data) {
  return request({ url: '/kb/ai-engine/config', method: 'put', data: toPayload(data) })
}

export function delAiEngineConfig(id) {
  return request({ url: '/kb/ai-engine/config/' + id, method: 'delete' })
}

export function testAiEngineConnection(id) {
  return request({ url: '/kb/ai-engine/config/test/' + id, method: 'post' })
}

export function enableAiEngineConfig(id) {
  return request({ url: '/kb/ai-engine/config/enable/' + id, method: 'put' })
}

export function getActiveAiEngineConfig() {
  return request({ url: '/kb/ai-engine/config/active', method: 'get' })
}

// 兼容旧引用
export const listDifyConfig = listAiEngineConfig
export const getDifyConfig = getAiEngineConfig
export const addDifyConfig = addAiEngineConfig
export const updateDifyConfig = updateAiEngineConfig
export const delDifyConfig = delAiEngineConfig
export const testDifyConnection = testAiEngineConnection
export const enableDifyConfig = enableAiEngineConfig
export const getActiveDifyConfig = getActiveAiEngineConfig
