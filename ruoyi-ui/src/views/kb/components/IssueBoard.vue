<template>
  <div class="kb-list-page kb-feedback-board">
    <header class="kb-list-page__hero">
      <div>
        <h1>{{ pageHeading }}</h1>
        <p>{{ pageDesc }}</p>
      </div>
      <el-button
        v-if="canHandle"
        type="primary"
        round
        icon="el-icon-edit"
        :disabled="!selectedId"
        @click="handleUpdate({ id: selectedId })"
      >
        处理选中
      </el-button>
    </header>

    <nav class="kb-feedback-status-nav">
      <router-link
        v-for="item in statusNav"
        :key="item.path"
        :to="item.path"
        class="kb-feedback-status-nav__item"
        :class="{ 'is-active': isActiveNav(item) }"
      >
        {{ item.label }}
        <span v-if="item.count != null" class="kb-feedback-status-nav__count">{{ item.count }}</span>
      </router-link>
    </nav>

    <section class="kb-list-page__stats">
      <div class="kb-list-page__stat">
        <span class="kb-list-page__stat-value">{{ total }}</span>
        <span class="kb-list-page__stat-label">{{ statsLabel }}</span>
      </div>
      <div v-if="defaultStatus === 'pending' || !defaultStatus" class="kb-list-page__stat kb-list-page__stat--amber">
        <span class="kb-list-page__stat-value">{{ statusCounts.pending }}</span>
        <span class="kb-list-page__stat-label">待处理</span>
      </div>
      <div v-if="defaultStatus === 'processing' || !defaultStatus" class="kb-list-page__stat kb-list-page__stat--violet">
        <span class="kb-list-page__stat-value">{{ statusCounts.processing }}</span>
        <span class="kb-list-page__stat-label">处理中</span>
      </div>
      <div v-if="defaultStatus === 'resolved' || !defaultStatus" class="kb-list-page__stat kb-list-page__stat--green">
        <span class="kb-list-page__stat-value">{{ statusCounts.resolved }}</span>
        <span class="kb-list-page__stat-label">已解决</span>
      </div>
    </section>

    <section class="kb-list-page__toolbar">
      <div class="kb-list-page__search">
        <i class="el-icon-search" />
        <input v-model="queryParams.issueTitle" type="text" placeholder="搜索问题标题…" @keydown.enter="handleQuery">
        <button v-if="queryParams.issueTitle" type="button" class="kb-list-page__search-clear" @click="clearSearch">
          <i class="el-icon-close" />
        </button>
      </div>
      <div class="kb-list-page__toolbar-actions">
        <el-button size="small" round @click="handleQuery">搜索</el-button>
        <el-button size="small" round @click="resetQuery">重置</el-button>
      </div>
    </section>

    <div v-loading="loading" class="kb-list-page__body">
      <div v-if="issueList.length" class="kb-list-grid">
        <article
          v-for="(item, index) in issueList"
          :key="item.id"
          class="kb-list-card kb-feedback-card"
          :class="['kb-list-card--' + cardTone(index), { 'is-selected': selectedId === item.id }]"
          @click="selectIssue(item)"
        >
          <div class="kb-list-card__head">
            <div class="kb-list-card__icon"><i :class="sourceIcon(item.sourceType)" /></div>
            <div class="kb-list-card__title-wrap">
              <h3 class="kb-list-card__title">{{ displayIssueTitle(item.issueTitle) }}</h3>
              <span class="kb-list-card__subtitle">{{ sourceLabel(item.sourceType) }}</span>
            </div>
            <el-tag size="mini" :type="statusTagType(item.status)">{{ statusLabel(item.status) }}</el-tag>
          </div>
          <p class="kb-list-card__desc">{{ summarize(item.issueContent) }}</p>
          <div class="kb-list-card__meta">
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">优先级</span>
              <span>{{ priorityLabel(item.priority) }}</span>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">更新时间</span>
              <span>{{ formatTime(item.updateTime || item.createTime) }}</span>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">编号</span>
              <span>#{{ item.id }}</span>
            </div>
          </div>
          <div class="kb-list-card__actions" @click.stop>
            <el-button v-if="canHandle" size="mini" round type="primary" plain @click="handleUpdate(item)">处理</el-button>
            <el-button size="mini" round @click="viewDetail(item)">详情</el-button>
          </div>
        </article>
      </div>
      <div v-else-if="!loading" class="kb-list-page__empty">
        <div class="kb-list-page__empty-icon"><i class="el-icon-chat-line-square" /></div>
        <h3>{{ emptyTitle }}</h3>
        <p>{{ emptyDesc }}</p>
      </div>
    </div>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog :title="title" :visible.sync="open" width="720px" append-to-body class="kb-feedback-dialog">
      <div v-if="form.id" class="kb-feedback-dialog__summary">
        <div class="kb-feedback-dialog__tags">
          <el-tag size="small" :type="statusTagType(form.status)">{{ statusLabel(form.status) }}</el-tag>
          <el-tag size="small" type="info">{{ sourceLabel(form.sourceType) }}</el-tag>
        </div>
        <h3>{{ displayIssueTitle(form.issueTitle) }}</h3>
        <p>{{ formatIssueContent(form.issueContent) }}</p>
      </div>
      <el-form ref="handleFormRef" :model="handleForm" label-width="96px" class="kb-feedback-dialog__form">
        <el-form-item label="处理动作">
          <el-select v-model="handleForm.handleType" placeholder="选择处理动作" style="width:100%">
            <el-option v-for="opt in handleOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="handleForm.handleType === 'assign'" label="负责人 ID">
          <el-input v-model="handleForm.ownerUserId" placeholder="负责人用户 ID" />
        </el-form-item>
        <el-form-item v-if="handleForm.handleType === 'link_doc'" label="关联文档 ID">
          <el-input v-model="handleForm.relatedDocumentId" placeholder="文档 ID" />
        </el-form-item>
        <el-form-item v-if="handleForm.handleType === 'create_faq'" label="FAQ 答案">
          <el-input v-model="handleForm.faqAnswer" type="textarea" :rows="3" placeholder="FAQ 答案内容" />
        </el-form-item>
        <el-form-item label="处理说明">
          <el-input v-model="handleForm.handleContent" type="textarea" :rows="3" placeholder="填写处理说明或处理结果" />
        </el-form-item>
      </el-form>
      <div v-if="handleRecords.length" class="kb-feedback-dialog__records">
        <h4>处理记录</h4>
        <el-timeline>
          <el-timeline-item v-for="r in handleRecords" :key="r.id" :timestamp="formatTime(r.createTime)">
            <strong>{{ r.handlerName || '系统' }}</strong>
            <span> · {{ handleTypeLabel(r.handleType) }}</span>
            <p v-if="r.handleContent">{{ r.handleContent }}</p>
          </el-timeline-item>
        </el-timeline>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button v-if="dialogMode === 'handle'" type="primary" @click="submitHandle">提交处理</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getFeedbackDetail, listFeedback, listMyFeedback, handleFeedback } from '@/api/kb/mvp'
