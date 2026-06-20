<template>
  <div class="app-container">
    <el-table v-loading="loading" :data="sessions">
      <el-table-column label="编号" prop="id" width="80" align="center" />
      <el-table-column label="会话标题" prop="sessionTitle" min-width="200" :show-overflow-tooltip="true" />
      <el-table-column label="知识空间ID" prop="spaceId" width="110" align="center" />
      <el-table-column label="消息数" prop="messageCount" width="90" align="center" />
      <el-table-column label="创建时间" prop="createTime" width="160" align="center">
        <template slot-scope="scope"><span>{{ parseTime(scope.row.createTime) }}</span></template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template slot-scope="scope">
          <el-button type="text" size="mini" @click="openSession(scope.row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog title="会话详情" :visible.sync="open" width="720px" append-to-body>
      <div v-for="(item, idx) in sessionMessages" :key="idx" class="session-msg">
        <div class="session-msg__q"><strong>问：</strong>{{ item.message.questionContent }}</div>
        <div class="session-msg__a"><strong>答：</strong>{{ item.message.answerContent }}</div>
      </div>
      <el-empty v-if="!sessionMessages.length" description="暂无消息" />
    </el-dialog>
  </div>
</template>

<script>
import { getChatSession, listChatSessions } from '@/api/kb/portal'

export default {
  name: 'KbAiHistory',
  data() {
    return {
      loading: true,
      sessions: [],
      open: false,
      sessionMessages: []
    }
  },
  created() {
    listChatSessions().then(res => {
      this.sessions = res.data || []
      this.loading = false
    })
  },
  methods: {
    openSession(row) {
      getChatSession(row.id).then(res => {
        this.sessionMessages = res.data.messages || []
        this.open = true
      })
    }
  }
}
</script>

<style scoped>
.session-msg { padding: 12px 0; border-bottom: 1px solid #f0f0f0; }
.session-msg__q { margin-bottom: 8px; color: #303133; white-space: pre-wrap; }
.session-msg__a { color: #606266; white-space: pre-wrap; }
</style>
