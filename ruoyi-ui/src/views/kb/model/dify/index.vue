<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">
      <el-form-item label="Dify地址" prop="difyBaseUrl"><el-input v-model="queryParams.difyBaseUrl" placeholder="请输入Dify地址" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item label="API Key" prop="apiKey"><el-input v-model="queryParams.apiKey" placeholder="请输入API Key" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['kb:difyConfig:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['kb:difyConfig:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['kb:difyConfig:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['kb:difyConfig:export']">导出</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"/>
    </el-row>
    <el-table v-loading="loading" :data="difyConfigList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="编号" prop="id" width="80" align="center"/>
      <el-table-column label="Dify地址" prop="difyBaseUrl" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="API Key" prop="apiKey" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="应用ID" prop="appId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="知识库ID" prop="datasetId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="状态" prop="status" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="创建时间" prop="createTime" width="160" align="center"><template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template></el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['kb:difyConfig:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['kb:difyConfig:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="110px">
        <el-form-item label="Dify地址" prop="difyBaseUrl"><el-input v-model="form.difyBaseUrl" placeholder="请输入Dify地址"/></el-form-item>
        <el-form-item label="API Key" prop="apiKey"><el-input v-model="form.apiKey" placeholder="请输入API Key"/></el-form-item>
        <el-form-item label="应用ID" prop="appId"><el-input v-model="form.appId" placeholder="请输入应用ID"/></el-form-item>
        <el-form-item label="知识库ID" prop="datasetId"><el-input v-model="form.datasetId" placeholder="请输入知识库ID"/></el-form-item>
        <el-form-item label="状态" prop="status"><el-input v-model="form.status" placeholder="请输入状态"/></el-form-item>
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
import { listDifyConfig, getDifyConfig, addDifyConfig, updateDifyConfig, delDifyConfig } from '@/api/kb/dify'
export default {
  name: 'KbDifyConfig',
  data() {
    return {
      loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0,
      difyConfigList: [], title: '', open: false,
      queryParams: { pageNum: 1, pageSize: 10,         difyBaseUrl: undefined,
        apiKey: undefined,
 },
      form: {}
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listDifyConfig(this.queryParams).then(res => {
        this.difyConfigList = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    cancel() { this.open = false; this.reset() },
    reset() { this.form = {}; this.resetForm('form') },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.resetForm('queryForm'); this.handleQuery() },
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    handleAdd() { this.reset(); this.open = true; this.title = '新增Dify配置' },
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids[0]
      getDifyConfig(id).then(res => { this.form = res.data; this.open = true; this.title = '修改Dify配置' })
    },
    submitForm() {
      const api = this.form.id ? updateDifyConfig : addDifyConfig
      api(this.form).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.open = false
        this.getList()
      })
    },
    handleDelete(row) {
      const ids = row.id || this.ids.join(',')
      this.$modal.confirm('是否确认删除所选Dify配置？').then(() => delDifyConfig(ids)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('/kb/dify/config/export', { ...this.queryParams }, 'Dify配置.xlsx')
    }
  }
}
</script>