import { kbCardTone, kbSummarize } from '@/utils/kbUi'
import { displayIssueTitle, issuePriorityLabel, issueSourceLabel, displayIssueContent as formatIssueContent } from '@/utils/kbText'
import { checkPermi } from '@/utils/permission'

const STATUS_NAV = [
  { status: '', label: '全部', path: '/kb/feedback/issue' },
  { status: 'pending', label: '待处理', path: '/kb/feedback/pendingIssue' },
  { status: 'processing', label: '处理中', path: '/kb/feedback/processing' },
  { status: 'resolved', label: '已解决', path: '/kb/feedback/resolved' },
  { status: 'closed', label: '已关闭', path: '/kb/feedback/closed' }
]

const PAGE_META = {
  '': { heading: '全部反馈', desc: '查看员工反馈、AI 未命中与资料过期建议的完整记录', emptyTitle: '暂无反馈', emptyDesc: '用户提交的问题将在这里汇总展示' },
  pending: { heading: '待处理', desc: '新提交、尚未分派的反馈，请尽快跟进处理', emptyTitle: '暂无待处理反馈', emptyDesc: '当前没有需要处理的反馈工单' },
  processing: { heading: '处理中', desc: '正在跟进与补充知识的开放问题', emptyTitle: '暂无处理中反馈', emptyDesc: '没有正在跟进的反馈工单' },
  resolved: { heading: '已解决', desc: '已完成处理并沉淀结果的反馈记录', emptyTitle: '暂无已解决反馈', emptyDesc: '还没有标记为已解决的反馈' },
  closed: { heading: '已关闭', desc: '无需继续跟进或已归档的反馈', emptyTitle: '暂无已关闭反馈', emptyDesc: '还没有归档关闭的反馈' }
}

