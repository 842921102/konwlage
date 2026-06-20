<template>
  <div class="app-container">
    <kb-security-tip />
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-download" size="mini" @click="openBackup = true" v-hasPermi="['kb:backupRecord:add']">手动备份</el-button>
      </el-col>
    </el-row>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="备份名称" prop="backupName" min-width="160" />
      <el-table-column label="类型" prop="backupType" width="100" />
      <el-table-column label="范围" prop="backupScope" width="100" />
      <el-table-column label="状态" prop="backupStatus" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.backupStatus === 'success' ? 'success' : scope.row.backupStatus === 'failed' ? 'danger' : 'warning'">{{ scope.row.backupStatus }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="文件大小" prop="fileSize" width="100" />
      <el-table-column label="创建时间" prop="createTime" width="160">
        <template slot-scope="scope">{{ parseTime(scope.row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template slot-scope="scope">
          <el-button type="text" size="mini" @click="download(scope.row)">下载</el-button>
          <el-button type="text" size="mini" @click="restore(scope.row)" v-hasPermi="['kb:backupRecord:edit']">恢复（预留）</el-button>
          <el-button type="text" size="mini" @click="remove(scope.row)" v-hasPermi="['kb:backupRecord:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="getList" />

    <el-dialog title="手动备份" :visible.sync="openBackup" width="420px">
      <el-form label-width="100px">
        <el-form-item label="备份范围">
          <el-select v-model="backupScope" style="width: 100%">
            <el-option label="全部" value="all" />
            <el-option label="数据库" value="db" />
            <el-option label="上传文件" value="file" />
            <el-option label="配置文件" value="config" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="openBackup = false">取消</el-button>
        <el-button type="primary" @click="doBackup">开始备份</el-button>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import KbSecurityTip from '@/views/kb/components/KbSecurityTip'
import { listbackup, delbackup } from '@/api/kb/ops/backup'
import { triggerBackup, restoreBackup } from '@/api/kb/ops/upgrade'

export default {
  name: 'KbMoreBackup',
  components: { KbSecurityTip },
  data() {
    return {
      loading: false, list: [], total: 0, openBackup: false, backupScope: 'all',
      query: { pageNum: 1, pageSize: 10 }
    }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listbackup(this.query).then(res => { this.list = res.rows; this.total = res.total; this.loading = false })
    },
    doBackup() {
      triggerBackup({ backupScope: this.backupScope }).then(() => {
        this.$modal.msgSuccess('备份任务已创建')
        this.openBackup = false
        this.getList()
      })
    },
    download(row) {
      if (row.fileUrl) this.$modal.msgInfo('备份文件：' + row.fileUrl + '（真实打包预留）')
      else this.$modal.msgWarning('暂无备份文件')
    },
    restore(row) {
      restoreBackup(row.id).then(() => this.$modal.msgSuccess('恢复功能预留，已记录操作'))
    },
    remove(row) {
      this.$modal.confirm('确认删除该备份记录？').then(() => delbackup(row.id)).then(() => this.getList())
    }
  }
}
</script>
<style scoped>.mb8 { margin-bottom: 8px; }</style>
