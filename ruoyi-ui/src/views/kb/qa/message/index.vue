<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">
      <el-form-item label="问题内容" prop="questionContent"><el-input v-model="queryParams.questionContent" placeholder="请输入问题内容" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item label="回答内容" prop="answerContent"><el-input v-model="queryParams.answerContent" placeholder="请输入回答内容" clearable @keyup.enter.native="handleQuery"/></el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['kb:chatMessage:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="el-icon-edit" size="mini" :disabled="single" @click="handleUpdate" v-hasPermi="['kb:chatMessage:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['kb:chatMessage:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['kb:chatMessage:export']">导出</el-button></el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"/>
    </el-row>
    <el-table v-loading="loading" :data="chatMessageList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center"/>
      <el-table-column label="编号" prop="id" width="80" align="center"/>
      <el-table-column label="会话ID" prop="sessionId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="知识空间ID" prop="spaceId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="用户ID" prop="userId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="问题内容" prop="questionContent" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="回答内容" prop="answerContent" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="Dify消息ID" prop="difyMessageId" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="命中知识库" prop="hitKnowledge" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="有引用来源" prop="hasReference" align="center" min-width="120" :show-overflow-tooltip="true"/>
      <el-table-column label="创建时间" prop="createTime" width="160" align="center"><template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template></el-table-column>
      <el-table-column label="操作" align="center" width="160" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['kb:chatMessage:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)" v-hasPermi="['kb:chatMessage:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList"/>
    <el-dialog :title="title" :visible.sync="open" width="640px" append-to-body>
      <el-form ref="form" :model="form" label-width="110px">
        <el-form-item label="会话ID" prop="sessionId"><el-input v-model="form.sessionId" placeholder="请输入会话ID"/></el-form-item>
        <el-form-item label="知识空间ID" prop="spaceId"><el-input v-model="form.spaceId" placeholder="请输入知识空间ID"/></el-form-item>
        <el-form-item label="用户ID" prop="userId"><el-input v-model="form.userId" placeholder="请输入用户ID"/></el-form-item>
        <el-form-item label="问题内容" prop="questionContent"><el-input v-model="form.questionContent" placeholder="请输入问题内容"/></el-form-item>
        <el-form-item label="回答内容" prop="answerContent"><el-input v-model="form.answerContent" placeholder="请输入回答内容"/></el-form-item>
        <el-form-item label="Dify消息ID" prop="difyMessageId"><el-input v-model="form.difyMessageId" placeholder="请输入Dify消息ID"/></el-form-item>
        <el-form-item label="命中知识库" prop="hitKnowledge"><el-input v-model="form.hitKnowledge" placeholder="请输入命中知识库"/></el-form-item>
        <el-form-item label="有引用来源" prop="hasReference"><el-input v-model="form.hasReference" placeholder="请输入有引用来源"/></el-form-item>
        <el-form-item label="反馈状态" prop="feedbackStatus"><el-input v-model="form.feedbackStatus" placeholder="请输入反馈状态"/></el-form-item>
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
import { listchatMessage, getchatMessage, addchatMessage, updatechatMessage, delchatMessage } from '@/api/kb/qa/message'
export default {
  name: 'KbChatMessage',
  data() {
    return {
      loading: true, ids: [], single: true, multiple: true, showSearch: true, total: 0,
      chatMessageList: [], title: '', open: false,
      queryParams: { pageNum: 1, pageSize: 10,         questionContent: undefined,
        answerContent: undefined,
 },
      form: {}
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listchatMessage(this.queryParams).then(res => {
        this.chatMessageList = res.rows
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
    handleAdd() { this.reset(); this.open = true; this.title = '新增问答记录' },
    handleUpdate(row) {
      this.reset()
      const id = row.id || this.ids[0]
      getchatMessage(id).then(res => { this.form = res.data; this.open = true; this.title = '修改问答记录' })
    },
    submitForm() {
      const api = this.form.id ? updatechatMessage : addchatMessage
      api(this.form).then(() => {
        this.$modal.msgSuccess('操作成功')
        this.open = false
        this.getList()
      })
    },
    handleDelete(row) {
      const ids = row.id || this.ids.join(',')
      this.$modal.confirm('是否确认删除所选问答记录？').then(() => delchatMessage(ids)).then(() => {
        this.getList()
        this.$modal.msgSuccess('删除成功')
      }).catch(() => {})
    },
    handleExport() {
      this.download('/kb/qa/message/export', { ...this.queryParams }, '问答记录.xlsx')
    }
  }
}
</script>
