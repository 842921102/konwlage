<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header"><span>高频问题</span></div>
      <el-table v-loading="loading" :data="list">
        <el-table-column label="排名" type="index" width="60" align="center" />
        <el-table-column label="问题" prop="question" min-width="260" :show-overflow-tooltip="true" />
        <el-table-column label="提问次数" prop="askCount" width="120" align="center" />
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getStats } from '@/api/kb/portal'

export default {
  name: 'KbHotQuestion',
  data() {
    return { loading: true, list: [] }
  },
  created() {
    getStats().then(res => {
      this.list = (res.data && res.data.hotQuestions) || []
      this.loading = false
    })
  }
}
</script>
