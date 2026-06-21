<template>
  <div class="kb-list-page">
    <header class="kb-list-page__hero">
      <div>
        <h1>知识空间</h1>
        <p>按业务划分知识分区，统一管理文档资产与 AI 引擎同步</p>
      </div>
      <el-button type="primary" round icon="el-icon-plus" @click="handleAdd" v-hasPermi="['kb:space:add']">新建空间</el-button>
    </header>

    <section class="kb-list-page__stats">
      <div class="kb-list-page__stat">
        <span class="kb-list-page__stat-value">{{ total }}</span>
        <span class="kb-list-page__stat-label">空间总数</span>
      </div>
      <div class="kb-list-page__stat kb-list-page__stat--green">
        <span class="kb-list-page__stat-value">{{ syncedCount }}</span>
        <span class="kb-list-page__stat-label">已同步 AI</span>
      </div>
      <div class="kb-list-page__stat kb-list-page__stat--blue">
        <span class="kb-list-page__stat-value">{{ activeCount }}</span>
        <span class="kb-list-page__stat-label">运行中</span>
      </div>
      <div class="kb-list-page__stat kb-list-page__stat--amber">
        <span class="kb-list-page__stat-value">{{ docTotal }}</span>
        <span class="kb-list-page__stat-label">文档总量</span>
      </div>
    </section>

    <section class="kb-list-page__toolbar">
      <div class="kb-list-page__search">
        <i class="el-icon-search" />
        <input v-model="queryParams.spaceName" type="text" placeholder="搜索空间名称…" @keydown.enter="handleQuery">
        <button v-if="queryParams.spaceName" type="button" class="kb-list-page__search-clear" @click="clearSearch">
          <i class="el-icon-close" />
        </button>
      </div>
      <div class="kb-list-page__toolbar-actions">
        <el-button size="small" round @click="handleQuery">搜索</el-button>
        <el-button size="small" round @click="resetQuery">重置</el-button>
      </div>
    </section>

    <div v-loading="loading" class="kb-list-page__body">
      <div v-if="spaceList.length" class="kb-list-grid">
        <article
          v-for="(space, index) in spaceList"
          :key="space.id"
          class="kb-list-card"
          :class="'kb-list-card--' + cardTone(index)"
        >
          <div class="kb-list-card__head">
            <div class="kb-list-card__icon"><i class="el-icon-folder-opened" /></div>
            <div class="kb-list-card__title-wrap">
              <h3 class="kb-list-card__title">{{ space.spaceName }}</h3>
              <span v-if="space.spaceCode" class="kb-list-card__code">{{ space.spaceCode }}</span>
            </div>
            <el-tag v-if="space.status !== '0'" size="mini" type="info">已停用</el-tag>
          </div>
          <p class="kb-list-card__desc">{{ space.spaceDesc || '暂无描述，可在编辑中补充空间说明' }}</p>
          <div class="kb-list-card__meta">
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">AI 同步</span>
              <el-tag size="mini" :type="syncTagType(space.syncStatus)">{{ syncLabel(space.syncStatus) }}</el-tag>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">文档</span>
              <strong>{{ space.docCount != null ? space.docCount : '—' }}</strong>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">同步时间</span>
              <span>{{ formatSyncTime(space.syncTime) }}</span>
            </div>
          </div>
          <div class="kb-list-card__actions">
            <el-button size="mini" round @click="goDocuments(space)">文档</el-button>
            <el-button size="mini" round @click="handleUpdate(space)" v-hasPermi="['kb:space:edit']">编辑</el-button>
            <el-button size="mini" round type="primary" plain @click="handleSync(space)" v-hasPermi="['kb:space:edit']">
              {{ space.syncStatus === 'success' ? '重新同步' : '同步 AI' }}
            </el-button>
            <el-dropdown trigger="click" @command="cmd => handleMore(cmd, space)">
              <el-button size="mini" round icon="el-icon-more" />
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="status">查看同步详情</el-dropdown-item>
                <el-dropdown-item command="toggle" v-hasPermi="['kb:space:edit']">{{ space.status === '0' ? '停用空间' : '启用空间' }}</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </article>
      </div>
      <div v-else-if="!loading" class="kb-list-page__empty">
        <div class="kb-list-page__empty-icon"><i class="el-icon-folder-opened" /></div>
        <h3>还没有知识空间</h3>
        <p>创建第一个知识空间，开始上传文档并同步到 AI 引擎</p>
        <el-button type="primary" round icon="el-icon-plus" @click="handleAdd" v-hasPermi="['kb:space:add']">新建空间</el-button>
      </div>
    </div>

    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="120px">
        <el-form-item label="空间名称" prop="spaceName"><el-input v-model="form.spaceName" placeholder="请输入空间名称"/></el-form-item>
        <el-form-item label="空间编码" prop="spaceCode"><el-input v-model="form.spaceCode" placeholder="请输入空间编码"/></el-form-item>
        <el-form-item label="空间描述" prop="spaceDesc"><el-input v-model="form.spaceDesc" type="textarea" placeholder="请输入空间描述"/></el-form-item>
        <el-form-item label="可见范围" prop="visibleScope">
          <el-select v-model="form.visibleScope" placeholder="请选择可见范围" style="width:100%">
            <el-option
              v-for="dict in dict.type.kb_visible_scope"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
          <p class="form-tip">「全部可见」：拥有知识空间菜单权限的角色均可查看；按部门/角色/用户时需另行配置空间权限。</p>
        </el-form-item>
        <el-form-item v-if="!form.id" label="同步创建知识库">
          <el-switch v-model="form.syncDify" active-text="是" inactive-text="否" />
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
import { kbCardTone } from '@/utils/kbUi'
import { listspace, getspace, addspace, updatespace } from '@/api/kb/space/space'
import { syncSpaceDify } from '@/api/kb/documentBiz'
import { listdocument } from '@/api/kb/document/document'

