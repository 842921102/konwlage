<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">
      <el-form-item label="任务状态" prop="taskStatus"><el-input v-model="queryParams.taskStatus" placeholder="请输入任务状态" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item label="Dify任务ID" prop="difyTaskId"><el-input v-model="queryParams.difyTaskId" placeholder="请输入Dify任务ID" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['kb:parseTask:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['kb:parseTask:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['kb:parseTask:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['kb:parseTask:export']">导出</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"/>
    </el-row>
    <el-table v-loading="loading" :data="parseTaskList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="编号" prop="id" width="80" align="center"/>
      <el-table-column label="文档ID" prop="documentId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="知识空间ID" prop="spaceId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="任务状态" prop="taskStatus" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="进度" prop="progress" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="Dify任务ID" prop="difyTaskId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="失败原因" prop="failReason" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="创建时间" prop="createTime" width="160" align="center"><template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template></el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['kb:parseTask:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['kb:parseTask:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="110px">
        <el-form-item label="文档ID" prop="documentId"><el-input v-model="form.documentId" placeholder="请输入文档ID"/></el-form-item>
        <el-form-item label="知识空间ID" prop="spaceId"><el-input v-model="form.spaceId" placeholder="请输入知识空间ID"/></el-form-item>
        <el-form-item label="任务状态" prop="taskStatus"><el-input v-model="form.taskStatus" placeholder="请输入任务状态"/></el-form-item>
        <el-form-item label="进度" prop="progress"><el-input v-model="form.progress" placeholder="请输入进度"/></el-form-item>
        <el-form-item label="Dify任务ID" prop="difyTaskId"><el-input v-model="form.difyTaskId" placeholder="请输入Dify任务ID"/></el-form-item>
        <el-form-item label="失败原因" prop="failReason"><el-input v-model="form.failReason" placeholder="请输入失败原因"/></el-form-item>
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
import { listparseTask, getparseTask, addparseTask, updateparseTask, delparseTask } from '@/api/kb/document/parseTask'
export default {
  name: 'KbParseTask',
  data() {
    return {
      loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0,
      parseTaskList: [], title: '', open: false,
      queryParams: { pageNum: 1, pageSize: 10,         taskStatus: undefined,
        difyTaskId: undefined,
 },
      form: {}
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listparseTask(this.queryParams).then(res => {
        this.parseTaskList = res.rows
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
    handleAdd() { this.reset(); this.open = true; this.title = '新增解析任务' },
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids[0]
      getparseTask(id).then(res => { this.form = res.data; this.open = true; this.title = '修改解析任务' })
    },
    submitForm() {
      const api = this.form.id ? updateparseTask : addparseTask
      api(this.form).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.open = false
        this.getList()
      })
    },
    handleDelete(row) {
      const ids = row.id || this.ids.join(',')
      this.$modal.confirm('是否确认删除所选解析任务？').then(() => delparseTask(ids)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('/kb/document/parseTask/export', { ...this.queryParams }, '解析任务.xlsx')
    }
  }
}
</script>
