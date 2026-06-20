<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">
      <el-form-item label="文档名称" prop="documentName"><el-input v-model="queryParams.documentName" placeholder="请输入文档名称" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item label="引用片段" prop="quoteContent"><el-input v-model="queryParams.quoteContent" placeholder="请输入引用片段" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['kb:chatReference:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['kb:chatReference:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['kb:chatReference:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['kb:chatReference:export']">导出</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"/>
    </el-row>
    <el-table v-loading="loading" :data="chatReferenceList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="编号" prop="id" width="80" align="center"/>
      <el-table-column label="消息ID" prop="messageId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="文档ID" prop="documentId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="知识空间ID" prop="spaceId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="文档名称" prop="documentName" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="引用片段" prop="quoteContent" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="匹配分数" prop="score" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="页码" prop="pageNo" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="章节标题" prop="sectionTitle" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="创建时间" prop="createTime" width="160" align="center"><template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template></el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['kb:chatReference:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['kb:chatReference:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="110px">
        <el-form-item label="消息ID" prop="messageId"><el-input v-model="form.messageId" placeholder="请输入消息ID"/></el-form-item>
        <el-form-item label="文档ID" prop="documentId"><el-input v-model="form.documentId" placeholder="请输入文档ID"/></el-form-item>
        <el-form-item label="知识空间ID" prop="spaceId"><el-input v-model="form.spaceId" placeholder="请输入知识空间ID"/></el-form-item>
        <el-form-item label="文档名称" prop="documentName"><el-input v-model="form.documentName" placeholder="请输入文档名称"/></el-form-item>
        <el-form-item label="引用片段" prop="quoteContent"><el-input v-model="form.quoteContent" placeholder="请输入引用片段"/></el-form-item>
        <el-form-item label="匹配分数" prop="score"><el-input v-model="form.score" placeholder="请输入匹配分数"/></el-form-item>
        <el-form-item label="页码" prop="pageNo"><el-input v-model="form.pageNo" placeholder="请输入页码"/></el-form-item>
        <el-form-item label="章节标题" prop="sectionTitle"><el-input v-model="form.sectionTitle" placeholder="请输入章节标题"/></el-form-item>
        <el-form-item label="Dify片段ID" prop="difySegmentId"><el-input v-model="form.difySegmentId" placeholder="请输入Dify片段ID"/></el-form-item>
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
import { listchatReference, getchatReference, addchatReference, updatechatReference, delchatReference } from '@/api/kb/qa/reference'
export default {
  name: 'KbChatReference',
  data() {
    return {
      loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0,
      chatReferenceList: [], title: '', open: false,
      queryParams: { pageNum: 1, pageSize: 10,         documentName: undefined,
        quoteContent: undefined,
 },
      form: {}
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listchatReference(this.queryParams).then(res => {
        this.chatReferenceList = res.rows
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
    handleAdd() { this.reset(); this.open = true; this.title = '新增引用来源' },
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids[0]
      getchatReference(id).then(res => { this.form = res.data; this.open = true; this.title = '修改引用来源' })
    },
    submitForm() {
      const api = this.form.id ? updatechatReference : addchatReference
      api(this.form).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.open = false
        this.getList()
      })
    },
    handleDelete(row) {
      const ids = row.id || this.ids.join(',')
      this.$modal.confirm('是否确认删除所选引用来源？').then(() => delchatReference(ids)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('/kb/qa/reference/export', { ...this.queryParams }, '引用来源.xlsx')
    }
  }
}
</script>
