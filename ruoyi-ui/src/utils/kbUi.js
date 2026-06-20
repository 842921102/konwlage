export function kbCardTone(index) {
  return ['blue', 'indigo', 'violet', 'teal', 'amber', 'rose'][index % 6]
}

export function kbSummarize(text, max = 80) {
  if (!text) return ''
  const value = String(text).replace(/\s+/g, ' ').trim()
  return value.length > max ? `${value.slice(0, max)}…` : value
}

export function kbDocIcon(docType) {
  const type = String(docType || '').toLowerCase()
  if (type.includes('pdf')) return 'el-icon-document'
  if (type.includes('doc')) return 'el-icon-tickets'
  if (type.includes('md') || type.includes('txt')) return 'el-icon-notebook-2'
  return 'el-icon-document'
}

/** 文档是否已同步到 AI 引擎（兼容 aiIndexed / difyDocumentId） */
export function docAiIndexed(doc) {
  if (!doc) return false
  if (doc.aiIndexed === true) return true
  return !!doc.difyDocumentId
}

/** 文档索引统计（兼容 indexStats / dify） */
export function docIndexStats(viewData) {
  if (!viewData) return null
  return viewData.indexStats || viewData.dify || null
}

export function docEngineError(viewData) {
  if (!viewData) return null
  return viewData.engineError || viewData.difyError || null
}

/** 将 ID 规范为字符串，避免雪花 ID 在 JS 中精度丢失 */
export function kbId(value) {
  if (value == null || value === '') return value
  return String(value)
}
