<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header"><span>知识缺口</span></div>
      <el-table v-loading="loading" :data="gaps" size="small">
        <el-table-column label="问题内容" prop="question" min-width="200" show-overflow-tooltip />
        <el-table-column label="来源类型" prop="sourceType" width="120" />
        <el-table-column label="出现次数" prop="occurrenceCount" width="90" align="center" />
        <el-table-column label="知识空间" prop="spaceName" width="120" show-overflow-tooltip />
        <el-table-column label="最近出现" prop="lastTime" width="160">
          <template slot-scope="scope">{{ parseTime(scope.row.lastTime) }}</template>
        </el-table-column>
        <el-table-column label="已处理" prop="handled" width="80" align="center">
          <template slot-scope="scope">{{ scope.row.handled === '1' ? '是' : '否' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template slot-scope="scope">
            <el-button v-if="scope.row.handled !== '1'" type="text" size="mini" @click="goHandle">去处理</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
<script>
import { getKnowledgeGaps } from '@/api/kb/mvp'

export default {
  name: 'KbAnalysisKnowledgegap',
  data() {
    return { loading: false, gaps: [] }
  },
  created() {
    this.loading = true
    getKnowledgeGaps().then(res => {
      this.gaps = res.data || []
    }).finally(() => { this.loading = false })
  },
  methods: {
    goHandle() {
      this.$router.push('/kb/feedback/pendingIssue')
    }
  }
}
</script>