export default {
  name: 'KbKnowledgeSpace',
  dicts: ['kb_visible_scope'],
  data() {
    return {
      loading: true,
      total: 0,
      docTotal: 0,
      spaceList: [],
      title: '',
      open: false,
      queryParams: { pageNum: 1, pageSize: 12, spaceName: undefined, spaceCode: undefined },
      form: {}
    }
  },
  computed: {
    syncedCount() {
      return this.spaceList.filter(item => item.syncStatus === 'success').length
    },
    activeCount() {
      return this.spaceList.filter(item => item.status === '0').length
    }
  },
  created() {
    this.getList()
  },
  methods: {
    cardTone(index) {
      return kbCardTone(index)
    },
    syncLabel(status) {
      return { none: '未同步', success: '已同步', failed: '同步失败' }[status] || '未同步'
    },
    syncTagType(status) {
      return { none: 'info', success: 'success', failed: 'danger' }[status] || 'info'
    },
    formatSyncTime(value) {
      return value ? this.parseTime(value, '{y}-{m}-{d} {h}:{i}') : '—'
    },
    getList() {
      this.loading = true
      listspace(this.queryParams).then(res => {
        this.spaceList = res.rows || []
        this.total = res.total || 0
        return this.loadDocCounts()
      }).finally(() => {
        this.loading = false
      })
    },
    loadDocCounts() {
      const globalTotalReq = listdocument({ pageNum: 1, pageSize: 1 })
        .then(res => { this.docTotal = res.total || 0 })
        .catch(() => { this.docTotal = 0 })

      if (!this.spaceList.length) {
        return globalTotalReq
      }

      const tasks = this.spaceList.map(space =>
        listdocument({ spaceId: space.id, pageNum: 1, pageSize: 1 })
          .then(res => {
            this.$set(space, 'docCount', res.total || 0)
          })
          .catch(() => {
            this.$set(space, 'docCount', 0)
          })
      )
      return Promise.all([globalTotalReq, ...tasks])
    },
    clearSearch() {
      this.queryParams.spaceName = undefined
      this.handleQuery()
    },
    cancel() {
      this.open = false
      this.reset()
    },
    reset() {
      this.form = { syncDify: true, status: '0', visibleScope: 'all' }
      this.resetForm('form')
    },
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    resetQuery() {
      this.queryParams.spaceName = undefined
      this.queryParams.spaceCode = undefined
      this.handleQuery()
    },
    handleAdd() {
      this.reset()
      this.open = true
      this.title = '新增知识空间'
    },
    handleUpdate(row) {
      this.reset()
      getspace(row.id).then(res => {
        this.form = res.data
        this.open = true
        this.title = '修改知识空间'
      })
    },
    submitForm() {
      const api = this.form.id ? updatespace : addspace
      api(this.form).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.open = false
        this.getList()
      })
    },
    handleSync(row) {
      syncSpaceDify(row.id).then(res => {
        this.$modal.msgSuccess('同步完成')
        this.getList()
        if (res.data && res.data.syncStatus === 'failed') {
          this.$modal.msgError(res.data.syncError || '同步失败')
        }
      })
    },
    showSyncStatus(row) {
      const msg = [
        `同步状态：${this.syncLabel(row.syncStatus)}`,
        `知识库编号：${row.id || '无'}`,
        `同步时间：${row.syncTime || '无'}`,
        row.syncError ? `失败原因：${row.syncError}` : ''
      ].filter(Boolean).join('\n')
      this.$alert(msg, '同步状态', { confirmButtonText: '确定' })
    },
    toggleStatus(row) {
      const status = row.status === '0' ? '1' : '0'
      updatespace({ id: row.id, status }).then(() => {
        this.$modal.msgSuccess(status === '0' ? '已启用' : '已停用')
        this.getList()
      })
    },
    handleMore(command, row) {
      if (command === 'status') this.showSyncStatus(row)
      if (command === 'toggle') this.toggleStatus(row)
    },
    goDocuments(space) {
      this.$router.push('/kb/knowledge/document')
    }
  }
}
</script>
<style scoped>
.form-tip {
  margin: 6px 0 0;
  font-size: 12px;
  line-height: 1.5;
  color: #9ca3af;
}
</style>
