<template>
  <div class="kb-list-page">
    <header class="kb-list-page__hero">
      <div>
        <h1>标签分类</h1>
        <p>统一文档标签体系，便于检索、归档与知识治理</p>
      </div>
      <el-button type="primary" round icon="el-icon-plus" @click="handleAdd" v-hasPermi="['kb:documentTag:add']">新增标签</el-button>
    </header>

    <section class="kb-list-page__stats">
      <div class="kb-list-page__stat kb-list-page__stat--violet">
        <span class="kb-list-page__stat-value">{{ total }}</span>
        <span class="kb-list-page__stat-label">标签总数</span>
      </div>
      <div class="kb-list-page__stat kb-list-page__stat--green">
        <span class="kb-list-page__stat-value">{{ activeCount }}</span>
        <span class="kb-list-page__stat-label">启用中</span>
      </div>
    </section>

    <section class="kb-list-page__toolbar">
      <div class="kb-list-page__search">
        <i class="el-icon-search" />
        <input v-model="queryParams.tagName" type="text" placeholder="搜索标签名称…" @keydown.enter="handleQuery">
        <button v-if="queryParams.tagName" type="button" class="kb-list-page__search-clear" @click="clearSearch">
          <i class="el-icon-close" />
        </button>
      </div>
      <div class="kb-list-page__toolbar-actions">
        <el-button size="small" round @click="handleQuery">搜索</el-button>
        <el-button size="small" round @click="resetQuery">重置</el-button>
        <el-button size="small" round icon="el-icon-download" @click="handleExport" v-hasPermi="['kb:documentTag:export']">导出</el-button>
      </div>
    </section>

    <div v-loading="loading" class="kb-list-page__body">
      <div v-if="documentTagList.length" class="kb-list-grid">
        <article
          v-for="(tag, index) in documentTagList"
          :key="tag.id"
          class="kb-list-card"
          :class="'kb-list-card--' + cardTone(index)"
        >
          <div class="kb-list-card__head">
            <div class="kb-list-card__icon">
              <span class="kb-tag-dot" :style="{ background: tagColor(tag.color) }" />
              <i class="el-icon-collection-tag" />
            </div>
            <div class="kb-list-card__title-wrap">
              <h3 class="kb-list-card__title">{{ tag.tagName }}</h3>
              <span v-if="tag.tagCode" class="kb-list-card__code">{{ tag.tagCode }}</span>
            </div>
            <el-tag v-if="tag.status === '1'" size="mini" type="info">停用</el-tag>
          </div>
          <div class="kb-list-card__meta">
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">颜色</span>
              <span class="kb-tag-color-preview" :style="{ background: tagColor(tag.color) }">{{ tag.color || '默认' }}</span>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">排序</span>
              <strong>{{ tag.sortOrder != null ? tag.sortOrder : '—' }}</strong>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">创建时间</span>
              <span>{{ formatTime(tag.createTime) }}</span>
            </div>
          </div>
          <div class="kb-list-card__actions">
            <el-button size="mini" round @click="handleUpdate(tag)" v-hasPermi="['kb:documentTag:edit']">编辑</el-button>
            <el-button size="mini" round type="danger" plain @click="handleDelete(tag)" v-hasPermi="['kb:documentTag:remove']">删除</el-button>
          </div>
        </article>
      </div>
      <div v-else-if="!loading" class="kb-list-page__empty">
        <div class="kb-list-page__empty-icon"><i class="el-icon-collection-tag" /></div>
        <h3>还没有标签</h3>
        <p>创建标签分类，让文档检索与归档更有条理</p>
        <el-button type="primary" round icon="el-icon-plus" @click="handleAdd" v-hasPermi="['kb:documentTag:add']">新增标签</el-button>
      </div>
    </div>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="110px">
        <el-form-item label="标签名称" prop="tagName"><el-input v-model="form.tagName" placeholder="请输入标签名称"/></el-form-item>
        <el-form-item label="标签编码" prop="tagCode"><el-input v-model="form.tagCode" placeholder="请输入标签编码"/></el-form-item>
        <el-form-item label="标签颜色" prop="color">
          <el-color-picker v-model="form.color" />
          <span class="kb-tag-form-hint">{{ form.color || '#2563eb' }}</span>
        </el-form-item>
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
import { listdocumentTag, getdocumentTag, adddocumentTag, updatedocumentTag, deldocumentTag } from '@/api/kb/document/tag'
import { kbCardTone } from '@/utils/kbUi'

export default {
  name: 'KbKnowledgeTag',
  data() {
    return {
      loading: true,
      total: 0,
      documentTagList: [],
      title: '',
      open: false,
      queryParams: { pageNum: 1, pageSize: 12, tagName: undefined, tagCode: undefined },
      form: {}
    }
  },
  computed: {
    activeCount() {
      return this.documentTagList.filter(item => item.status === '0' || item.status === 0).length
    }
  },
  created() {
    this.getList()
  },
  methods: {
    cardTone(index) {
      return kbCardTone(index)
    },
    tagColor(color) {
      if (!color) return '#2563eb'
      return color.startsWith('#') ? color : `#${color}`
    },
    formatTime(value) {
      return value ? this.parseTime(value, '{y}-{m}-{d}') : '—'
    },
    getList() {
      this.loading = true
      listdocumentTag(this.queryParams).then(res => {
        this.documentTagList = res.rows || []
        this.total = res.total || 0
        this.loading = false
      })
    },
    clearSearch() {
      this.queryParams.tagName = undefined
      this.handleQuery()
    },
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.form = { status: '0', sortOrder: 0, color: '#2563eb' }
      this.resetForm('form')
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams.tagName = undefined
      this.queryParams.tagCode = undefined
      this.handleQuery()
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增文档标签'
    },
    handleUpdate(row) {
      this.reset()
      getdocumentTag(row.id).then(res => {
        this.form = res.data
        this.open = true
        this.title = '修改文档标签'
      })
    },
    submitForm() {
      const api = this.form.id ? updatedocumentTag : adddocumentTag
      api(this.form).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.open = false
        this.getList()
      })
    },
    handleDelete(row) {
      this.$modal.confirm('是否确认删除所选文档标签？').then(() => deldocumentTag(row.id)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('/kb/document/tag/export', { ...this.queryParams }, '文档标签.xlsx')
    }
  }
}
</script>

<style scoped>
.kb-list-card__icon {
  position: relative;
}
.kb-tag-dot {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  border: 2px solid #fff;
}
.kb-tag-color-preview {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 999px;
  color: #fff;
  font-size: 11px;
}
.kb-tag-form-hint {
  margin-left: 10px;
  font-size: 13px;
  color: #6b7280;
}
</style>