const SOURCE_META = {
  feedback: { label: 'AI 问答反馈', icon: 'el-icon-chat-dot-round' },
  chat: { label: 'AI 问答反馈', icon: 'el-icon-chat-dot-round' },
  search_no_result: { label: '搜索无结果', icon: 'el-icon-search' },
  search: { label: '搜索无结果', icon: 'el-icon-search' },
  document: { label: '文档反馈', icon: 'el-icon-document' },
  user_submit: { label: '用户提交', icon: 'el-icon-edit-outline' },
  manual: { label: '用户提交', icon: 'el-icon-edit-outline' },
  admin_create: { label: '管理员录入', icon: 'el-icon-s-custom' },
  expire: { label: '资料过期', icon: 'el-icon-warning-outline' }
}

const HANDLE_TYPES = {
  assign: '分配负责人',
  process: '标记处理中',
  link_doc: '关联文档',
  create_faq: '创建 FAQ',
  resolve: '标记已解决',
  close: '关闭问题'
}

export default {
  name: 'KbIssueBoard',
  dicts: ['kb_issue_status', 'kb_issue_source_type'],
  props: {
    defaultStatus: { type: String, default: '' },
    pageTitle: { type: String, default: '' },
    mineOnly: { type: Boolean, default: false }
  },
  data() {
    return {
      loading: true,
      selectedId: null,
      total: 0,
      issueList: [],
      statusCounts: { pending: 0, processing: 0, resolved: 0, closed: 0 },
      title: '',
      open: false,
      dialogMode: 'handle',
      queryParams: { pageNum: 1, pageSize: 12, issueTitle: undefined, status: this.defaultStatus },
      form: {},
      handleForm: { handleType: 'process', handleContent: '', ownerUserId: '', relatedDocumentId: '', faqAnswer: '' },
      handleRecords: [],
      handleOptions: [
        { label: '标记处理中', value: 'process' },
        { label: '分配负责人', value: 'assign' },
        { label: '关联文档', value: 'link_doc' },
        { label: '创建 FAQ', value: 'create_faq' },
        { label: '标记已解决', value: 'resolve' },
        { label: '关闭问题', value: 'close' }
      ]
    }
  },
  computed: {
    pageMeta() {
      return PAGE_META[this.defaultStatus || ''] || PAGE_META['']
    },
    pageHeading() {
      return this.pageTitle || this.pageMeta.heading
    },
    pageDesc() {
      return this.pageMeta.desc
    },
    emptyTitle() {
      return this.pageMeta.emptyTitle
    },
    emptyDesc() {
      return this.pageMeta.emptyDesc
    },
    statsLabel() {
      return this.defaultStatus ? '当前列表' : '全部反馈'
    },
    canHandle() {
      return checkPermi(['kb:feedback:handle']) || checkPermi(['kb:issue:edit'])
    },
    statusNav() {
      return STATUS_NAV.map(item => ({
        ...item,
        count: item.status ? this.statusCounts[item.status] : null
      }))
    }
  },
  created() {
    this.queryParams.status = this.defaultStatus || undefined
    this.loadStatusCounts()
    this.getList()
  },
  methods: {
    cardTone(index) {
      return kbCardTone(index)
    },
    summarize(text) {
      return kbSummarize(formatIssueContent(text), 100) || '暂无详细描述'
    },
    formatTime(value) {
      return value ? this.parseTime(value, '{y}-{m}-{d} {h}:{i}') : '—'
    },
    sourceLabel(sourceType) {
      if (SOURCE_META[sourceType]) return SOURCE_META[sourceType].label
      const label = issueSourceLabel(sourceType)
      if (label !== sourceType) return label
      return this.selectDictLabel(this.dict.type.kb_issue_source_type, sourceType) || '其他来源'
    },
    sourceIcon(sourceType) {
      return (SOURCE_META[sourceType] && SOURCE_META[sourceType].icon) || 'el-icon-chat-line-square'
    },
    statusLabel(status) {
      return this.selectDictLabel(this.dict.type.kb_issue_status, status) || status || '待处理'
    },
    statusTagType(status) {
      return { pending: 'warning', processing: '', resolved: 'success', closed: 'info' }[status] || 'info'
    },
    priorityLabel(priority) {
      return issuePriorityLabel(priority)
    },
    displayIssueTitle(title) {
      return displayIssueTitle(title)
    },
    handleTypeLabel(type) {
      return HANDLE_TYPES[type] || type
    },
    isActiveNav(item) {
      if (item.status === '') return !this.defaultStatus
      return this.defaultStatus === item.status
    },
    loadStatusCounts() {
      if (this.mineOnly) return
      const count = (status) => listFeedback({ pageNum: 1, pageSize: 1, status: status || undefined })
        .then(res => res.total || 0)
        .catch(() => 0)
      Promise.all([
        count('pending'),
        count('processing'),
        count('resolved'),
        count('closed')
      ]).then(([pending, processing, resolved, closed]) => {
        this.statusCounts = { pending, processing, resolved, closed }
      })
    },
    getList() {
      this.loading = true
      const api = this.mineOnly ? listMyFeedback : listFeedback
      const params = { ...this.queryParams }
      if (!params.status) delete params.status
      api(params).then(res => {
        this.issueList = res.rows || []
        this.total = res.total || 0
        if (this.selectedId && !this.issueList.some(item => item.id === this.selectedId)) {
          this.selectedId = null
        }
        this.loading = false
      })
    },
    selectIssue(item) {
      this.selectedId = item.id
    },
    clearSearch() {
      this.queryParams.issueTitle = undefined
      this.handleQuery()
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams.issueTitle = undefined
      this.queryParams.status = this.defaultStatus || undefined
      this.handleQuery()
    },
    viewDetail(row) {
      getFeedbackDetail(row.id).then(res => {
        const data = res.data || {}
        this.form = data.issue || data
        this.handleRecords = data.handleRecords || []
        this.dialogMode = 'view'
        this.open = true
        this.title = '反馈详情'
      })
    },
    handleUpdate(row) {
      const id = row.id || this.selectedId
      if (!id) return
      getFeedbackDetail(id).then(res => {
        const data = res.data || {}
        this.form = data.issue || data
        this.handleRecords = data.handleRecords || []
        this.handleForm = { handleType: 'process', handleContent: '', ownerUserId: '', relatedDocumentId: '', faqAnswer: '' }
        this.dialogMode = 'handle'
        this.open = true
        this.title = '处理反馈'
      })
    },
    submitHandle() {
      handleFeedback({
        issueId: this.form.id,
        handleType: this.handleForm.handleType,
        handleContent: this.handleForm.handleContent,
        ownerUserId: this.handleForm.ownerUserId || undefined,
        relatedDocumentId: this.handleForm.relatedDocumentId || undefined,
        faqAnswer: this.handleForm.faqAnswer || undefined
      }).then(() => {
        this.$modal.msgSuccess('处理成功')
        this.open = false
        this.loadStatusCounts()
        this.getList()
      })
    },
    cancel() {
      this.open = false
    }
  }
}
</script>

