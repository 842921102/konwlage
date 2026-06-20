<template>
  <div class="kb-list-page">
    <header class="kb-list-page__hero">
      <div>
        <h1>FAQ 管理</h1>
        <p>维护高频标准问答，提升 AI 检索命中率与用户自助体验</p>
      </div>
      <el-button type="primary" round icon="el-icon-plus" @click="handleAdd" v-hasPermi="['kb:faq:add']">新增 FAQ</el-button>
    </header>

    <section class="kb-list-page__stats">
      <div class="kb-list-page__stat kb-list-page__stat--green">
        <span class="kb-list-page__stat-value">{{ total }}</span>
        <span class="kb-list-page__stat-label">FAQ 总数</span>
      </div>
      <div class="kb-list-page__stat kb-list-page__stat--blue">
        <span class="kb-list-page__stat-value">{{ activeCount }}</span>
        <span class="kb-list-page__stat-label">启用中</span>
      </div>
    </section>

    <section class="kb-list-page__toolbar">
      <div class="kb-list-page__search">
        <i class="el-icon-search" />
        <input v-model="queryParams.question" type="text" placeholder="搜索问题关键词…" @keydown.enter="handleQuery">
        <button v-if="queryParams.question" type="button" class="kb-list-page__search-clear" @click="clearSearch">
          <i class="el-icon-close" />
        </button>
      </div>
      <div class="kb-list-page__toolbar-actions">
        <el-button size="small" round @click="handleQuery">搜索</el-button>
        <el-button size="small" round @click="resetQuery">重置</el-button>
      </div>
    </section>

    <div v-loading="loading" class="kb-list-page__body">
      <div v-if="faqList.length" class="kb-list-grid">
        <article
          v-for="(item, index) in faqList"
          :key="item.id"
          class="kb-list-card"
          :class="'kb-list-card--' + cardTone(index)"
        >
          <div class="kb-list-card__head">
            <div class="kb-list-card__icon"><i class="el-icon-question" /></div>
            <div class="kb-list-card__title-wrap">
              <h3 class="kb-list-card__title">{{ item.question }}</h3>
              <span class="kb-list-card__subtitle">{{ spaceName(item.spaceId) }}</span>
            </div>
            <el-tag v-if="item.status === '1'" size="mini" type="info">停用</el-tag>
          </div>
          <p class="kb-list-card__desc">{{ summarize(item.answer) }}</p>
          <div class="kb-list-card__meta">
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">排序</span>
              <strong>{{ item.sortOrder != null ? item.sortOrder : '—' }}</strong>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">创建时间</span>
              <span>{{ formatTime(item.createTime) }}</span>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">编号</span>
              <span>#{{ item.id }}</span>
            </div>
          </div>
          <div class="kb-list-card__actions">
            <el-button size="mini" round @click="handleUpdate(item)" v-hasPermi="['kb:faq:edit']">编辑</el-button>
            <el-button size="mini" round type="danger" plain @click="handleDelete(item)" v-hasPermi="['kb:faq:remove']">删除</el-button>
          </div>
        </article>
      </div>
      <div v-else-if="!loading" class="kb-list-page__empty">
        <div class="kb-list-page__empty-icon"><i class="el-icon-question" /></div>
        <h3>还没有 FAQ</h3>
        <p>添加常见问答，帮助 AI 更准确地回答用户问题</p>
        <el-button type="primary" round icon="el-icon-plus" @click="handleAdd" v-hasPermi="['kb:faq:add']">新增 FAQ</el-button>
      </div>
    </div>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="110px">
        <el-form-item label="知识空间" prop="spaceId">
          <el-select v-model="form.spaceId" filterable placeholder="请选择知识空间" style="width:100%">
            <el-option v-for="space in spaceOptions" :key="space.id" :label="space.spaceName" :value="space.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标准问题" prop="question"><el-input v-model="form.question" placeholder="请输入标准问题"/></el-form-item>
        <el-form-item label="标准答案" prop="answer"><el-input v-model="form.answer" type="textarea" :rows="4" placeholder="请输入标准答案"/></el-form-item>
        <el-form-item label="排序" prop="sortOrder"><el-input-number v-model="form.sortOrder" :min="0" controls-position="right" style="width:100%"/></el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="0">启用</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark"><el-input v-model="form.remark" type="textarea" placeholder="请输入备注"/></el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listfaq, getfaq, addfaq, updatefaq, delfaq } from '@/api/kb/space/faq'
import { listspace } from '@/api/kb/space/space'
import { kbCardTone, kbSummarize } from '@/utils/kbUi'

export default {
  name: 'KbKnowledgeFaq',
  data() {
    return {
      loading: true,
      total: 0,
      faqList: [],
      spaceOptions: [],
      spaceMap: {},
      title: '',
      open: false,
      queryParams: { pageNum: 1, pageSize: 12, question: undefined, answer: undefined },
      form: {}
    }
  },
  computed: {
    activeCount() {
      return this.faqList.filter(item => item.status === '0' || item.status === 0).length
    }
  },
  created() {
    this.loadSpaces()
    this.getList()
  },
  methods: {
    cardTone(index) {
      return kbCardTone(index)
    },
    summarize(text) {
      return kbSummarize(text, 100) || '暂无答案内容'
    },
    spaceName(spaceId) {
      return this.spaceMap[spaceId] || (spaceId ? `空间 #${spaceId}` : '未指定空间')
    },
    formatTime(value) {
      return value ? this.parseTime(value, '{y}-{m}-{d}') : '—'
    },
    loadSpaces() {
      listspace({ pageNum: 1, pageSize: 200 }).then(res => {
        this.spaceOptions = res.rows || []
        const map = {}
        this.spaceOptions.forEach(s => { map[s.id] = s.spaceName })
        this.spaceMap = map
      })
    },
    getList() {
      this.loading = true
      listfaq(this.queryParams).then(res => {
        this.faqList = res.rows || []
        this.total = res.total || 0
        this.loading = false
      })
    },
    clearSearch() {
      this.queryParams.question = undefined
      this.handleQuery()
    },
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.form = { status: '0', sortOrder: 0 }
      this.resetForm('form')
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams.question = undefined
      this.queryParams.answer = undefined
      this.handleQuery()
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增 FAQ'
    },
    handleUpdate(row) {
      this.reset()
      getfaq(row.id).then(res => {
        this.form = res.data
        this.open = true
        this.title = '修改 FAQ'
      })
    },
    submitForm() {
      const api = this.form.id ? updatefaq : addfaq
      api(this.form).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.open = false
        this.getList()
      })
    },
    handleDelete(row) {
      this.$modal.confirm('是否确认删除所选 FAQ？').then(() => delfaq(row.id)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    }
  }
}
</script>
