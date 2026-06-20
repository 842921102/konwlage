<template>
  <div class="app-container">
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button v-hasPermi="['kb:document:edit']" type="success" plain size="mini" :disabled="!selectedIds.length" @click="batchApprove">批量通过</el-button>
      </el-col>
      <right-toolbar @queryTable="getList" />
    </el-row>
    <el-table v-loading="loading" :data="docList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="编号" prop="id" width="80" align="center" />
      <el-table-column label="文档名称" prop="docName" min-width="180" :show-overflow-tooltip="true" />
      <el-table-column label="知识空间ID" prop="spaceId" width="110" align="center" />
      <el-table-column label="类型" prop="docType" width="80" align="center" />
      <el-table-column label="发布状态" prop="publishStatus" width="100" align="center">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.kb_publish_status" :value="scope.row.publishStatus" />
        </template>
      </el-table-column>
      <el-table-column label="上传时间" prop="createTime" width="160" align="center">
        <template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="180">
        <template slot-scope="scope">
          <el-button v-hasPermi="['kb:document:edit']" size="mini" type="text" @click="approve(scope.row)">通过</el-button>
          <el-button v-hasPermi="['kb:document:edit']" size="mini" type="text" @click="reject(scope.row)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />
  </div>
</template>

<script>
import { listdocument, updatedocument } from '@/api/kb/document/document'

export default {
  name: 'KbPublishPending',
  dicts: ['kb_publish_status'],
  data() {
    return {
      loading: true,
      docList: [],
      total: 0,
      selectedIds: [],
      queryParams: { pageNum: 1, pageSize: 10, publishStatus: 'pending' }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listdocument(this.queryParams).then(res => {
        this.docList = res.rows
        this.total = res.total
        this.loading = false
      })
    },
    handleSelectionChange(rows) {
      this.selectedIds = rows.map(r => r.id)
    },
    approve(row) {
      this.updateStatus(row.id, 'published', '审核通过，文档已发布到知识库')
    },
    reject(row) {
      this.$prompt('请输入驳回原因', '驳回文档', { confirmButtonText: '确定', cancelButtonText: '取消' }).then(({ value }) => {
        updatedocument({ id: row.id, publishStatus: 'draft', failReason: value, remark: value }).then(() => {
          this.$modal.msgSuccess('已驳回')
          this.getList()
        })
      }).catch(() => {})
    },
    batchApprove() {
      Promise.all(this.selectedIds.map(id => updatedocument({ id, publishStatus: 'published' }))).then(() => {
        this.$modal.msgSuccess('批量审核通过')
        this.getList()
      })
    },
    updateStatus(id, status, msg) {
      updatedocument({ id, publishStatus: status }).then(() => {
        this.$modal.msgSuccess(msg)
        this.getList()
      })
    }
  }
}
</script>
