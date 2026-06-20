const DECOR_SYMBOLS = /[《》「」『』【】[\]<>{}|~`^#*]/g
const FILE_EXT = /\.(docx?|pdf|pptx?|xlsx?|txt|md|html?)$/i
const EDGE_PUNCT = /^[\s:：,，;；.。·]+|[\s:：,，;；.。·]+$/g
const HORIZONTAL_RULE = /^[-*_]{3,}\s*$/gm
const BLOCKQUOTE = /^>\s?/gm

function collapseSpaces(text) {
  return String(text).replace(/\s+/g, ' ').trim()
}

export function cleanQuestionText(text) {
  if (!text) return ''
  return collapseSpaces(
    String(text)
      .replace(DECOR_SYMBOLS, '')
      .replace(FILE_EXT, '')
      .replace(EDGE_PUNCT, '')
  )
}

export function formatAiAnswer(text) {
  if (!text) return ''
  let value = String(text)
    .replace(/\r\n/g, '\n')
    .replace(/\r/g, '\n')
    .replace(/^#{1,6}\s+/gm, '')
    .replace(/\*\*(.*?)\*\*/g, '$1')
    .replace(/__(.*?)__/g, '$1')
    .replace(/\*(.*?)\*/g, '$1')
    .replace(/`([^`]+)`/g, '$1')
    .replace(/\[([^\]]+)\]\([^)]+\)/g, '$1')
    .replace(/^[\-*+]\s+/gm, '')
    .replace(/^\d+\.\s+/gm, '')
    .replace(HORIZONTAL_RULE, '')
    .replace(BLOCKQUOTE, '')
    .replace(DECOR_SYMBOLS, '')
    .replace(/\n{3,}/g, '\n\n')
    .trim()

  value = value
    .split('\n')
    .map(line => line.trim())
    .filter(Boolean)
    .join('\n')

  return value
}

export function formatAnswerParagraphs(text) {
  const cleaned = formatAiAnswer(text)
  if (!cleaned) return []
  return cleaned.split(/\n+/).map(p => p.trim()).filter(Boolean)
}

export function sourceTypeLabel(sourceType) {
  const map = {
    faq: 'FAQ',
    hot: '热门',
    personal: '历史',
    quality: '好评',
    document: '文档',
    default: '推荐'
  }
  return map[sourceType] || '推荐'
}
