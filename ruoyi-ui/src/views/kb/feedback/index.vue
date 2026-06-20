<template>
  <kb-module-hub
    class="kb-feedback-hub"
    title="问题反馈"
    subtitle="统一处理员工反馈、AI 未命中问题与资料过期建议，形成知识补全闭环。"
    badge="Feedback Desk"
    theme="amber"
    :stats="stats"
    :modules="modules"
    modules-title="快捷入口"
    modules-desc="按处理状态进入对应工单列表"
    recent-title="最近反馈"
    recent-desc="优先关注最新提交的问题"
    :recent-link="{ path: '/kb/feedback/issue', label: '全部反馈' }"
    :recent-loading="recentLoading"
    :recent-empty="!recentIssues.length"
  >
    <section class="kb-feedback-flow">
      <template v-for="(step, index) in flowSteps">
        <router-link :key="step.status" :to="step.path" class="kb-feedback-flow__step">
          <strong>{{ step.value }}</strong>
          <span>{{ step.label }}</span>
        </router-link>
        <span v-if="index < flowSteps.length - 1" :key="'arrow-' + step.status" class="kb-feedback-flow__arrow">
          <i class="el-icon-arrow-right" />
        </span>
      </template>
    </section>

    <template #recent>
      <ul v-if="recentIssues.length" class="kb-recent-list">
        <router-link
          v-for="item in recentIssues"
          :key="item.id"
          :to="issueLink(item.status)"
          tag="li"
          class="kb-recent-item"
        >
          <div class="kb-recent-item__main">
            <p class="kb-recent-item__title">{{ displayIssueTitle(item.issueTitle) }}</p>
            <p class="kb-recent-item__meta">{{ sourceLabel(item.sourceType) }} · {{ formatTime(item.updateTime || item.createTime) }}</p>
          </div>
          <span class="kb-recent-item__badge" :class="'kb-recent-item__badge--' + (item.status || 'pending')">
            {{ statusLabel(item.status) }}
          </span>
        </router-link>
      </ul>
      <div v-else-if="!recentLoading" class="kb-module-hub__empty">暂无反馈记录</div>
    </template>
  </kb-module-hub>
</template>

<script>
import { displayIssueTitle, issueSourceLabel } from '@/utils/kbText'
import KbModuleHub from '@/components/KbModuleHub'
import { listFeedback } from '@/api/kb/mvp'

const STATUS_META = {
  pending: { label: '待处理', path: '/kb/feedback/pendingIssue' },
  processing: { label: '处理中', path: '/kb/feedback/processing' },
  resolved: { label: '已解决', path: '/kb/feedback/resolved' },
  closed: { label: '已关闭', path: '/kb/feedback/closed' }
}

const SOURCE_LABELS = {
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

export default {
  name: 'KbFeedbackHub',
  components: { KbModuleHub },
  data() {
    return {
      stats: [
        { label: '全部反馈', value: '—', icon: 'el-icon-tickets', tone: 'slate', path: '/kb/feedback/issue' },
        { label: '待处理', value: '—', icon: 'el-icon-time', tone: 'blue', path: '/kb/feedback/pendingIssue' },
        { label: '处理中', value: '—', icon: 'el-icon-loading', tone: 'amber', path: '/kb/feedback/processing' },
        { label: '已解决', value: '—', icon: 'el-icon-circle-check', tone: 'green', path: '/kb/feedback/resolved' }
      ],
      modules: [
        { title: '反馈列表', path: '/kb/feedback/issue', desc: '查看全部反馈记录与处理历史', icon: 'el-icon-tickets', tone: 'blue' },
        { title: '待处理', path: '/kb/feedback/pendingIssue', desc: '新提交、尚未分派的反馈工单', icon: 'el-icon-time', tone: 'amber' },
        { title: '处理中', path: '/kb/feedback/processing', desc: '正在跟进与补充知识的开放问题', icon: 'el-icon-loading', tone: 'indigo' },
        { title: '已解决', path: '/kb/feedback/resolved', desc: '已完成处理并沉淀结果的反馈', icon: 'el-icon-circle-check', tone: 'green' },
        { title: '已关闭', path: '/kb/feedback/closed', desc: '无需继续跟进或已归档的反馈', icon: 'el-icon-circle-close', tone: 'slate' }
      ],
      flowSteps: [],
      recentIssues: [],
      recentLoading: true
    }
  },
  created() {
    this.loadOverview()
  },
  methods: {
    loadOverview() {
      const countByStatus = (status) => {
        const params = { pageNum: 1, pageSize: 1 }
        if (status) params.status = status
        return listFeedback(params).then(res => res.total || 0).catch(() => 0)
      }
      Promise.all([
        countByStatus(undefined),
        countByStatus('pending'),
        countByStatus('processing'),
        countByStatus('resolved'),
        countByStatus('closed'),
        listFeedback({ pageNum: 1, pageSize: 6 }).then(res => res.rows || []).catch(() => [])
      ]).then(([total, pending, processing, resolved, closed, recentIssues]) => {
        this.stats[0].value = total
        this.stats[1].value = pending
        this.stats[2].value = processing
        this.stats[3].value = resolved
        this.flowSteps = [
          { status: 'pending', label: '待处理', value: pending, path: '/kb/feedback/pendingIssue' },
          { status: 'processing', label: '处理中', value: processing, path: '/kb/feedback/processing' },
          { status: 'resolved', label: '已解决', value: resolved, path: '/kb/feedback/resolved' },
          { status: 'closed', label: '已关闭', value: closed, path: '/kb/feedback/closed' }
        ]
        this.recentIssues = recentIssues
        this.recentLoading = false
      })
    },
    issueLink(status) {
      return (STATUS_META[status] && STATUS_META[status].path) || '/kb/feedback/issue'
    },
    statusLabel(status) {
      return (STATUS_META[status] && STATUS_META[status].label) || status || '待处理'
    },
    sourceLabel(sourceType) {
      return SOURCE_LABELS[sourceType] || issueSourceLabel(sourceType)
    },
    displayIssueTitle(title) {
      return displayIssueTitle(title)
    },
    formatTime(value) {
      return value ? this.parseTime(value, '{y}-{m}-{d} {h}:{i}') : '—'
    }
  }
}
</script>
