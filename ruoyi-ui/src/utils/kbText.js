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

export function feedbackTypeLabel(feedbackType) {
  const map = {
    useful: '有帮助',
    'not-solved': '没解决',
    wrong: '不准确',
    outdated: '资料过期',
    suggest: '建议补充'
  }
  return map[feedbackType] || feedbackType || '用户反馈'
}

export function issueSourceLabel(sourceType) {
  const map = {
    feedback: 'AI 问答反馈',
    chat: 'AI 问答反馈',
    search_no_result: '搜索无结果',
    search: '搜索无结果',
    document: '文档反馈',
    user_submit: '用户提交',
    manual: '用户提交',
    admin_create: '管理员录入',
    expire: '资料过期'
  }
  return map[sourceType] || sourceType || '其他来源'
}

export function issuePriorityLabel(priority) {
  const map = {
    high: '高',
    medium: '中',
    low: '低',
    normal: '普通'
  }
  return map[priority] || priority || '普通'
}

/** 将工单标题中的内部代码转为用户可读文案（兼容历史数据） */
export function displayIssueTitle(title) {
  if (!title) return '未命名反馈'
  const feedbackMatch = title.match(/^AI 问答反馈[:：](.+)$/)
  if (feedbackMatch) {
    return `AI 问答反馈：${feedbackTypeLabel(feedbackMatch[1].trim())}`
  }
  const searchMatch = title.match(/^search no result:\s*(.+)$/i)
  if (searchMatch) {
    return `搜索无结果：${searchMatch[1].trim()}`
  }
  return title
}

const ISSUE_CONTENT_KEY_LABELS = {
  keyword: '搜索关键词：',
  query: '搜索关键词：',
  question: '问题：',
  feedbackType: '反馈类型：',
  spaceId: '知识空间：',
  documentId: '文档编号：'
}

/** 将工单内容中的内部字段代码转为用户可读文案（兼容历史数据） */
export function displayIssueContent(content) {
  if (!content) return ''
  const trimmed = String(content).trim()
  const kvMatch = trimmed.match(/^([a-zA-Z_][\w-]*)=(.*)$/s)
  if (kvMatch) {
    const key = kvMatch[1]
    const value = kvMatch[2].trim()
    const label = ISSUE_CONTENT_KEY_LABELS[key]
    if (label) {
      const displayValue = key === 'feedbackType' ? feedbackTypeLabel(value) : value
      return label + displayValue
    }
    return value || trimmed
  }
  return trimmed
}
