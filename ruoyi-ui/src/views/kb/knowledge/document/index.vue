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
              <h3 class="kb-list-card__title kb-list-card__title--link" @click="openViewDialog(doc)">{{ doc.docName }}</h3>
              <span class="kb-list-card__subtitle">{{ doc.docType || '文档' }} · {{ doc.uploadUserName || '未知' }}</span>
            </div>
          </div>
          <div class="kb-list-card__tags">
            <el-tag size="mini" :type="parseTagType(doc.parseStatus)">{{ parseLabel(doc.parseStatus) }}</el-tag>
            <el-tag v-if="doc.parseStatus === 'parsing' && doc.parseStageLabel" size="mini" type="warning">{{ doc.parseStageLabel }}</el-tag>
            <el-tag size="mini" :type="publishTagType(doc.publishStatus)">{{ publishLabel(doc.publishStatus) }}</el-tag>
            <el-tag v-if="doc.visibleScopeLabel" size="mini" type="info">{{ doc.visibleScopeLabel }}</el-tag>
          </div>
          <div v-if="doc.parseStatus === 'parsing' && doc.parseProgress != null" class="kb-list-card__progress">
            <el-progress :percentage="doc.parseProgress" :stroke-width="6" :show-text="true" />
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
            <el-button size="mini" round @click="openViewDialog(doc)" v-hasPermi="['kb:document:query']">查看</el-button>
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
                <el-dropdown-item v-if="!isDocAiIndexed(doc) && doc.canManageFlag" command="resync" v-hasPermi="['kb:document:edit']">重新同步</el-dropdown-item>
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

    <el-dialog
      :title="viewData.document ? viewData.document.docName : '文档查看'"
      :visible.sync="openView"
      width="920px"
      append-to-body
      class="kb-doc-view-dialog"
      @close="resetViewDialog"
    >
      <div v-loading="viewLoading">
        <div v-if="viewData.document" class="kb-doc-view__summary">
          <div class="kb-doc-view__tags">
            <el-tag size="small" :type="parseTagType(viewData.document.parseStatus)">{{ parseLabel(viewData.document.parseStatus) }}</el-tag>
            <el-tag size="small" :type="publishTagType(viewData.document.publishStatus)">{{ publishLabel(viewData.document.publishStatus) }}</el-tag>
            <el-tag v-if="viewData.document.visibleScopeLabel" size="small" type="info">{{ viewData.document.visibleScopeLabel }}</el-tag>
          </div>
          <div class="kb-doc-view__stats">
            <div class="kb-doc-view__stat">
              <strong>{{ segmentTotal != null ? segmentTotal : '—' }}</strong>
              <span>分段数</span>
            </div>
            <div class="kb-doc-view__stat">
              <strong>{{ viewWordCount != null ? viewWordCount : '—' }}</strong>
              <span>字数</span>
            </div>
            <div class="kb-doc-view__stat">
              <strong>{{ viewIndexStats && viewIndexStats.tokens != null ? viewIndexStats.tokens : '—' }}</strong>
              <span>Token</span>
            </div>
            <div class="kb-doc-view__stat">
              <strong>{{ viewIndexStats && viewIndexStats.hitCount != null ? viewIndexStats.hitCount : '—' }}</strong>
              <span>命中次数</span>
            </div>
          </div>
          <p v-if="viewData.space" class="kb-doc-view__meta">
            知识空间：{{ viewData.space.spaceName }}
            <span v-if="viewData.document && viewData.document.id"> · 文档编号：{{ viewData.document.id }}</span>
          </p>
          <el-alert v-if="viewEngineError" :title="viewEngineError" type="warning" show-icon :closable="false" class="kb-doc-view__alert" />
        </div>

        <el-tabs v-model="viewActiveTab">
          <el-tab-pane label="分段预览" name="segments">
            <div v-if="!viewData.document || !isViewDocAiIndexed" class="kb-doc-view__empty">
              <p>文档尚未同步到 AI 引擎，暂无分段数据</p>
            </div>
            <template v-else>
              <div class="kb-doc-view__toolbar">
                <el-input
                  v-model="segmentKeyword"
                  size="small"
                  clearable
                  placeholder="搜索分段内容…"
                  prefix-icon="el-icon-search"
                  @keyup.enter.native="loadSegments(1)"
                  @clear="loadSegments(1)"
                />
                <el-button size="small" round @click="loadSegments(1)">搜索</el-button>
              </div>
              <div v-loading="segmentLoading" class="kb-doc-view__segments-wrap">
              <div v-if="segmentList.length" class="kb-doc-view__segments">
                <article v-for="seg in segmentList" :key="seg.id" class="kb-doc-segment" :class="{ 'is-editing': editingSegmentId === seg.id }">
                  <div class="kb-doc-segment__head">
                    <span class="kb-doc-segment__pos">#{{ seg.position }}</span>
                    <el-tag size="mini" type="info">{{ displayWordCount(seg) }} 字</el-tag>
                    <el-tag size="mini">{{ seg.tokens || 0 }} Token</el-tag>
                    <el-tag size="mini" type="warning">命中 {{ seg.hitCount || 0 }}</el-tag>
                    <el-tag size="mini" :type="segmentStatusType(seg)">{{ segmentStatusLabel(seg) }}</el-tag>
                    <div v-if="canEditSegments" class="kb-doc-segment__actions">
                      <template v-if="editingSegmentId === seg.id">
                        <el-button type="text" size="mini" :loading="segmentSaving" @click="saveSegment(seg)">保存</el-button>
                        <el-button type="text" size="mini" @click="cancelEditSegment">取消</el-button>
                      </template>
                      <template v-else>
                        <el-button type="text" size="mini" @click="startEditSegment(seg)">编辑</el-button>
                        <el-switch
                          v-model="seg.enabled"
                          active-text="启用"
                          inactive-text="禁用"
                          @change="val => toggleSegmentEnabled(seg, val)"
                        />
                      </template>
                    </div>
                  </div>
                  <template v-if="editingSegmentId === seg.id">
                    <el-input
                      v-model="segmentEditForm.content"
                      type="textarea"
                      :rows="8"
                      placeholder="分段内容"
                      class="kb-doc-segment__editor"
                    />
                    <el-input
                      v-if="isQaDocForm"
                      v-model="segmentEditForm.answer"
                      type="textarea"
                      :rows="4"
                      placeholder="问答答案（QA 模式）"
                      class="kb-doc-segment__editor"
                    />
                  </template>
                  <template v-else>
                    <pre class="kb-doc-segment__content">{{ seg.content }}</pre>
                    <pre v-if="seg.answer" class="kb-doc-segment__answer">答：{{ seg.answer }}</pre>
                  </template>
                  <div v-if="seg.keywords && seg.keywords.length" class="kb-doc-segment__keywords">
                    <el-tag v-for="kw in seg.keywords" :key="kw" size="mini" type="info">{{ kw }}</el-tag>
                  </div>
                </article>
              </div>
              <div v-else-if="!segmentLoading" class="kb-doc-view__empty">
                <p>{{ segmentKeyword ? '未找到匹配的分段' : '暂无分段数据' }}</p>
              </div>
              </div>
              <pagination
                v-show="segmentTotal > 0"
                :total="segmentTotal"
                :page.sync="segmentQuery.page"
                :limit.sync="segmentQuery.limit"
                layout="total, prev, pager, next"
                @pagination="loadSegments"
              />
            </template>
          </el-tab-pane>
          <el-tab-pane label="原文文件" name="file">
            <div class="kb-doc-view__file">
              <p v-if="viewData.document">文件类型：{{ viewData.document.docType || '—' }} · 版本 {{ viewData.document.versionNo || '1.0' }}</p>
              <el-button
                v-if="viewData.document && viewData.document.fileUrl"
                type="primary"
                round
                icon="el-icon-document"
                @click="openOriginalFile"
              >打开原文</el-button>
              <p v-else class="kb-doc-view__empty">暂无原文访问地址</p>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import { listdocument, deldocument } from '@/api/kb/document/document'
