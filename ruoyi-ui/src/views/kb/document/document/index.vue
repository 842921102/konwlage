<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">
      <el-form-item label="文档名称" prop="docName"><el-input v-model="queryParams.docName" placeholder="请输入文档名称" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item label="文档类型" prop="docType"><el-input v-model="queryParams.docType" placeholder="请输入文档类型" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['kb:document:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['kb:document:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['kb:document:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['kb:document:export']">导出</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"/>
    </el-row>
    <el-table v-loading="loading" :data="documentList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="编号" prop="id" width="80" align="center"/>
      <el-table-column label="知识空间ID" prop="spaceId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="分类ID" prop="categoryId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="文档名称" prop="docName" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="文档类型" prop="docType" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="文件地址" prop="fileUrl" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="文件大小" prop="fileSize" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="文件Hash" prop="fileHash" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="版本号" prop="versionNo" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="创建时间" prop="createTime" width="160" align="center"><template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template></el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['kb:document:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['kb:document:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="110px">
        <el-form-item label="知识空间ID" prop="spaceId"><el-input v-model="form.spaceId" placeholder="请输入知识空间ID"/></el-form-item>
        <el-form-item label="分类ID" prop="categoryId"><el-input v-model="form.categoryId" placeholder="请输入分类ID"/></el-form-item>
        <el-form-item label="文档名称" prop="docName"><el-input v-model="form.docName" placeholder="请输入文档名称"/></el-form-item>
        <el-form-item label="文档类型" prop="docType"><el-input v-model="form.docType" placeholder="请输入文档类型"/></el-form-item>
        <el-form-item label="文件地址" prop="fileUrl"><el-input v-model="form.fileUrl" placeholder="请输入文件地址"/></el-form-item>
        <el-form-item label="文件大小" prop="fileSize"><el-input v-model="form.fileSize" placeholder="请输入文件大小"/></el-form-item>
        <el-form-item label="文件Hash" prop="fileHash"><el-input v-model="form.fileHash" placeholder="请输入文件Hash"/></el-form-item>
        <el-form-item label="版本号" prop="versionNo"><el-input v-model="form.versionNo" placeholder="请输入版本号"/></el-form-item>
        <el-form-item label="负责人ID" prop="ownerUserId"><el-input v-model="form.ownerUserId" placeholder="请输入负责人ID"/></el-form-item>
        <el-form-item label="标签" prop="tags"><el-input v-model="form.tags" placeholder="请输入标签"/></el-form-item>
        <el-form-item label="解析状态" prop="parseStatus"><el-input v-model="form.parseStatus" placeholder="请输入解析状态"/></el-form-item>
        <el-form-item label="发布状态" prop="publishStatus"><el-input v-model="form.publishStatus" placeholder="请输入发布状态"/></el-form-item>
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
import { listdocument, getdocument, adddocument, updatedocument, deldocument } from '@/api/kb/document/document'
export default {
  name: 'KbDocument',
  data() {
    return {
      loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0,
      documentList: [], title: '', open: false,
      queryParams: { pageNum: 1, pageSize: 10,         docName: undefined,
        docType: undefined,
 },
      form: {}
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listdocument(this.queryParams).then(res => {
        this.documentList = res.rows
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
    handleAdd() { this.reset(); this.open = true; this.title = '新增文档' },
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids[0]
      getdocument(id).then(res => { this.form = res.data; this.open = true; this.title = '修改文档' })
    },
    submitForm() {
      const api = this.form.id ? updatedocument : adddocument
      api(this.form).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.open = false
        this.getList()
      })
    },
    handleDelete(row) {
      const ids = row.id || this.ids.join(',')
      this.$modal.confirm('是否确认删除所选文档？').then(() => deldocument(ids)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('/kb/document/document/export', { ...this.queryParams }, '文档.xlsx')
    }
  }
}
</script>
