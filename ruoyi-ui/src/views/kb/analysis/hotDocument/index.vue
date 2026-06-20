<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header"><span>文档热度</span></div>
      <el-table v-loading="loading" :data="list">
        <el-table-column label="排名" type="index" width="60" align="center" />
        <el-table-column label="文档" prop="docName" min-width="260" :show-overflow-tooltip="true" />
        <el-table-column label="引用次数" prop="refCount" width="120" align="center" />
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getStats } from '@/api/kb/portal'

export default {
  name: 'KbHotDocument',
  data() {
    return { loading: true, list: [] }
  },
  created() {
    getStats().then(res => {
      this.list = (res.data && res.data.hotDocuments) || []
      this.loading = false
    })
  }
}
</script>