import { kbCardTone, kbDocIcon, docAiIndexed, docIndexStats, docEngineError, kbId } from '@/utils/kbUi'
import { checkPermi } from '@/utils/permission'
import { uploadDocument, refreshParseStatus, resyncDocument, publishDocument, disableDocument, getDocumentView, listDocumentSegments, updateDocumentSegment } from '@/api/kb/documentBiz'
import { getDocumentPermissionList, saveDocumentPermissions } from '@/api/kb/permission'
import { listUploadableSpaces } from '@/api/kb/space/space'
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
      queryParams: { pageNum: 1, pageSize: 12, docName: undefined, parseStatus: undefined },
      parsePollTimer: null,
      openView: false,
      viewLoading: false,
      viewActiveTab: 'segments',
      viewData: {},
      viewDocumentId: null,
      segmentList: [],
      segmentTotal: 0,
      segmentLoading: false,
      segmentKeyword: '',
      segmentQuery: { page: 1, limit: 10 },
      editingSegmentId: null,
      segmentEditForm: { content: '', answer: '' },
      segmentSaving: false
    }
  },
  computed: {
    viewIndexStats() {
      return docIndexStats(this.viewData)
    },
    viewWordCount() {
      const stats = this.viewIndexStats
      return stats && stats.wordCount != null ? stats.wordCount : null
    },
    viewEngineError() {
      return docEngineError(this.viewData)
    },
    isViewDocAiIndexed() {
      return docAiIndexed(this.viewData.document)
    },
    canEditSegments() {
      return checkPermi(['kb:document:edit']) && this.viewData.document && this.viewData.document.canManage
    },
    isQaDocForm() {
      const form = (this.viewIndexStats && this.viewIndexStats.docForm) || this.segmentDocForm
      return form === 'qa_model'
    },
    segmentDocForm() {
      return this.viewIndexStats && this.viewIndexStats.docForm
    }
  },
  created() {
    this.getList()
    if (checkPermi(['kb:document:list'])) {
      this.loadStats()
    }
  },
  beforeDestroy() {
    this.stopParsePolling()
  },
  methods: {
    cardTone(index) {
      return kbCardTone(index)
    },
    isDocAiIndexed(doc) {
      return docAiIndexed(doc)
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
      listUploadableSpaces({ status: '0' }).then(res => {
        this.spaceOptions = res.data || []
        if (!this.spaceOptions.length) {
          this.$modal.msgWarning('当前账号暂无可上传的知识空间，请联系管理员在「空间权限」中勾选「上传」，或为角色分配「文档新增」权限')
        }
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
        this.syncParsePolling()
      })
    },
    syncParsePolling() {
      const hasParsing = this.documentList.some(doc => doc.parseStatus === 'parsing' && docAiIndexed(doc))
      if (hasParsing) {
        this.startParsePolling()
      } else {
        this.stopParsePolling()
      }
    },
    startParsePolling() {
      if (this.parsePollTimer) return
      this.parsePollTimer = setInterval(() => this.pollParsingDocuments(), 5000)
    },
    stopParsePolling() {
      if (this.parsePollTimer) {
        clearInterval(this.parsePollTimer)
        this.parsePollTimer = null
      }
    },
    pollParsingDocuments() {
      const parsingDocs = this.documentList.filter(doc => doc.parseStatus === 'parsing' && docAiIndexed(doc))
      if (!parsingDocs.length) {
        this.stopParsePolling()
        return
      }
      Promise.all(parsingDocs.map(doc => refreshParseStatus(doc.id).catch(() => null))).then(results => {
        let changed = false
        results.forEach((res, index) => {
          if (!res || !res.data) return
          const doc = parsingDocs[index]
          const target = this.documentList.find(item => kbId(item.id) === kbId(doc.id))
          if (!target) return
          target.parseStatus = res.data.parseStatus
          target.parseProgress = res.data.progress
          target.parseStageLabel = res.data.stageLabel
          target.failReason = res.data.failReason
          if (res.data.publishStatus) target.publishStatus = res.data.publishStatus
          changed = true
        })
        if (changed) {
          const stillParsing = this.documentList.some(doc => doc.parseStatus === 'parsing')
          if (!stillParsing) {
            this.stopParsePolling()
            this.loadStats()
          }
        }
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
        const data = res.data || {}
        const stage = data.stageLabel ? `（${data.stageLabel}` + (data.progress != null ? ` ${data.progress}%` : '') + '）' : ''
        this.$modal.msgSuccess('解析状态：' + this.parseLabel(data.parseStatus) + stage)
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
      this.$modal.confirm('删除后将同步清理 AI 引擎中的文档索引，是否继续？').then(() => deldocument(ids)).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getList()
        this.loadStats()
      }).catch(() => {})
    },
    openViewDialog(row) {
      if (!checkPermi(['kb:document:query'])) return
      this.viewDocumentId = kbId(row.id)
      this.viewActiveTab = 'segments'
      this.segmentKeyword = ''
      this.segmentQuery = { page: 1, limit: 10 }
      this.openView = true
      this.loadDocumentView()
    },
    resetViewDialog() {
      this.viewData = {}
      this.viewDocumentId = null
      this.segmentList = []
      this.segmentTotal = 0
      this.segmentKeyword = ''
      this.cancelEditSegment()
    },
    loadDocumentView() {
      if (!this.viewDocumentId) return
      this.viewLoading = true
      getDocumentView(this.viewDocumentId).then(res => {
        this.viewData = res.data || {}
        this.viewLoading = false
        if (this.isViewDocAiIndexed) {
          this.loadSegments(1)
          this.fillDocumentWordCountIfNeeded()
        }
      }).catch(err => {
        this.viewLoading = false
        this.$modal.msgError((err && err.msg) || '加载文档详情失败')
        this.openView = false
      })
    },
    fillDocumentWordCountIfNeeded() {
      const stats = docIndexStats(this.viewData)
      if (stats && stats.wordCount != null) return
      listDocumentSegments(this.viewDocumentId, { page: 1, limit: 100 }).then(res => {
        const segments = (res.data && res.data.segments) || []
        if (!segments.length) return
        const sum = segments.reduce((total, seg) => {
          if (seg.wordCount != null) return total + Number(seg.wordCount)
          return total + ((seg.content || '').length)
        }, 0)
        if (sum <= 0) return
        const target = this.viewData.indexStats || this.viewData.dify
        if (target) this.$set(target, 'wordCount', sum)
      })
    },
    loadSegments(page) {
      if (!this.viewDocumentId || !this.isViewDocAiIndexed) return
      if (page) this.segmentQuery.page = page
      this.segmentLoading = true
      listDocumentSegments(this.viewDocumentId, {
        page: this.segmentQuery.page,
        limit: this.segmentQuery.limit,
        keyword: this.segmentKeyword || undefined
      }).then(res => {
        const data = res.data || {}
        this.segmentList = data.segments || []
        this.segmentTotal = data.total || 0
        if (data.docForm) {
          if (this.viewData.indexStats) {
            this.viewData.indexStats.docForm = data.docForm
          } else if (this.viewData.dify) {
            this.viewData.dify.docForm = data.docForm
          }
        }
        this.segmentLoading = false
      }).catch(err => {
        this.segmentLoading = false
        this.$modal.msgError((err && err.msg) || '加载分段失败')
      })
    },
    openOriginalFile() {
      const url = this.viewData.document && this.viewData.document.fileUrl
      if (!url) {
        this.$modal.msgWarning('暂无原文访问地址')
        return
      }
      const fullUrl = /^https?:\/\//i.test(url) ? url : (process.env.VUE_APP_BASE_API + url)
      window.open(fullUrl, '_blank')
    },
    displayWordCount(seg) {
      return seg.wordCount != null ? seg.wordCount : ((seg.content || '').length)
    },
    segmentStatusLabel(seg) {
      if (seg.enabled === false) return '已禁用'
      if (seg.status === 'indexing') return '索引中'
      if (seg.status === 'error') return '索引失败'
      return '已启用'
    },
    segmentStatusType(seg) {
      if (seg.enabled === false) return 'danger'
      if (seg.status === 'indexing') return 'warning'
      if (seg.status === 'error') return 'danger'
      return 'success'
    },
    startEditSegment(seg) {
      this.editingSegmentId = seg.id
      this.segmentEditForm = {
        content: seg.content || '',
        answer: seg.answer || ''
      }
    },
    cancelEditSegment() {
      this.editingSegmentId = null
      this.segmentEditForm = { content: '', answer: '' }
    },
    saveSegment(seg) {
      const content = (this.segmentEditForm.content || '').trim()
      if (!content) {
        this.$modal.msgWarning('分段内容不能为空')
        return
      }
      this.segmentSaving = true
      const payload = { content }
      if (this.isQaDocForm) {
        payload.answer = (this.segmentEditForm.answer || '').trim()
      }
      if (seg.enabled === false) {
        payload.enabled = true
      }
      updateDocumentSegment(this.viewDocumentId, seg.id, payload).then(res => {
        const updated = (res.data && res.data.segment) || {}
        seg.content = updated.content != null ? updated.content : content
        seg.answer = updated.answer != null ? updated.answer : payload.answer
        seg.wordCount = updated.wordCount
        seg.tokens = updated.tokens
        seg.enabled = updated.enabled != null ? updated.enabled : true
        seg.status = updated.status || seg.status
        this.$modal.msgSuccess('分段已保存，正在重新索引')
        this.cancelEditSegment()
      }).finally(() => { this.segmentSaving = false })
    },
    toggleSegmentEnabled(seg, enabled) {
      const previous = !enabled
      updateDocumentSegment(this.viewDocumentId, seg.id, { enabled }).then(res => {
        const updated = (res.data && res.data.segment) || {}
        seg.enabled = updated.enabled != null ? updated.enabled : enabled
        seg.status = updated.status || seg.status
        this.$modal.msgSuccess(enabled ? '分段已启用' : '分段已禁用')
      }).catch(() => {
        seg.enabled = previous
      })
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
.kb-list-card__progress {
  margin: 8px 0 4px;
}
.kb-list-card__title--link {
  cursor: pointer;
}
.kb-list-card__title--link:hover {
  color: #2563eb;
}
.kb-doc-view__summary {
  margin-bottom: 16px;
}
.kb-doc-view__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 14px;
}
.kb-doc-view__stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 12px;
}
.kb-doc-view__stat {
  padding: 12px 14px;
  border-radius: 12px;
  background: #f8fafc;
  border: 1px solid #e5e7eb;
}
.kb-doc-view__stat strong {
  display: block;
  font-size: 20px;
  color: #111827;
  margin-bottom: 4px;
}
.kb-doc-view__stat span {
  font-size: 12px;
  color: #6b7280;
}
.kb-doc-view__meta {
  margin: 0;
  font-size: 13px;
  color: #6b7280;
}
.kb-doc-view__alert {
  margin-top: 12px;
}
.kb-doc-view__toolbar {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
}
.kb-doc-view__toolbar .el-input {
  max-width: 320px;
}
.kb-doc-view__segments {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 52vh;
  overflow: auto;
  padding-right: 4px;
}
.kb-doc-segment {
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 12px 14px;
  background: #fff;
}
.kb-doc-segment.is-editing {
  border-color: #93c5fd;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.08);
}
.kb-doc-segment__head {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}
.kb-doc-segment__actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 8px;
}
.kb-doc-segment__editor {
  margin-bottom: 10px;
}
.kb-doc-segment__editor ::v-deep textarea {
  font-family: inherit;
  line-height: 1.7;
}
.kb-doc-segment__pos {
  font-weight: 600;
  color: #2563eb;
}
.kb-doc-segment__content {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: inherit;
  font-size: 13px;
  line-height: 1.7;
  color: #374151;
}
.kb-doc-segment__answer {
  margin: 10px 0 0;
  padding: 10px 12px;
  border-radius: 8px;
  background: #f8fafc;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: inherit;
  font-size: 13px;
  line-height: 1.7;
  color: #4b5563;
}
.kb-doc-segment__keywords {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;
}
.kb-doc-view__empty {
  padding: 28px 0;
  text-align: center;
  color: #9ca3af;
}
.kb-doc-view__file {
  padding: 12px 0;
}
</style>
