<template>
  <div class="app-container">
    <el-table v-loading="loading" :data="questions">
      <el-table-column label="编号" prop="id" width="80" align="center" />
      <el-table-column label="我的提问" prop="questionContent" min-width="220" :show-overflow-tooltip="true" />
      <el-table-column label="AI 回答" prop="answerContent" min-width="260" :show-overflow-tooltip="true" />
      <el-table-column label="有引用" prop="hasReference" width="80" align="center">
        <template slot-scope="scope">{{ scope.row.hasReference === '1' ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column label="提问时间" prop="createTime" width="160" align="center">
        <template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template>
      </el-table-column>
    </el-table>
    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />
  </div>
</template>

<script>
import { listMyQuestions } from '@/api/kb/portal'

export default {
  name: 'KbAiMyQuestion',
  data() {
    return {
      loading: true,
      questions: [],
      total: 0,
      queryParams: { pageNum: 1, pageSize: 10 }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listMyQuestions(this.queryParams).then(res => {
        this.questions = res.rows
        this.total = res.total
        this.loading = false
      })
    }
  }
}
</script>
