<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">
      <el-form-item label="授权编号" prop="licenseNo"><el-input v-model="queryParams.licenseNo" placeholder="请输入授权编号" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item label="企业名称" prop="enterpriseName"><el-input v-model="queryParams.enterpriseName" placeholder="请输入企业名称" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['kb:license:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['kb:license:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['kb:license:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['kb:license:export']">导出</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"/>
    </el-row>
    <el-table v-loading="loading" :data="licenseList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="编号" prop="id" width="80" align="center"/>
      <el-table-column label="授权编号" prop="licenseNo" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="企业名称" prop="enterpriseName" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="统一社会信用代码" prop="creditCode" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="授权版本" prop="licenseVersion" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="最大用户数" prop="maxUsers" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="最大空间数" prop="maxSpaces" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="最大文档数" prop="maxDocuments" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="机器码" prop="machineCode" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="创建时间" prop="createTime" width="160" align="center"><template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template></el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['kb:license:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['kb:license:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="110px">
        <el-form-item label="授权编号" prop="licenseNo"><el-input v-model="form.licenseNo" placeholder="请输入授权编号"/></el-form-item>
        <el-form-item label="企业名称" prop="enterpriseName"><el-input v-model="form.enterpriseName" placeholder="请输入企业名称"/></el-form-item>
        <el-form-item label="统一社会信用代码" prop="creditCode"><el-input v-model="form.creditCode" placeholder="请输入统一社会信用代码"/></el-form-item>
        <el-form-item label="授权版本" prop="licenseVersion"><el-input v-model="form.licenseVersion" placeholder="请输入授权版本"/></el-form-item>
        <el-form-item label="最大用户数" prop="maxUsers"><el-input v-model="form.maxUsers" placeholder="请输入最大用户数"/></el-form-item>
        <el-form-item label="最大空间数" prop="maxSpaces"><el-input v-model="form.maxSpaces" placeholder="请输入最大空间数"/></el-form-item>
        <el-form-item label="最大文档数" prop="maxDocuments"><el-input v-model="form.maxDocuments" placeholder="请输入最大文档数"/></el-form-item>
        <el-form-item label="机器码" prop="machineCode"><el-input v-model="form.machineCode" placeholder="请输入机器码"/></el-form-item>
        <el-form-item label="License内容" prop="licenseContent"><el-input v-model="form.licenseContent" placeholder="请输入License内容"/></el-form-item>
        <el-form-item label="授权状态" prop="licenseStatus"><el-input v-model="form.licenseStatus" placeholder="请输入授权状态"/></el-form-item>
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
import { listlicense, getlicense, addlicense, updatelicense, dellicense } from '@/api/kb/license/info'
export default {
  name: 'KbLicense',
  data() {
    return {
      loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0,
      licenseList: [], title: '', open: false,
      queryParams: { pageNum: 1, pageSize: 10,         licenseNo: undefined,
        enterpriseName: undefined,
 },
      form: {}
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listlicense(this.queryParams).then(res => {
        this.licenseList = res.rows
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
    handleAdd() { this.reset(); this.open = true; this.title = '新增授权信息' },
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids[0]
      getlicense(id).then(res => { this.form = res.data; this.open = true; this.title = '修改授权信息' })
    },
    submitForm() {
      const api = this.form.id ? updatelicense : addlicense
      api(this.form).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.open = false
        this.getList()
      })
    },
    handleDelete(row) {
      const ids = row.id || this.ids.join(',')
      this.$modal.confirm('是否确认删除所选授权信息？').then(() => dellicense(ids)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('/kb/license/info/export', { ...this.queryParams }, '授权信息.xlsx')
    }
  }
}
</script>
