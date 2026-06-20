<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">
      <el-form-item label="空间名称" prop="spaceName"><el-input v-model="queryParams.spaceName" placeholder="请输入空间名称" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item label="空间编码" prop="spaceCode"><el-input v-model="queryParams.spaceCode" placeholder="请输入空间编码" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['kb:space:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['kb:space:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['kb:space:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['kb:space:export']">导出</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"/>
    </el-row>
    <el-table v-loading="loading" :data="spaceList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="编号" prop="id" width="80" align="center"/>
      <el-table-column label="空间名称" prop="spaceName" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="空间编码" prop="spaceCode" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="空间描述" prop="spaceDesc" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="分类ID" prop="categoryId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="负责人ID" prop="ownerUserId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="可见范围" prop="visibleScope" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="Dify知识库ID" prop="difyDatasetId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="状态" prop="status" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="创建时间" prop="createTime" width="160" align="center"><template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template></el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['kb:space:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['kb:space:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="110px">
        <el-form-item label="空间名称" prop="spaceName"><el-input v-model="form.spaceName" placeholder="请输入空间名称"/></el-form-item>
        <el-form-item label="空间编码" prop="spaceCode"><el-input v-model="form.spaceCode" placeholder="请输入空间编码"/></el-form-item>
        <el-form-item label="空间描述" prop="spaceDesc"><el-input v-model="form.spaceDesc" placeholder="请输入空间描述"/></el-form-item>
        <el-form-item label="分类ID" prop="categoryId"><el-input v-model="form.categoryId" placeholder="请输入分类ID"/></el-form-item>
        <el-form-item label="负责人ID" prop="ownerUserId"><el-input v-model="form.ownerUserId" placeholder="请输入负责人ID"/></el-form-item>
        <el-form-item label="可见范围" prop="visibleScope"><el-input v-model="form.visibleScope" placeholder="请输入可见范围"/></el-form-item>
        <el-form-item label="Dify知识库ID" prop="difyDatasetId"><el-input v-model="form.difyDatasetId" placeholder="请输入Dify知识库ID"/></el-form-item>
        <el-form-item label="状态" prop="status"><el-input v-model="form.status" placeholder="请输入状态"/></el-form-item>
        <el-form-item label="排序" prop="sortOrder"><el-input v-model="form.sortOrder" placeholder="请输入排序"/></el-form-item>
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
import { listspace, getspace, addspace, updatespace, delspace } from '@/api/kb/space/space'
export default {
  name: 'KbSpace',
  data() {
    return {
      loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0,
      spaceList: [], title: '', open: false,
      queryParams: { pageNum: 1, pageSize: 10,         spaceName: undefined,
        spaceCode: undefined,
 },
      form: {}
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listspace(this.queryParams).then(res => {
        this.spaceList = res.rows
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
    handleAdd() { this.reset(); this.open = true; this.title = '新增知识空间' },
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids[0]
      getspace(id).then(res => { this.form = res.data; this.open = true; this.title = '修改知识空间' })
    },
    submitForm() {
      const api = this.form.id ? updatespace : addspace
      api(this.form).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.open = false
        this.getList()
      })
    },
    handleDelete(row) {
      const ids = row.id || this.ids.join(',')
      this.$modal.confirm('是否确认删除所选知识空间？').then(() => delspace(ids)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('/kb/space/space/export', { ...this.queryParams }, '知识空间.xlsx')
    }
  }
}
</script>
