<template>
  <div class="app-container">
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-upload :auto-upload="false" :limit="1" :on-change="handlePackage">
          <el-button type="primary" plain icon="el-icon-upload2" size="mini">上传升级包</el-button>
        </el-upload>
      </el-col>
    </el-row>
    <el-table v-loading="loading" :data="list">
      <el-table-column label="原版本" prop="fromVersion" width="100" />
      <el-table-column label="目标版本" prop="toVersion" width="100" />
      <el-table-column label="升级方式" prop="upgradeType" width="100" />
      <el-table-column label="升级包" prop="packageName" min-width="140" />
      <el-table-column label="状态" prop="upgradeStatus" width="100">
        <template slot-scope="scope">
          <el-tag>{{ scope.row.upgradeStatus }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作人" prop="operator" width="100" />
      <el-table-column label="开始时间" prop="startTime" width="160">
        <template slot-scope="scope">{{ parseTime(scope.row.startTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template slot-scope="scope">
          <el-button type="text" size="mini" @click="execute(scope.row)">执行（预留）</el-button>
          <el-button type="text" size="mini" @click="rollback(scope.row)">回滚（预留）</el-button>
        </template>
      </el-table-column>
    </el-table>
    <pagination v-show="total>0" :total="total" :page.sync="query.pageNum" :limit.sync="query.pageSize" @pagination="getList" />
  </div>
</template>
<script>
import { listUpgradeRecords, uploadUpgradePackage, executeUpgrade, rollbackUpgrade } from '@/api/kb/ops/upgrade'

export default {
  name: 'KbMoreUpgrade',
  data() {
    return { loading: false, list: [], total: 0, query: { pageNum: 1, pageSize: 10 } }
  },
  created() { this.getList() },
  methods: {
    getList() {
      this.loading = true
      listUpgradeRecords(this.query).then(res => { this.list = res.rows; this.total = res.total; this.loading = false })
    },
    handlePackage(file) {
      const fd = new FormData()
      fd.append('file', file.raw)
      uploadUpgradePackage(fd).then(() => { this.$modal.msgSuccess('升级包已上传'); this.getList() })
    },
    execute(row) {
      executeUpgrade(row.id).then(res => this.$modal.msgSuccess((res.data && res.data.message) || '执行完成'))
    },
    rollback(row) {
      rollbackUpgrade(row.id).then(res => this.$modal.msgSuccess((res.data && res.data.message) || '回滚完成'))
    }
  }
}
</script>
<style scoped>.mb8 { margin-bottom: 8px; }</style>
