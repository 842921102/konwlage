<template>
  <div class="app-container">
    <kb-security-tip />
    <el-alert
      v-if="!engineReady"
      title="当前 AI 引擎未配置完整或未启用。请填写 AI 服务地址、Chat 应用 API Key、App ID、知识库 Service API Key 后测试连接并启用。"
      type="warning"
      show-icon
      :closable="false"
      class="mb8"
    />
    <el-alert
      title="AI 引擎由本系统 Java 后端内网调用，前端不直连 Dify。密钥仅提交到服务端保存，不在前端展示。"
      type="info"
      show-icon
      :closable="false"
      class="mb8"
    />
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="100px">
      <el-form-item label="AI 服务地址" prop="difyBaseUrl">
        <el-input v-model="queryParams.difyBaseUrl" placeholder="请输入 AI 服务地址" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['kb:difyConfig:add']">新增</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList" />
    </el-row>
    <el-table v-loading="loading" :data="configList">
      <el-table-column label="编号" prop="id" width="80" align="center" />
      <el-table-column label="AI 服务地址" prop="serviceAddress" min-width="180" :show-overflow-tooltip="true" />
      <el-table-column label="Chat Key" width="100" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.chatApiKeyConfigured ? 'success' : 'info'" size="mini">{{ scope.row.chatApiKeyConfigured ? '已配置' : '未配置' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Dataset Key" width="110" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.datasetApiKeyConfigured ? 'success' : 'info'" size="mini">{{ scope.row.datasetApiKeyConfigured ? '已配置' : '未配置' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="App ID" prop="appId" min-width="120" :show-overflow-tooltip="true" />
      <el-table-column label="默认 Dataset ID" prop="datasetId" min-width="130" :show-overflow-tooltip="true" />
      <el-table-column label="状态" prop="status" width="100" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status === '0' && !scope.row.ready" type="warning">待完善</el-tag>
          <el-tag v-else :type="scope.row.status === '0' ? 'success' : 'info'">{{ scope.row.status === '0' ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="260" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="handleUpdate(scope.row)" v-hasPermi="['kb:difyConfig:edit']">编辑</el-button>
          <el-button size="mini" type="text" @click="handleTest(scope.row)" v-hasPermi="['kb:difyConfig:edit']">测试连接</el-button>
          <el-button v-if="scope.row.status !== '0'" size="mini" type="text" @click="handleEnable(scope.row)" v-hasPermi="['kb:difyConfig:edit']">启用</el-button>
          <el-button size="mini" type="text" @click="handleDelete(scope.row)" v-hasPermi="['kb:difyConfig:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />
    <el-dialog :title="title" :visible.sync="open" width="680px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="150px">
        <el-form-item label="AI 服务地址" prop="serviceAddress">
          <el-input v-model="form.serviceAddress" placeholder="如 http://dify-api:5001 或 http://127.0.0.1/v1" />
          <div class="form-tip">后端会自动拼接 /v1。Docker 同网络请填内网服务名，勿填前端浏览器地址。</div>
        </el-form-item>
        <el-form-item label="Chat 应用 API Key" prop="chatApiKey">
          <el-input v-model="form.chatApiKey" :placeholder="chatKeyPlaceholder" show-password />
          <div class="form-tip">用于 AI 问答，对应 Dify 工作室中 Chat 应用的「访问 API」密钥。</div>
        </el-form-item>
        <el-form-item label="Chat 应用 App ID" prop="appId">
          <el-input v-model="form.appId" placeholder="智能问答 Chat 应用 App ID" />
        </el-form-item>
        <el-form-item label="知识库 Service API Key" prop="datasetApiKey">
          <el-input v-model="form.datasetApiKey" :placeholder="datasetKeyPlaceholder" show-password />
          <div class="form-tip">用于知识库创建、文档上传、文档同步，对应 Dify 知识库的 Service API 密钥。测试连接将调用 GET /v1/datasets 验证此 Key。</div>
        </el-form-item>
        <el-form-item label="默认 Dataset ID" prop="datasetId">
          <el-input v-model="form.datasetId" placeholder="可选，默认知识库 Dataset ID" />
        </el-form-item>
        <el-form-item label="启用状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="0">启用</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import {
  listAiEngineConfig, getAiEngineConfig, addAiEngineConfig, updateAiEngineConfig,
  delAiEngineConfig, testAiEngineConnection, enableAiEngineConfig, getActiveAiEngineConfig
} from '@/api/kb/aiEngine'
import KbSecurityTip from '@/views/kb/components/KbSecurityTip'

export default {
  name: 'KbAiEngineConfig',
  components: { KbSecurityTip },
  data() {
    return {
      loading: true,
      showSearch: true,
      total: 0,
      configList: [],
      engineReady: false,
      chatApiKeyConfigured: false,
      datasetApiKeyConfigured: false,
      title: '',
      open: false,
      queryParams: { pageNum: 1, pageSize: 10, difyBaseUrl: undefined },
      form: {},
      rules: {
        serviceAddress: [{ required: true, message: '请输入 AI 服务地址', trigger: 'blur' }]
      }
    }
  },
  computed: {
    chatKeyPlaceholder() {
      return this.form.id && this.chatApiKeyConfigured ? '已配置，留空则不修改' : '请输入 Chat 应用 API Key'
    },
    datasetKeyPlaceholder() {
      return this.form.id && this.datasetApiKeyConfigured ? '已配置，留空则不修改' : '请输入知识库 Service API Key'
    }
  },
  created() {
    this.loadActive()
    this.getList()
  },
  methods: {
    loadActive() {
      getActiveAiEngineConfig().then(res => {
        this.engineReady = !!(res.data && res.data.ready)
      })
    },
    getList() {
      this.loading = true
      listAiEngineConfig(this.queryParams).then(res => {
        this.configList = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    cancel() { this.open = false; this.reset() },
    reset() {
      this.form = { status: '1', serviceAddress: '', chatApiKey: '', datasetApiKey: '', appId: '', datasetId: '', remark: '' }
      this.chatApiKeyConfigured = false
      this.datasetApiKeyConfigured = false
      this.resetForm('form')
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.resetForm('queryForm'); this.handleQuery() },
    handleAdd() { this.reset(); this.open = true; this.title = '新增 AI 引擎配置' },
    handleUpdate(row) {
      this.reset()
      getAiEngineConfig(row.id).then(res => {
        const data = res.data || {}
        this.chatApiKeyConfigured = !!data.chatApiKeyConfigured
        this.datasetApiKeyConfigured = !!data.datasetApiKeyConfigured
        this.form = {
          id: data.id,
          serviceAddress: data.serviceAddress,
          chatApiKey: '',
          datasetApiKey: '',
          appId: data.appId,
          datasetId: data.datasetId,
          status: data.status || '1',
          remark: data.remark
        }
        this.open = true
        this.title = '修改 AI 引擎配置'
      })
    },
    submitForm() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        if (!this.form.id && (!this.form.chatApiKey || !this.form.datasetApiKey)) {
          this.$modal.msgWarning('新增配置时必须填写 Chat 应用 API Key 和知识库 Service API Key')
          return
        }
        const api = this.form.id ? updateAiEngineConfig : addAiEngineConfig
        api(this.form).then(() => {
          this.$modal.msgSuccess('操作成功')
          this.open = false
          this.loadActive()
          this.getList()
        })
      })
    },
    handleDelete(row) {
      this.$modal.confirm('是否确认删除该 AI 引擎配置？').then(() => delAiEngineConfig(row.id)).then(() => {
        this.loadActive()
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleTest(row) {
      testAiEngineConnection(row.id).then(res => {
        const msg = (res && res.msg) || '连接成功'
        if (msg.indexOf('暂不可用') >= 0) {
          this.$modal.msgWarning(msg)
        } else {
          this.$modal.msgSuccess(msg)
        }
      })
    },
    handleEnable(row) {
      enableAiEngineConfig(row.id).then(() => {
        this.$modal.msgSuccess('已启用')
        this.loadActive()
        this.getList()
      })
    }
  }
}
</script>
<style scoped>
.form-tip { margin-top: 4px; color: #909399; font-size: 12px; line-height: 1.5; }
</style>
