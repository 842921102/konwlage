<template>
  <div class="kb-list-page">
    <header class="kb-list-page__hero">
      <div>
        <h1>文档管理</h1>
        <p>上传、解析、发布企业文档，并管理权限与 AI 同步状态</p>
      </div>
      <el-button type="primary" round icon="el-icon-upload2" @click="openUploadDialog" v-hasPermi="['kb:document:add']">上传文档</el-button>
    </header>

    <section class="kb-list-page__stats">
      <div class="kb-list-page__stat">
        <span class="kb-list-page__stat-value">{{ pageStats.total }}</span>
        <span class="kb-list-page__stat-label">文档总数</span>
      </div>
      <div class="kb-list-page__stat kb-list-page__stat--green">
        <span class="kb-list-page__stat-value">{{ pageStats.published }}</span>
        <span class="kb-list-page__stat-label">已发布</span>
      </div>
      <div class="kb-list-page__stat kb-list-page__stat--amber">
        <span class="kb-list-page__stat-value">{{ pageStats.pending }}</span>
        <span class="kb-list-page__stat-label">待审核</span>
      </div>
      <div class="kb-list-page__stat kb-list-page__stat--rose">
        <span class="kb-list-page__stat-value">{{ pageStats.failed }}</span>
        <span class="kb-list-page__stat-label">解析失败</span>
      </div>
    </section>

    <section class="kb-list-page__toolbar">
      <div class="kb-list-page__search">
        <i class="el-icon-search" />
        <input v-model="queryParams.docName" type="text" placeholder="搜索文档名称…" @keydown.enter="handleQuery">
        <button v-if="queryParams.docName" type="button" class="kb-list-page__search-clear" @click="clearSearch">
          <i class="el-icon-close" />
        </button>
      </div>
      <div class="kb-list-page__toolbar-actions">
        <div class="kb-list-page__filters">
          <el-select v-model="queryParams.parseStatus" clearable placeholder="解析状态" size="small" @change="handleQuery">
            <el-option label="待解析" value="pending" />
            <el-option label="解析中" value="parsing" />
            <el-option label="解析成功" value="success" />
            <el-option label="解析失败" value="failed" />
          </el-select>
        </div>
        <el-button size="small" round @click="handleQuery">搜索</el-button>
        <el-button size="small" round @click="resetQuery">重置</el-button>
      </div>
    </section>

    <div v-loading="loading" class="kb-list-page__body">
      <div v-if="documentList.length" class="kb-list-grid">
        <article
          v-for="(doc, index) in documentList"
          :key="doc.id"
          class="kb-list-card"
          :class="'kb-list-card--' + cardTone(index)"
        >
          <div class="kb-list-card__head">
            <div class="kb-list-card__icon"><i :class="docIcon(doc.docType)" /></div>
            <div class="kb-list-card__title-wrap">
              <h3 class="kb-list-card__title">{{ doc.docName }}</h3>
              <span class="kb-list-card__subtitle">{{ doc.docType || '文档' }} · {{ doc.uploadUserName || '未知' }}</span>
            </div>
          </div>
          <div class="kb-list-card__tags">
            <el-tag size="mini" :type="parseTagType(doc.parseStatus)">{{ parseLabel(doc.parseStatus) }}</el-tag>
            <el-tag size="mini" :type="publishTagType(doc.publishStatus)">{{ publishLabel(doc.publishStatus) }}</el-tag>
            <el-tag v-if="doc.visibleScopeLabel" size="mini" type="info">{{ doc.visibleScopeLabel }}</el-tag>
          </div>
          <div class="kb-list-card__meta">
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">权限</span>
              <span>{{ modeLabel(doc.permissionMode) }}</span>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">更新时间</span>
              <span>{{ formatTime(doc.updateTime || doc.createTime) }}</span>
            </div>
            <div class="kb-list-card__meta-item">
              <span class="kb-list-card__meta-label">编号</span>
              <span>#{{ doc.id }}</span>
            </div>
          </div>
          <div class="kb-list-card__actions">
            <el-button
              v-if="doc.canManageFlag && doc.parseStatus === 'success' && doc.publishStatus !== 'published'"
              size="mini"
              round
              type="primary"
              @click="handlePublish(doc)"
              v-hasPermi="['kb:document:edit']"
            >发布</el-button>
            <el-button
              v-if="doc.canManageFlag && doc.publishStatus === 'published'"
              size="mini"
              round
              @click="handleDisable(doc)"
              v-hasPermi="['kb:document:edit']"
            >停用</el-button>
            <el-button v-if="doc.canManageFlag" size="mini" round @click="openPermissionDialog(doc)" v-hasPermi="['kb:document:permission']">权限</el-button>
            <el-dropdown trigger="click" @command="cmd => handleDocMore(cmd, doc)">
              <el-button size="mini" round icon="el-icon-more" />
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item v-if="!doc.difyDocumentId && doc.canManageFlag" command="resync" v-hasPermi="['kb:document:edit']">重新同步</el-dropdown-item>
                <el-dropdown-item command="refresh" v-hasPermi="['kb:document:query']">刷新解析状态</el-dropdown-item>
                <el-dropdown-item v-if="doc.canManageFlag" command="delete" divided v-hasPermi="['kb:document:remove']">删除</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </article>
      </div>
      <div v-else-if="!loading" class="kb-list-page__empty">
        <div class="kb-list-page__empty-icon"><i class="el-icon-document" /></div>
        <h3>还没有文档</h3>
        <p>上传第一份企业文档，开始构建 AI 知识库</p>
        <el-button type="primary" round icon="el-icon-upload2" @click="openUploadDialog" v-hasPermi="['kb:document:add']">上传文档</el-button>
      </div>
    </div>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>

    <el-dialog title="上传文档" :visible.sync="openUpload" width="560px" append-to-body @close="resetUploadForm">
      <el-form label-width="96px" class="upload-doc-form">
        <el-form-item label="知识空间" required>
          <el-select v-model="uploadForm.spaceId" filterable clearable placeholder="请选择知识空间" style="width:100%">
            <el-option v-for="space in spaceOptions" :key="space.id" :label="space.spaceName" :value="space.id">
              <span>{{ space.spaceName }}</span>
              <span class="space-option-meta">{{ space.spaceCode || ('ID ' + space.id) }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="可见范围">
          <el-select v-model="uploadForm.permissionMode" placeholder="请选择可见范围" style="width:100%" @change="onUploadPermissionModeChange">
            <el-option-group label="常用">
              <el-option label="继承知识库权限" value="inherit" />
              <el-option label="仅自己可见" value="private" />
              <el-option label="所有人可见" value="all" />
            </el-option-group>
            <el-option-group label="指定范围">
              <el-option label="指定部门可见" value="custom_dept" />
              <el-option label="指定角色可见" value="custom_role" />
              <el-option label="指定人员可见" value="custom_user" />
            </el-option-group>
          </el-select>
        </el-form-item>
        <el-form-item v-if="isCustomMode(uploadForm.permissionMode)" :label="customTargetLabel(uploadForm.permissionMode)">
          <treeselect v-if="uploadForm.permissionMode === 'custom_dept'" v-model="uploadForm.targetIds" :multiple="true" :options="deptOptions" :normalizer="deptNormalizer" placeholder="选择部门" style="width:100%"/>
          <el-select v-else-if="uploadForm.permissionMode === 'custom_role'" v-model="uploadForm.targetIds" multiple filterable placeholder="选择角色" style="width:100%">
            <el-option v-for="r in roleOptions" :key="r.roleId" :label="r.roleName" :value="r.roleId"/>
          </el-select>
          <el-select v-else-if="uploadForm.permissionMode === 'custom_user'" v-model="uploadForm.targetIds" multiple filterable placeholder="选择人员" style="width:100%">
            <el-option v-for="u in userOptions" :key="u.userId" :label="u.nickName + ' (' + u.userName + ')'" :value="u.userId"/>
          </el-select>
        </el-form-item>
        <el-form-item label="文档文件" required>
          <el-upload ref="upload" :auto-upload="false" :limit="1" :on-change="handleFileChange" :on-remove="handleFileRemove" accept=".pdf,.docx,.txt,.md">
            <el-button size="small" type="primary" plain icon="el-icon-upload2">选择文件</el-button>
            <div slot="tip" class="el-upload__tip">支持 PDF、DOCX、TXT、MD</div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="openUpload = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="submitUpload">上传</el-button>
      </div>
    </el-dialog>

    <el-dialog title="文档权限设置" :visible.sync="openPermission" width="560px" append-to-body>
      <el-form label-width="96px">
        <el-form-item label="文档"><span>{{ permissionForm.docName }}</span></el-form-item>
        <el-form-item label="可见范围">
          <el-select v-model="permissionForm.permissionMode" placeholder="请选择可见范围" style="width:100%" @change="onEditPermissionModeChange">
            <el-option-group label="常用">
              <el-option label="继承知识库权限" value="inherit" />
              <el-option label="仅自己可见" value="private" />
              <el-option label="所有人可见" value="all" />
            </el-option-group>
            <el-option-group label="指定范围">
              <el-option label="指定部门可见" value="custom_dept" />
              <el-option label="指定角色可见" value="custom_role" />
              <el-option label="指定人员可见" value="custom_user" />
            </el-option-group>
          </el-select>
        </el-form-item>
        <el-form-item v-if="isCustomMode(permissionForm.permissionMode)" :label="customTargetLabel(permissionForm.permissionMode)">
          <treeselect v-if="permissionForm.permissionMode === 'custom_dept'" v-model="permissionForm.targetIds" :multiple="true" :options="deptOptions" :normalizer="deptNormalizer" placeholder="选择部门" style="width:100%"/>
          <el-select v-else-if="permissionForm.permissionMode === 'custom_role'" v-model="permissionForm.targetIds" multiple filterable placeholder="选择角色" style="width:100%">
            <el-option v-for="r in roleOptions" :key="r.roleId" :label="r.roleName" :value="r.roleId"/>
          </el-select>
          <el-select v-else-if="permissionForm.permissionMode === 'custom_user'" v-model="permissionForm.targetIds" multiple filterable placeholder="选择人员" style="width:100%">
            <el-option v-for="u in userOptions" :key="u.userId" :label="u.nickName + ' (' + u.userName + ')'" :value="u.userId"/>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="openPermission = false">取消</el-button>
        <el-button type="primary" :loading="permissionSaving" @click="submitPermission">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import { listdocument, deldocument } from '@/api/kb/document/document'
import { kbCardTone, kbDocIcon } from '@/utils/kbUi'
import { checkPermi } from '@/utils/permission'
import { uploadDocument, refreshParseStatus, resyncDocument, publishDocument, disableDocument } from '@/api/kb/documentBiz'
import { getDocumentPermissionList, saveDocumentPermissions } from '@/api/kb/permission'
import { listspace } from '@/api/kb/space/space'
import { deptTreeSelect, listUser } from '@/api/system/user'
import { listRole } from '@/api/system/role'
import Treeselect from '@riophae/vue-treeselect'
import '@riophae/vue-treeselect/dist/vue-treeselect.css'

export default {
  name: 'KbKnowledgeDocument',
  components: { Treeselect },
  data() {
    return {
      loading: true, total: 0,
      pageStats: { total: 0, published: 0, pending: 0, failed: 0 },
      documentList: [], openUpload: false, openPermission: false, uploading: false, permissionSaving: false,
      uploadForm: { spaceId: null, file: null, permissionMode: 'inherit', targetIds: [] },
      permissionForm: { documentId: null, docName: '', permissionMode: 'inherit', targetIds: [] },
      deptOptions: [], roleOptions: [], userOptions: [], spaceOptions: [],
      queryParams: { pageNum: 1, pageSize: 12, docName: undefined, parseStatus: undefined }
    }
  },
  created() {
    this.getList()
    if (checkPermi(['kb:document:list'])) {
      this.loadStats()
    }
  },
  methods: {
    cardTone(index) {
      return kbCardTone(index)
    },
    docIcon(docType) {
      return kbDocIcon(docType)
    },
    formatTime(value) {
      return value ? this.parseTime(value, '{y}-{m}-{d} {h}:{i}') : '—'
    },
    loadStats() {
      const count = (params) => listdocument({ pageNum: 1, pageSize: 1, ...params }).then(res => res.total || 0).catch(() => 0)
      Promise.all([
        count({}),
        count({ publishStatus: 'published' }),
        count({ publishStatus: 'pending' }),
        count({ parseStatus: 'failed' })
      ]).then(([total, published, pending, failed]) => {
        this.pageStats = { total, published, pending, failed }
      })
    },
    clearSearch() {
      this.queryParams.docName = undefined
      this.handleQuery()
    },
    handleDocMore(command, row) {
      if (command === 'resync') this.handleResync(row)
      if (command === 'refresh') this.handleRefresh(row)
      if (command === 'delete') this.handleDelete(row)
    },
    modeLabel(mode) {
      return { inherit: '继承', private: '私有', all: '公开', custom: '自定义' }[mode] || mode || '继承'
    },
    isCustomMode(mode) {
      return mode && mode.startsWith('custom_')
    },
    customTargetLabel(mode) {
      if (mode === 'custom_dept') return '选择部门'
      if (mode === 'custom_role') return '选择角色'
      if (mode === 'custom_user') return '选择人员'
      return '授权对象'
    },
    deptNormalizer(node) {
      return node.id ? { id: node.id, label: node.label, children: node.children } : { id: node.id, label: node.label, children: node.children }
    },
    loadPermissionOptions() {
      if (checkPermi(['system:dept:list'])) {
        deptTreeSelect().then(res => { this.deptOptions = res.data || [] })
      }
      if (checkPermi(['system:role:list'])) {
        listRole({ pageNum: 1, pageSize: 200, status: '0' }).then(res => { this.roleOptions = res.rows || [] })
      }
      if (checkPermi(['system:user:list'])) {
        listUser({ pageNum: 1, pageSize: 500, status: '0' }).then(res => { this.userOptions = res.rows || [] })
      }
    },
    loadSpaceOptions() {
      if (!checkPermi(['kb:space:list'])) return
      listspace({ pageNum: 1, pageSize: 200, status: '0' }).then(res => {
        this.spaceOptions = res.rows || []
      })
    },
    onUploadPermissionModeChange() {
      this.uploadForm.targetIds = []
      if (this.isCustomMode(this.uploadForm.permissionMode)) {
        this.loadPermissionOptions()
      }
    },
    onEditPermissionModeChange() {
      this.permissionForm.targetIds = []
      if (this.isCustomMode(this.permissionForm.permissionMode)) {
        this.loadPermissionOptions()
      }
    },
    buildPermissionPayload(mode, targetIds) {
      if (!this.isCustomMode(mode)) {
        const realMode = mode === 'private' || mode === 'all' ? mode : 'inherit'
        return { permissionMode: realMode, targets: [] }
      }
      const type = mode.replace('custom_', '')
      const targets = (targetIds || []).map(id => ({
        permissionType: type,
        targetId: id,
        canView: '1',
        canDownload: '1',
        canAsk: '1',
        canManage: '0'
      }))
      return { permissionMode: 'custom', targets }
    },
    parseLabel(s) {
      return { pending: '待解析', parsing: '解析中', success: '解析成功', failed: '解析失败' }[s] || s
    },
    parseTagType(s) {
      return { pending: 'info', parsing: 'warning', success: 'success', failed: 'danger' }[s] || 'info'
    },
    publishLabel(s) {
      return { draft: '草稿', pending: '待审核', published: '已发布', disabled: '已停用', expired: '已过期' }[s] || s
    },
    publishTagType(s) {
      return { draft: 'info', pending: 'warning', published: 'success', disabled: 'danger', expired: 'danger' }[s] || 'info'
    },
    getList() {
      this.loading = true
      listdocument(this.queryParams).then(res => {
        this.documentList = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() {
      this.queryParams.docName = undefined
      this.queryParams.parseStatus = undefined
      this.handleQuery()
    },
    openUploadDialog() {
      this.resetUploadForm()
      this.loadSpaceOptions()
      if (this.isCustomMode(this.uploadForm.permissionMode)) {
        this.loadPermissionOptions()
      }
      this.openUpload = true
    },
    resetUploadForm() {
      this.uploadForm = { spaceId: null, file: null, permissionMode: 'inherit', targetIds: [] }
      if (this.$refs.upload) this.$refs.upload.clearFiles()
    },
    handleFileChange(file) { this.uploadForm.file = file.raw },
    handleFileRemove() { this.uploadForm.file = null },
    submitUpload() {
      if (!this.uploadForm.spaceId || !this.uploadForm.file) {
        this.$modal.msgWarning('请选择知识空间并上传文件')
        return
      }
      if (this.isCustomMode(this.uploadForm.permissionMode) && !this.uploadForm.targetIds.length) {
        this.$modal.msgWarning('请选择授权对象')
        return
      }
      const payload = this.buildPermissionPayload(this.uploadForm.permissionMode, this.uploadForm.targetIds)
      const formData = new FormData()
      formData.append('file', this.uploadForm.file)
      formData.append('spaceId', this.uploadForm.spaceId)
      formData.append('permissionMode', payload.permissionMode)
      if (payload.targets.length) {
        formData.append('permissionTargets', JSON.stringify(payload.targets))
      }
      this.uploading = true
      uploadDocument(formData).then(() => {
        this.$modal.msgSuccess('上传成功')
        this.openUpload = false
        this.getList()
        this.loadStats()
      }).finally(() => { this.uploading = false })
    },
    openPermissionDialog(row) {
      this.permissionForm = { documentId: row.id, docName: row.docName, permissionMode: 'inherit', targetIds: [] }
      this.loadPermissionOptions()
      getDocumentPermissionList(row.id).then(res => {
        const data = res.data || {}
        const mode = data.permissionMode || 'inherit'
        const perms = data.permissions || []
        if (mode === 'custom' && perms.length) {
          const type = perms[0].permissionType
          this.permissionForm.permissionMode = 'custom_' + type
          this.permissionForm.targetIds = perms.map(p => p.targetId)
        } else {
          this.permissionForm.permissionMode = mode
        }
        this.openPermission = true
      })
    },
    submitPermission() {
      if (this.isCustomMode(this.permissionForm.permissionMode) && !this.permissionForm.targetIds.length) {
        this.$modal.msgWarning('请选择授权对象')
        return
      }
      const payload = this.buildPermissionPayload(this.permissionForm.permissionMode, this.permissionForm.targetIds)
      this.permissionSaving = true
      saveDocumentPermissions(this.permissionForm.documentId, payload).then(() => {
        this.$modal.msgSuccess('权限已保存')
        this.openPermission = false
        this.getList()
        this.loadStats()
      }).finally(() => { this.permissionSaving = false })
    },
    handleRefresh(row) {
      refreshParseStatus(row.id).then(res => {
        this.$modal.msgSuccess('解析状态：' + this.parseLabel(res.data.parseStatus))
        this.getList()
        this.loadStats()
      })
    },
    handleResync(row) {
      resyncDocument(row.id).then(() => {
        this.$modal.msgSuccess('已重新提交到 AI 引擎，请稍后刷新解析状态')
        this.getList()
        this.loadStats()
      })
    },
    handlePublish(row) {
      publishDocument(row.id).then(() => {
        this.$modal.msgSuccess('发布成功')
        this.getList()
        this.loadStats()
      })
    },
    handleDisable(row) {
      disableDocument(row.id).then(() => {
        this.$modal.msgSuccess('已停用')
        this.getList()
        this.loadStats()
      })
    },
    handleDelete(row) {
      const ids = row && row.id ? row.id : null
      if (!ids) return
      this.$modal.confirm('删除后需重新上传才能同步到 AI 引擎，是否继续？').then(() => deldocument(ids)).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
        this.loadStats()
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.space-option-meta {
  float: right;
  color: #909399;
  font-size: 12px;
}
.upload-doc-form .el-upload__tip {
  margin-top: 4px;
  line-height: 1.5;
}
</style>
