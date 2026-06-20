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
