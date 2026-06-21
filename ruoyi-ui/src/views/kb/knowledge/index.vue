<template>
  <kb-module-hub
    class="kb-knowledge-hub"
    title="知识库"
    subtitle="集中管理企业知识空间、文档资产、审核发布与 FAQ 标签体系，让 AI 问答有据可依。"
    badge="Knowledge Center"
    :stats="visibleStats"
    :modules="visibleModules"
    modules-title="管理入口"
    modules-desc="按业务场景进入对应管理模块"
    recent-title="待审核文档"
    recent-desc="优先处理待发布内容，确保知识及时上线"
    :recent-link="recentAuditLink"
    :recent-loading="recentLoading"
    :recent-empty="!recentDocs.length"
  >
    <template #heroActions>
      <el-button round icon="el-icon-chat-dot-round" @click="$router.push('/kb/chat')">去 AI 问答</el-button>
    </template>

    <template #recent>
      <ul v-if="recentDocs.length" class="kb-recent-list">
        <router-link
          v-for="doc in recentDocs"
          :key="doc.id"
          :to="'/kb/knowledge/audit'"
          tag="li"
          class="kb-recent-item"
        >
          <div class="kb-recent-item__main">
            <p class="kb-recent-item__title">{{ doc.docName }}</p>
            <p class="kb-recent-item__meta">空间 #{{ doc.spaceId }} · {{ doc.docType || '文档' }} · {{ formatTime(doc.createTime) }}</p>
          </div>
          <span class="kb-recent-item__badge kb-recent-item__badge--warning">待审核</span>
        </router-link>
      </ul>
      <div v-else-if="!recentLoading" class="kb-module-hub__empty">暂无待审核文档，知识库内容已同步</div>
    </template>
  </kb-module-hub>
</template>

<script>
import KbModuleHub from '@/components/KbModuleHub'
import { listspace } from '@/api/kb/space/space'
import { listdocument } from '@/api/kb/document/document'
import { listfaq } from '@/api/kb/space/faq'
import { listdocumentTag } from '@/api/kb/document/tag'
import { mapGetters } from 'vuex'
import { collectAccessiblePaths } from '@/utils/kbPortalNav'
import { checkPermi } from '@/utils/permission'

export default {
  name: 'KbKnowledgeHub',
  components: { KbModuleHub },
  data() {
    return {
      stats: [
        { label: '知识空间', value: '—', icon: 'el-icon-folder-opened', tone: 'blue', path: '/kb/knowledge/space' },
        { label: '文档总数', value: '—', icon: 'el-icon-document', tone: 'indigo', path: '/kb/knowledge/document' },
        { label: '待审核', value: '—', icon: 'el-icon-s-check', tone: 'amber', path: '/kb/knowledge/audit' },
        { label: 'FAQ 条目', value: '—', icon: 'el-icon-question', tone: 'green', path: '/kb/knowledge/faq' }
      ],
      modules: [
        { title: '知识空间', path: '/kb/knowledge/space', desc: '创建分区、配置权限与 AI 同步策略', icon: 'el-icon-folder-opened', tone: 'blue' },
        { title: '文档管理', path: '/kb/knowledge/document', desc: '上传、检索、发布与维护企业文档', icon: 'el-icon-document', tone: 'indigo' },
        { title: '文档审核', path: '/kb/knowledge/audit', desc: '处理待审核文档，控制知识上线质量', icon: 'el-icon-s-check', tone: 'amber' },
        { title: 'FAQ 管理', path: '/kb/knowledge/faq', desc: '维护高频问答，提升 AI 命中准确率', icon: 'el-icon-question', tone: 'green' },
        { title: '标签分类', path: '/kb/knowledge/tag', desc: '统一标签体系，便于检索与归档', icon: 'el-icon-collection-tag', tone: 'violet' },
        { title: '过期文档', path: '/kb/knowledge/expired', desc: '查看并处理已过期的知识文档', icon: 'el-icon-time', tone: 'rose' },
        { title: '回收站', path: '/kb/knowledge/recycle', desc: '恢复或彻底删除已移除文档', icon: 'el-icon-delete', tone: 'slate' },
        { title: '解析任务', path: '/kb/knowledge/parseTask', desc: '跟踪文档解析与向量化进度', icon: 'el-icon-loading', tone: 'cyan' },
        { title: '发布记录', path: '/kb/knowledge/publishRecord', desc: '文档发布与审核历史记录', icon: 'el-icon-upload2', tone: 'teal' }
      ],
      recentDocs: [],
      recentLoading: true
    }
  },
  computed: {
    ...mapGetters(['permission_routes']),
    accessibleKnowledgePaths() {
      return collectAccessiblePaths(this.permission_routes).filter(path => path.startsWith('/kb/knowledge/') && path !== '/kb/knowledge/index')
    },
    visibleModules() {
      return this.modules.filter(item => this.accessibleKnowledgePaths.includes(item.path))
    },
    visibleStats() {
      return this.stats.filter(item => !item.path || this.accessibleKnowledgePaths.includes(item.path))
    },
    recentAuditLink() {
      if (!this.accessibleKnowledgePaths.includes('/kb/knowledge/audit')) {
        return null
      }
      return { path: '/kb/knowledge/audit', label: '进入审核' }
    }
  },
  created() {
    this.loadOverview()
  },
  methods: {
    loadOverview() {
      const countReq = (perm, api, params = {}) => {
        if (!checkPermi(perm)) {
          return Promise.resolve(0)
        }
        return api({ pageNum: 1, pageSize: 1, ...params }).then(res => res.total || 0).catch(() => 0)
      }
      const pendingDocsReq = checkPermi(['kb:document:list'])
        ? listdocument({ pageNum: 1, pageSize: 5, publishStatus: 'pending' }).then(res => res.rows || []).catch(() => [])
        : Promise.resolve([])
      Promise.all([
        countReq(['kb:space:list'], listspace),
        countReq(['kb:document:list'], listdocument),
        countReq(['kb:document:list'], listdocument, { publishStatus: 'pending' }),
        countReq(['kb:faq:list'], listfaq),
        countReq(['kb:documentTag:list'], listdocumentTag),
        pendingDocsReq
      ]).then(([spaceTotal, docTotal, pendingTotal, faqTotal, tagTotal, pendingDocs]) => {
        this.stats[0].value = spaceTotal
        this.stats[1].value = docTotal
        this.stats[2].value = pendingTotal
        this.stats[3].value = faqTotal
        this.recentDocs = pendingDocs
        this.recentLoading = false
        const tagModule = this.modules.find(m => m.title === '标签分类')
        if (tagModule && tagTotal > 0) {
          tagModule.desc = `已维护 ${tagTotal} 个标签分类，便于检索与归档`
        }
      })
    },
    formatTime(value) {
      return value ? this.parseTime(value, '{y}-{m}-{d} {h}:{i}') : '—'
    }
  }
}
</script>
