<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">
      <el-form-item label="日志类型" prop="logType"><el-input v-model="queryParams.logType" placeholder="请输入日志类型" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item label="业务名称" prop="businessName"><el-input v-model="queryParams.businessName" placeholder="请输入业务名称" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['kb:auditLog:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['kb:auditLog:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['kb:auditLog:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['kb:auditLog:export']">导出</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"/>
    </el-row>
    <el-table v-loading="loading" :data="auditLogList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="编号" prop="id" width="80" align="center"/>
      <el-table-column label="日志类型" prop="logType" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="业务ID" prop="businessId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="业务名称" prop="businessName" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="用户ID" prop="userId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="用户名称" prop="userName" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="部门ID" prop="deptId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="操作内容" prop="operation" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="IP地址" prop="ipaddr" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="创建时间" prop="createTime" width="160" align="center"><template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template></el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['kb:auditLog:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['kb:auditLog:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="110px">
        <el-form-item label="日志类型" prop="logType"><el-input v-model="form.logType" placeholder="请输入日志类型"/></el-form-item>
        <el-form-item label="业务ID" prop="businessId"><el-input v-model="form.businessId" placeholder="请输入业务ID"/></el-form-item>
        <el-form-item label="业务名称" prop="businessName"><el-input v-model="form.businessName" placeholder="请输入业务名称"/></el-form-item>
        <el-form-item label="用户ID" prop="userId"><el-input v-model="form.userId" placeholder="请输入用户ID"/></el-form-item>
        <el-form-item label="用户名称" prop="userName"><el-input v-model="form.userName" placeholder="请输入用户名称"/></el-form-item>
        <el-form-item label="部门ID" prop="deptId"><el-input v-model="form.deptId" placeholder="请输入部门ID"/></el-form-item>
        <el-form-item label="操作内容" prop="operation"><el-input v-model="form.operation" placeholder="请输入操作内容"/></el-form-item>
        <el-form-item label="IP地址" prop="ipaddr"><el-input v-model="form.ipaddr" placeholder="请输入IP地址"/></el-form-item>
        <el-form-item label="浏览器信息" prop="userAgent"><el-input v-model="form.userAgent" placeholder="请输入浏览器信息"/></el-form-item>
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
import { listauditLog, getauditLog, addauditLog, updateauditLog, delauditLog } from '@/api/kb/audit/log'
export default {
  name: 'KbAuditLog',
  data() {
    return {
      loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0,
      auditLogList: [], title: '', open: false,
      queryParams: { pageNum: 1, pageSize: 10,         logType: undefined,
        businessName: undefined,
 },
      form: {}
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listauditLog(this.queryParams).then(res => {
        this.auditLogList = res.rows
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
    handleAdd() { this.reset(); this.open = true; this.title = '新增扩展审计日志' },
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids[0]
      getauditLog(id).then(res => { this.form = res.data; this.open = true; this.title = '修改扩展审计日志' })
    },
    submitForm() {
      const api = this.form.id ? updateauditLog : addauditLog
      api(this.form).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.open = false
        this.getList()
      })
    },
    handleDelete(row) {
      const ids = row.id || this.ids.join(',')
      this.$modal.confirm('是否确认删除所选扩展审计日志？').then(() => delauditLog(ids)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('/kb/audit/log/export', { ...this.queryParams }, '扩展审计日志.xlsx')
    }
  }
}
</script>
