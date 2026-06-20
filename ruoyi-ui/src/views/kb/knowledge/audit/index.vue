<template>
  <div class="kb-list-page">
    <header class="kb-list-page__hero">
      <div>
        <h1>文档审核</h1>
        <p>审核待发布文档，确保知识内容准确、合规后再上线</p>
      </div>
      <el-button
        v-hasPermi="['kb:document:edit']"
        type="primary"
        round
        :disabled="!selectedIds.length"
        @click="batchApprove"
      >
        批量通过 ({{ selectedIds.length }})
      </el-button>
    </header>

    <section class="kb-list-page__stats">
      <div class="kb-list-page__stat kb-list-page__stat--amber">
        <span class="kb-list-page__stat-value">{{ total }}</span>
        <span class="kb-list-page__stat-label">待审核</span>
      </div>
      <div class="kb-list-page__stat">
        <span class="kb-list-page__stat-value">{{ selectedIds.length }}</span>
        <span class="kb-list-page__stat-label">已选择</span>
      </div>
    </section>

    <div v-loading="loading" class="kb-list-page__body">
      <div v-if="docList.length" class="kb-list-grid">
        <article
          v-for="(doc, index) in docList"
          :key="doc.id"
          class="kb-list-card"
          :class="'kb-list-card--' + cardTone(index)"
        >
          <div class="kb-list-card__head">
            <div class="kb-list-card__icon"><i class="el-icon-s-check" /></div>
            <div class="kb-list-card__title-wrap">
              <h3 class="kb-list-card__title">{{ doc.docName }}</h3>
              <span class="kb-list-card__subtitle">空间 #{{ doc.spaceId }} · {{ doc.docType || '文档' }}</span>
            </div>
            <el-checkbox :value="selectedIds.includes(doc.id)" @change="val => toggleSelect(doc.id, val)" />
          </div>
          <div class="kb-list-card__tags">
            <el-tag size="mini" type="warning">待审核</el-tag>
            <el-tag v-if="doc.parseStatus" size="mini" :type="parseTagType(doc.parseStatus)">{{ parseLabel(doc.parseStatus) }}</el-tag>
          </div>
          <div class="kb-list-card__meta">
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">上传时间</span>
              <span>{{ formatTime(doc.createTime) }}</span>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">上传人</span>
              <strong>{{ doc.uploadUserName || '—' }}</strong>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">编号</span>
              <span>#{{ doc.id }}</span>
            </div>
          </div>
          <div class="kb-list-card__actions">
            <el-button v-hasPermi="['kb:document:edit']" size="mini" round type="primary" @click="approve(doc)">通过</el-button>
            <el-button v-hasPermi="['kb:document:edit']" size="mini" round @click="reject(doc)">驳回</el-button>
          </div>
        </article>
      </div>
      <div v-else-if="!loading" class="kb-list-page__empty">
        <div class="kb-list-page__empty-icon"><i class="el-icon-circle-check" /></div>
        <h3>暂无待审核文档</h3>
        <p>所有文档均已处理，知识库内容保持同步</p>
      </div>
    </div>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
  </div>
</template>

<script>
import { listdocument, updatedocument } from '@/api/kb/document/document'
import { kbCardTone } from '@/utils/kbUi'

export default {
  name: 'KbKnowledgeAudit',
  data() {
    return {
      loading: true,
      docList: [],
      total: 0,
      selectedIds: [],
      queryParams: { pageNum: 1, pageSize: 12, publishStatus: 'pending' }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    cardTone(index) {
      return kbCardTone(index)
    },
    parseLabel(s) {
      return { pending: '待解析', parsing: '解析中', success: '解析成功', failed: '解析失败' }[s] || s || '—'
    },
    parseTagType(s) {
      return { pending: 'info', parsing: 'warning', success: 'success', failed: 'danger' }[s] || 'info'
    },
    formatTime(value) {
      return value ? this.parseTime(value, '{y}-{m}-{d} {h}:{i}') : '—'
    },
    getList() {
      this.loading = true
      listdocument(this.queryParams).then(res => {
        this.docList = res.rows || []
        this.total = res.total || 0
        this.selectedIds = this.selectedIds.filter(id => this.docList.some(d => d.id === id))
        this.loading = false
      })
    },
    toggleSelect(id, checked) {
      if (checked) {
        if (!this.selectedIds.includes(id)) this.selectedIds.push(id)
      } else {
        this.selectedIds = this.selectedIds.filter(item => item !== id)
      }
    },
    approve(row) {
      this.updateStatus(row.id, 'published', '审核通过，文档已发布到知识库')
    },
    reject(row) {
      this.$prompt('请输入驳回原因', '驳回文档', { confirmButtonText: '确定', cancelButtonText: '取消' }).then(({ value }) => {
        updatedocument({ id: row.id, publishStatus: 'draft', failReason: value, remark: value }).then(() => {
          this.$modal.msgSuccess('已驳回')
          this.getList()
        })
      }).catch(() => {})
    },
    batchApprove() {
      Promise.all(this.selectedIds.map(id => updatedocument({ id, publishStatus: 'published' }))).then(() => {
        this.$modal.msgSuccess('批量审核通过')
        this.selectedIds = []
        this.getList()
      })
    },
    updateStatus(id, status, msg) {
      updatedocument({ id, publishStatus: status }).then(() => {
        this.$modal.msgSuccess(msg)
        this.getList()
      })
    }
  }
}
</script>