<style lang="scss" scoped>
.kb-feedback-status-nav {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 18px;

  &__item {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 14px;
    border-radius: 999px;
    border: 1px solid #e5e7eb;
    background: #fff;
    color: #6b7280;
    font-size: 13px;
    text-decoration: none;
    transition: all 0.15s ease;

    &:hover {
      border-color: #fcd34d;
      color: #d97706;
    }

    &.is-active {
      background: #fffbeb;
      border-color: #fcd34d;
      color: #d97706;
      font-weight: 600;
    }
  }

  &__count {
    min-width: 18px;
    height: 18px;
    padding: 0 6px;
    border-radius: 999px;
    background: #fef3c7;
    color: #b45309;
    font-size: 11px;
    font-weight: 700;
    display: inline-flex;
    align-items: center;
    justify-content: center;
  }
}

.kb-feedback-card {
  cursor: pointer;

  &.is-selected {
    border-color: #fcd34d;
    box-shadow: 0 0 0 2px rgba(251, 191, 36, 0.15);
  }
}

.kb-feedback-dialog {
  &__summary {
    margin-bottom: 18px;
    padding: 16px;
    border-radius: 12px;
    background: #fafbfc;
    border: 1px solid #eef0f3;

    h3 {
      margin: 10px 0 8px;
      font-size: 16px;
      color: #111827;
    }

    p {
      margin: 0;
      font-size: 14px;
      line-height: 1.6;
      color: #6b7280;
      white-space: pre-wrap;
    }
  }

  &__tags {
    display: flex;
    gap: 8px;
  }

  &__records {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #eef0f3;

    h4 {
      margin: 0 0 12px;
      font-size: 14px;
      color: #374151;
    }

    p {
      margin: 4px 0 0;
      font-size: 13px;
      color: #6b7280;
    }
  }
}
</style>
