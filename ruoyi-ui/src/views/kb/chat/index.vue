<template>
  <div class="kb-chat-page">
    <div class="kb-chat-shell" :class="{ 'kb-chat-shell--sidebar-open': sidebarOpen }">
      <aside class="kb-chat-sidebar">
        <div class="kb-chat-sidebar__block">
          <label class="kb-chat-sidebar__label">当前知识库</label>
          <el-select v-model="selectedSpaceId" size="small" placeholder="选择知识库" class="kb-chat-space-select">
            <el-option :value="ALL_SPACES_ID" :label="allSpacesOptionLabel" />
            <el-option v-for="space in spaces" :key="space.id" :label="spaceOptionLabel(space)" :value="space.id" />
          </el-select>
        </div>

        <div class="kb-chat-sidebar__block kb-chat-sidebar__block--grow">
          <div class="kb-chat-sidebar__head">
            <span class="kb-chat-sidebar__label">历史会话</span>
            <button type="button" class="kb-chat-sidebar__action" @click="newSession">
              <i class="el-icon-plus" /> 新建
            </button>
          </div>
          <div class="kb-chat-session-list">
            <div v-if="!sessions.length" class="kb-chat-sidebar__empty">暂无会话，发送问题后将自动创建</div>
            <div v-for="s in sessions" :key="s.id" class="kb-chat-session" :class="{ 'is-active': sessionId === s.id }">
              <button type="button" class="kb-chat-session__btn" @click="loadSession(s.id)">
                <i class="el-icon-chat-line-round" />
                <span>{{ s.sessionTitle || ('会话 ' + s.id) }}</span>
              </button>
              <button type="button" class="kb-chat-session__del" @click.stop="removeSession(s.id)">
                <i class="el-icon-delete" />
              </button>
            </div>
          </div>
        </div>
      </aside>

      <section class="kb-chat-main">
        <div class="kb-chat-main__top">
          <div class="kb-chat-main__top-left">
            <button type="button" class="kb-chat-sidebar-toggle" @click="sidebarOpen = !sidebarOpen">
              <i class="el-icon-s-operation" />
            </button>
            <div>
              <h2>AI 问答</h2>
              <p>{{ selectedSpaceLabel }} · 基于企业本地知识库智能回答</p>
            </div>
          </div>
          <span class="kb-chat-status" :class="{ 'is-ready': aiEngineReady }">
            <i :class="aiEngineReady ? 'el-icon-success' : 'el-icon-warning-outline'" />
            {{ aiEngineReady ? 'AI 引擎就绪' : 'AI 引擎未配置' }}
          </span>
        </div>

        <el-alert
          v-if="!aiEngineReady"
          title="请先在「更多 → AI 引擎配置」中完成 AI 服务对接"
          type="warning"
          show-icon
          :closable="false"
          class="kb-chat-alert"
        />

        <div ref="messageBox" class="kb-chat-messages">
          <div v-if="!messages.length && !sending" class="kb-chat-welcome">
            <div class="kb-chat-welcome__icon">
              <svg viewBox="0 0 48 48" fill="none"><rect width="48" height="48" rx="14" fill="#EFF6FF"/><path d="M14 16h20M14 24h14M14 32h16" stroke="#2563EB" stroke-width="2.5" stroke-linecap="round"/><circle cx="34" cy="32" r="4" fill="#93C5FD"/></svg>
            </div>
            <h3>向企业知识库提问</h3>
            <p>系统将检索已发布文档与 FAQ，结合 AI 引擎生成有据可依的回答。</p>
            <div v-if="suggestions.length" class="kb-chat-suggestions-wrap">
              <div class="kb-chat-suggestions__head">
                <span>试试这些问题</span>
                <button type="button" class="kb-chat-suggestions__refresh" @click="refreshSuggestions">换一批</button>
              </div>
              <div class="kb-chat-suggestions">
                <button
                  v-for="(item, i) in suggestions"
                  :key="`${item.question || item}-${i}`"
                  type="button"
                  class="kb-chat-suggestion"
                  :style="{ animationDelay: `${i * 60}ms` }"
                  @click="useSuggestion(item.question || item)"
                >
                  <span class="kb-chat-suggestion__text">{{ displayQuestion(item.question || item) }}</span>
                  <span v-if="item.sourceType" class="kb-chat-suggestion__tag">{{ shortSourceLabel(item) }}</span>
                </button>
              </div>
            </div>
          </div>

          <template v-for="(msg, idx) in messages">
            <div :key="'msg-' + idx" class="kb-chat-row" :class="msg.role">
              <div v-if="msg.role === 'assistant'" class="kb-chat-row__avatar kb-chat-row__avatar--ai">AI</div>
              <img v-else :src="avatar" class="kb-chat-row__avatar kb-chat-row__avatar--user" alt="">
              <div class="kb-chat-row__content">
                <div class="kb-chat-bubble" :class="msg.role">
                  <div v-if="msg.role === 'assistant'" class="kb-chat-bubble__text">
                    <p v-for="(para, pi) in answerParagraphs(msg.content)" :key="pi">{{ para }}</p>
                  </div>
                  <div v-else class="kb-chat-bubble__text kb-chat-bubble__text--user">{{ displayQuestion(msg.content) }}</div>
                  <div v-if="msg.role === 'assistant' && msg.references && msg.references.length" class="kb-chat-bubble__refs">
                    <button type="button" @click="showMessageReferences(msg)">
                      <i class="el-icon-link" /> 引用 {{ msg.references.length }} 条来源
                    </button>
                  </div>
                  <div v-if="msg.role === 'assistant' && msg.messageId" class="kb-chat-bubble__feedback">
                    <span class="kb-chat-bubble__feedback-label">这条回答有帮助吗？</span>
                    <div class="kb-chat-feedback-chips">
                      <button type="button" class="is-positive" @click="feedback(msg, 'useful')">有帮助</button>
                      <button type="button" @click="feedback(msg, 'not-solved')">没解决</button>
                      <button type="button" @click="feedback(msg, 'wrong')">不准确</button>
                      <button type="button" @click="feedback(msg, 'outdated')">资料过期</button>
                      <button type="button" @click="feedback(msg, 'suggest')">建议补充</button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </template>

          <div v-if="sending" class="kb-chat-row assistant">
            <div class="kb-chat-row__avatar kb-chat-row__avatar--ai">AI</div>
            <div class="kb-chat-row__content">
              <div class="kb-chat-bubble assistant kb-chat-bubble--typing">
                <span class="kb-chat-typing"><i /><i /><i /></span>
                <span class="kb-chat-typing__text">正在检索知识库并生成回答…</span>
              </div>
            </div>
          </div>
        </div>

        <div class="kb-chat-composer">
          <div class="kb-chat-composer__box">
            <el-input
              v-model="input"
              type="textarea"
              :rows="2"
              resize="none"
              placeholder="输入您的问题，Enter 发送，Shift + Enter 换行"
              @keydown.enter.native="handleEnter"
            />
            <div class="kb-chat-composer__bar">
              <span class="kb-chat-composer__hint">{{ selectedSpaceLabel }}</span>
              <button type="button" class="kb-chat-send" :disabled="!input.trim() || sending || selectedSpaceId == null" @click="send">
                <i class="el-icon-s-promotion" />
                发送
              </button>
            </div>
          </div>
        </div>
      </section>

      <aside class="kb-chat-refpanel">
        <div class="kb-chat-refpanel__head">
          <h4>引用来源</h4>
          <span v-if="activeReferences.length">{{ activeReferences.length }} 条</span>
        </div>
        <div v-if="!activeReferences.length" class="kb-chat-refpanel__empty">
          <i class="el-icon-document" />
          <p>回答生成后，引用文档将显示在这里</p>
        </div>
        <div v-for="(ref, i) in activeReferences" :key="i" class="kb-chat-ref" @click="openRefDetail(ref)">
          <div class="kb-chat-ref__index">{{ i + 1 }}</div>
          <div class="kb-chat-ref__body">
            <div class="kb-chat-ref__title">
              {{ ref.documentName || ref.title || '未命名文档' }}
              <el-tag v-if="ref.statusWarning" size="mini" type="warning">{{ ref.statusWarning }}</el-tag>
            </div>
            <div v-if="ref.score != null" class="kb-chat-ref__score">匹配度 {{ formatScore(ref.score) }}</div>
            <div class="kb-chat-ref__quote">{{ displayQuote(ref.quoteContent || ref.sectionTitle) }}</div>
          </div>
        </div>
      </aside>
    </div>

    <el-dialog title="引用来源详情" :visible.sync="refDialogVisible" width="560px" append-to-body>
      <div v-if="refDetail" class="kb-ref-dialog">
        <p><strong>文档名称</strong>{{ refDetail.documentName }}</p>
        <p><strong>所属空间</strong>{{ refDetail.spaceName }}</p>
        <p v-if="refDetail.updateTime"><strong>更新时间</strong>{{ refDetail.updateTime }}</p>
        <p v-if="refDetail.score != null"><strong>匹配分数</strong>{{ refDetail.score }}</p>
        <p v-if="refDetail.pageNo"><strong>页码</strong>{{ refDetail.pageNo }}</p>
        <p v-if="refDetail.sectionTitle"><strong>章节</strong>{{ refDetail.sectionTitle }}</p>
        <p v-if="refDetail.statusWarning"><el-tag type="warning">{{ refDetail.statusWarning }}</el-tag></p>
        <div class="kb-ref-quote"><strong>引用片段</strong>{{ refDetail.quoteContent }}</div>
      </div>
      <span slot="footer">
        <el-button @click="refDialogVisible = false">关闭</el-button>
        <el-button type="primary" :disabled="!refDetail || !refDetail.canView" @click="viewOriginal">查看原文</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import { cleanQuestionText, formatAiAnswer, formatAnswerParagraphs, sourceTypeLabel } from '@/utils/kbText'
import {
  getReferenceDetail,
  getChatSession,
  listChatSessions,
  listChatSpaces,
  sendChat,
  submitChatFeedback,
  getChatStatus,
  createChatSession,
  deleteChatSession,
  viewChatDocument,
  listChatSuggestions
} from '@/api/kb/mvp'

const ALL_SPACES_ID = 0

export default {
  name: 'KbChat',
  data() {
    return {
      ALL_SPACES_ID,
      input: '',
      selectedSpaceId: null,
      sessionId: null,
      spaces: [],
      sessions: [],
      messages: [],
      activeReferences: [],
      sending: false,
      aiEngineReady: true,
      refDialogVisible: false,
      refDetail: null,
      currentRef: null,
      suggestions: [],
      allSuggestions: [],
      sidebarOpen: false
    }
  },
  computed: {
    ...mapGetters(['avatar']),
    spaceOptionLabel() {
      return (space) => `${space.spaceName} (${space.docCount || 0} 篇)`
    },
    selectedSpaceLabel() {
      if (this.selectedSpaceId === ALL_SPACES_ID) {
        return '全部知识库'
      }
      const space = this.spaces.find(s => s.id === this.selectedSpaceId)
      return space ? space.spaceName : '未选择知识库'
    },
    allSpacesOptionLabel() {
      const total = this.spaces.reduce((sum, space) => sum + (space.docCount || 0), 0)
      return `全部知识库 (${total} 篇)`
    }
  },
  created() {
    this.bootstrap()
  },
  methods: {
    bootstrap() {
      getChatStatus().then(res => {
        this.aiEngineReady = !!(res.data && (res.data.aiEngineReady || res.data.difyReady))
      })
      listChatSpaces().then(res => {
        this.spaces = res.data || []
        if (this.$route.query.spaceId != null && this.$route.query.spaceId !== '') {
          this.selectedSpaceId = Number(this.$route.query.spaceId)
        } else if (this.spaces.length) {
          this.selectedSpaceId = ALL_SPACES_ID
        }
      })
      listChatSessions().then(res => { this.sessions = res.data || [] })
      this.loadSuggestions()
      if (this.$route.query.sessionId) {
        this.loadSession(Number(this.$route.query.sessionId))
      }
      const q = this.$route.query.q
      if (q) {
        this.input = q
        this.$nextTick(() => this.send())
      }
    },
    loadSuggestions() {
      listChatSuggestions({ limit: 12 }).then(res => {
        this.allSuggestions = res.data || []
        this.suggestions = this.pickRandomSuggestions(this.allSuggestions)
      }).catch(() => {
        this.allSuggestions = []
        this.suggestions = []
      })
    },
    refreshSuggestions() {
      this.suggestions = this.pickRandomSuggestions(this.allSuggestions)
    },
    pickRandomSuggestions(list) {
      const pool = [...list]
      for (let i = pool.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1))
        ;[pool[i], pool[j]] = [pool[j], pool[i]]
      }
      if (!pool.length) return []
      return pool.slice(0, Math.min(3, pool.length))
    },
    newSession() {
      if (this.selectedSpaceId == null) {
        this.$message.warning('请先选择知识库')
        return
      }
      createChatSession({ spaceId: this.selectedSpaceId, title: '新会话' }).then(res => {
        this.sessionId = res.data.id
        this.messages = []
        this.activeReferences = []
        listChatSessions().then(r => { this.sessions = r.data || [] })
      })
    },
    removeSession(id) {
      this.$confirm('确定删除该会话吗？', '提示', { type: 'warning' }).then(() => {
        deleteChatSession(id).then(() => {
          if (this.sessionId === id) {
            this.sessionId = null
            this.messages = []
            this.activeReferences = []
          }
          listChatSessions().then(r => { this.sessions = r.data || [] })
        })
      }).catch(() => {})
    },
    loadSession(id) {
      this.sessionId = id
      this.sidebarOpen = false
      getChatSession(id).then(res => {
        const session = res.data.session
        if (session && session.spaceId != null) {
          this.selectedSpaceId = session.spaceId
        }
        const list = res.data.messages || []
        this.messages = []
        list.forEach(item => {
          const m = item.message
          this.messages.push({ role: 'user', content: m.questionContent })
          this.messages.push({
            role: 'assistant',
            content: m.answerContent,
            messageId: m.id,
            references: item.references || []
          })
        })
        const last = list[list.length - 1]
        this.activeReferences = last ? (last.references || []) : []
        this.$nextTick(() => this.scrollToBottom())
      })
    },
    useSuggestion(text) {
      this.input = this.displayQuestion(text)
      this.send()
    },
    displayQuestion(text) {
      return cleanQuestionText(text)
    },
    shortSourceLabel(item) {
      return sourceTypeLabel(item.sourceType)
    },
    answerParagraphs(text) {
      return formatAnswerParagraphs(text)
    },
    displayQuote(text) {
      const value = formatAiAnswer(text || '')
      return value || '暂无摘要'
    },
    handleEnter(e) {
      if (!e.shiftKey) {
        e.preventDefault()
        this.send()
      }
    },
    send() {
      const text = this.displayQuestion(this.input)
      if (!text || this.selectedSpaceId == null) return
      if (!this.aiEngineReady) {
        this.$message.warning('请先配置 AI 引擎')
        return
      }
      this.messages.push({ role: 'user', content: text })
      this.input = ''
      this.sending = true
      this.$nextTick(() => this.scrollToBottom())
      sendChat({ question: text, spaceId: this.selectedSpaceId, sessionId: this.sessionId }).then(res => {
        const data = res.data || {}
        this.sessionId = data.sessionId
        this.activeReferences = data.references || []
        this.messages.push({
          role: 'assistant',
          content: data.answer,
          messageId: data.messageId,
          references: data.references || []
        })
        listChatSessions().then(r => { this.sessions = r.data || [] })
        this.$nextTick(() => this.scrollToBottom())
      }).catch(err => {
        this.$message.error((err && err.msg) || '发送失败，请稍后重试')
      }).finally(() => { this.sending = false })
    },
    showMessageReferences(msg) {
      this.activeReferences = msg.references || []
    },
    scrollToBottom() {
      const box = this.$refs.messageBox
      if (box) box.scrollTop = box.scrollHeight
    },
    formatScore(score) {
      const num = Number(score)
      if (Number.isNaN(num)) return score
      return num <= 1 ? `${Math.round(num * 100)}%` : `${Math.round(num)}%`
    },
    openRefDetail(ref) {
      this.currentRef = ref
      const refId = ref.referenceId || ref.id
      if (refId) {
        getReferenceDetail(refId).then(res => {
          this.refDetail = res.data
          this.refDialogVisible = true
        })
      } else {
        this.refDetail = { ...ref, canView: ref.canView !== false }
        this.refDialogVisible = true
      }
    },
    viewOriginal() {
      const docId = this.refDetail && this.refDetail.documentId
      if (!this.refDetail || !this.refDetail.canView) {
        this.$message.warning('您暂无该文档的查看权限')
        return
      }
      if (this.refDetail.fileUrl) {
        window.open(process.env.VUE_APP_BASE_API + this.refDetail.fileUrl, '_blank')
        return
      }
      if (docId) {
        viewChatDocument(docId).then(res => {
          const doc = res.data
          if (doc.fileUrl) {
            window.open(process.env.VUE_APP_BASE_API + doc.fileUrl, '_blank')
          }
        }).catch(err => {
          this.$message.error((err && err.msg) || '无权查看该文档')
        })
      }
    },
    feedback(msg, type) {
      submitChatFeedback({
        messageId: msg.messageId,
        feedbackType: type === 'useful' ? 'useful' : type,
        content: msg.content,
        spaceId: this.selectedSpaceId
      }).then(() => {
        this.$message.success(type === 'useful' ? '感谢反馈' : '已提交至问题反馈')
        if (type !== 'useful') this.$router.push('/kb/feedback/pendingIssue')
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.kb-chat-page {
  min-height: calc(100vh - 57px);
  padding: 16px 20px 20px;
  background:
    radial-gradient(circle at top left, rgba(37, 99, 235, 0.06), transparent 30%),
    #f8fafc;
}

.kb-chat-shell {
  display: grid;
  grid-template-columns: 260px minmax(0, 1fr) 300px;
  gap: 16px;
  max-width: 1440px;
  height: calc(100vh - 93px);
  margin: 0 auto;
}

.kb-chat-sidebar,
.kb-chat-refpanel,
.kb-chat-main {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(15, 23, 42, 0.04);
  overflow: hidden;
}

.kb-chat-sidebar {
  display: flex;
  flex-direction: column;
  padding: 18px 16px;
}

.kb-chat-sidebar__block {
  margin-bottom: 18px;

  &--grow {
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
    margin-bottom: 0;
  }
}

.kb-chat-sidebar__label {
  display: block;
  margin-bottom: 8px;
  font-size: 12px;
  font-weight: 600;
  color: #6b7280;
  letter-spacing: 0.02em;
}

.kb-chat-space-select {
  width: 100%;
}

.kb-chat-sidebar__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.kb-chat-sidebar__action {
  border: none;
  background: #eff6ff;
  color: #2563eb;
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 999px;
  cursor: pointer;

  &:hover {
    background: #dbeafe;
  }
}

.kb-chat-session-list {
  flex: 1;
  overflow-y: auto;
  padding-right: 2px;
}

.kb-chat-sidebar__empty {
  font-size: 13px;
  color: #9ca3af;
  line-height: 1.6;
  padding: 8px 4px;
}

.kb-chat-session {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 6px;

  &.is-active .kb-chat-session__btn {
    background: #eff6ff;
    color: #2563eb;
    border-color: #bfdbfe;
  }
}

.kb-chat-session__btn {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border: 1px solid transparent;
  border-radius: 10px;
  background: #f9fafb;
  cursor: pointer;
  font-size: 13px;
  color: #374151;
  text-align: left;

  span {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &:hover {
    background: #f3f4f6;
  }
}

.kb-chat-session__del {
  border: none;
  background: transparent;
  color: #9ca3af;
  cursor: pointer;
  padding: 6px;
  border-radius: 8px;

  &:hover {
    color: #ef4444;
    background: #fef2f2;
  }
}

.kb-chat-main {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.kb-chat-main__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 22px;
  border-bottom: 1px solid #f3f4f6;

  h2 {
    margin: 0 0 4px;
    font-size: 18px;
    font-weight: 600;
    color: #111827;
  }

  p {
    margin: 0;
    font-size: 13px;
    color: #6b7280;
  }
}

.kb-chat-main__top-left {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.kb-chat-sidebar-toggle {
  display: none;
  width: 38px;
  height: 38px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  background: #fff;
  color: #374151;
  cursor: pointer;
  flex-shrink: 0;

  i {
    font-size: 18px;
  }
}

.kb-chat-status {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  background: #fff7ed;
  color: #c2410c;
  white-space: nowrap;

  &.is-ready {
    background: #ecfdf5;
    color: #059669;
  }
}

.kb-chat-alert {
  margin: 12px 20px 0;
}

.kb-chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px 22px;
}

.kb-chat-welcome {
  max-width: 520px;
  margin: 48px auto 0;
  text-align: center;

  &__icon svg {
    width: 72px;
    height: 72px;
    margin-bottom: 16px;
  }

  h3 {
    margin: 0 0 8px;
    font-size: 22px;
    color: #111827;
  }

  p {
    margin: 0 0 20px;
    font-size: 14px;
    color: #6b7280;
    line-height: 1.6;
  }
}

.kb-chat-suggestions-wrap {
  width: 100%;
  max-width: 520px;
}

.kb-chat-suggestions__head {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-bottom: 12px;
  font-size: 13px;
  color: #6b7280;
}

.kb-chat-suggestions__refresh {
  padding: 2px 8px;
  border: none;
  border-radius: 999px;
  background: transparent;
  color: #2563eb;
  font-size: 12px;
  cursor: pointer;
  transition: background 0.15s ease;

  &:hover {
    background: #eff6ff;
  }
}

.kb-chat-suggestions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.kb-chat-suggestion {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  border: 1px solid #e5e7eb;
  background: #fff;
  border-radius: 12px;
  padding: 12px 14px;
  cursor: pointer;
  text-align: left;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
  animation: kb-chat-suggestion-in 0.4s ease both;

  &__text {
    flex: 1;
    min-width: 0;
    font-size: 14px;
    line-height: 1.5;
    color: #374151;
    word-break: break-word;
  }

  &__tag {
    flex-shrink: 0;
    padding: 2px 8px;
    border-radius: 999px;
    background: #eff6ff;
    color: #2563eb;
    font-size: 11px;
    font-weight: 600;
  }

  &:hover {
    border-color: #93c5fd;
    box-shadow: 0 4px 14px rgba(37, 99, 235, 0.08);

    .kb-chat-suggestion__text {
      color: #2563eb;
    }
  }
}

@keyframes kb-chat-suggestion-in {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.kb-chat-row {
  display: flex;
  gap: 12px;
  margin-bottom: 18px;

  &.user {
    flex-direction: row-reverse;

    .kb-chat-row__content {
      align-items: flex-end;
    }
  }
}

.kb-chat-row__avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  flex-shrink: 0;

  &--ai {
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #2563eb, #3b82f6);
    color: #fff;
    font-size: 12px;
    font-weight: 700;
  }

  &--user {
    object-fit: cover;
    border: 2px solid #eff6ff;
  }
}

.kb-chat-row__content {
  display: flex;
  flex-direction: column;
  max-width: min(78%, 720px);
}

.kb-chat-bubble {
  padding: 14px 16px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.7;

  &.user {
    background: linear-gradient(135deg, #2563eb, #1d4ed8);
    color: #fff;
    border-bottom-right-radius: 6px;
  }

  &.assistant {
    background: #f8fafc;
    color: #374151;
    border: 1px solid #eef0f3;
    border-bottom-left-radius: 6px;
  }

  &__text {
    word-break: break-word;

    p {
      margin: 0;

      & + p {
        margin-top: 10px;
      }
    }

    &--user {
      white-space: pre-wrap;
    }
  }

  &__refs {
    margin-top: 10px;

    button {
      border: none;
      background: #eff6ff;
      color: #2563eb;
      font-size: 12px;
      font-weight: 600;
      padding: 6px 10px;
      border-radius: 999px;
      cursor: pointer;

      &:hover {
        background: #dbeafe;
      }
    }
  }

  &__feedback {
    margin-top: 12px;
    padding-top: 12px;
    border-top: 1px solid #e5e7eb;
  }

  &__feedback-label {
    display: block;
    margin-bottom: 8px;
    font-size: 12px;
    color: #9ca3af;
  }

  &--typing {
    display: inline-flex;
    align-items: center;
    gap: 10px;
  }
}

.kb-chat-feedback-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;

  button {
    border: 1px solid #e5e7eb;
    background: #fff;
    color: #6b7280;
    font-size: 12px;
    padding: 5px 10px;
    border-radius: 999px;
    cursor: pointer;

    &:hover {
      border-color: #cbd5e1;
      color: #374151;
    }

    &.is-positive {
      border-color: #bbf7d0;
      background: #ecfdf5;
      color: #059669;
    }
  }
}

.kb-chat-typing {
  display: inline-flex;
  gap: 4px;

  i {
    width: 7px;
    height: 7px;
    border-radius: 50%;
    background: #93c5fd;
    animation: kb-chat-dot 1.2s infinite ease-in-out;

    &:nth-child(2) { animation-delay: 0.15s; }
    &:nth-child(3) { animation-delay: 0.3s; }
  }
}

.kb-chat-typing__text {
  font-size: 13px;
  color: #6b7280;
}

@keyframes kb-chat-dot {
  0%, 80%, 100% { transform: scale(0.7); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

.kb-chat-composer {
  padding: 14px 18px 18px;
  border-top: 1px solid #f3f4f6;
}

.kb-chat-composer__box {
  border: 1px solid #e5e7eb;
  border-radius: 14px;
  padding: 12px 12px 10px;
  background: #fafbfc;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;

  &:focus-within {
    border-color: #93c5fd;
    box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.08);
    background: #fff;
  }

  ::v-deep .el-textarea__inner {
    border: none;
    background: transparent;
    padding: 0;
    box-shadow: none !important;
  }
}

.kb-chat-composer__bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
}

.kb-chat-composer__hint {
  font-size: 12px;
  color: #9ca3af;
}

.kb-chat-send {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border: none;
  border-radius: 999px;
  padding: 8px 18px;
  background: linear-gradient(135deg, #2563eb, #1d4ed8);
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;

  &:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }
}

.kb-chat-refpanel {
  display: flex;
  flex-direction: column;
  padding: 18px 16px;
  min-width: 0;
  overflow-y: auto;
}

.kb-chat-refpanel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;

  h4 {
    margin: 0;
    font-size: 14px;
    font-weight: 600;
    color: #111827;
  }

  span {
    font-size: 12px;
    color: #9ca3af;
  }
}

.kb-chat-refpanel__empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: #9ca3af;
  padding: 24px 12px;

  i {
    font-size: 28px;
    margin-bottom: 10px;
    color: #d1d5db;
  }

  p {
    margin: 0;
    font-size: 13px;
    line-height: 1.6;
  }
}

.kb-chat-ref {
  display: flex;
  gap: 10px;
  padding: 12px;
  margin-bottom: 10px;
  border: 1px solid #eef0f3;
  border-radius: 12px;
  cursor: pointer;
  transition: border-color 0.15s ease, box-shadow 0.15s ease;

  &:hover {
    border-color: #bfdbfe;
    box-shadow: 0 4px 12px rgba(37, 99, 235, 0.06);
  }

  &__index {
    width: 24px;
    height: 24px;
    border-radius: 8px;
    background: #eff6ff;
    color: #2563eb;
    font-size: 12px;
    font-weight: 700;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
  }

  &__body {
    min-width: 0;
    flex: 1;
  }

  &__title {
    font-size: 13px;
    font-weight: 600;
    color: #111827;
    margin-bottom: 4px;
    line-height: 1.4;
  }

  &__score {
    font-size: 11px;
    color: #7c3aed;
    margin-bottom: 4px;
  }

  &__quote {
    font-size: 12px;
    color: #6b7280;
    line-height: 1.5;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}

.kb-ref-dialog p {
  margin: 0 0 10px;
  font-size: 14px;
  line-height: 1.6;

  strong {
    display: inline-block;
    width: 88px;
    color: #6b7280;
    font-weight: 600;
  }
}

.kb-ref-quote {
  margin-top: 12px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 10px;
  font-size: 13px;
  line-height: 1.6;

  strong {
    display: block;
    margin-bottom: 6px;
    color: #374151;
  }
}

@media (max-width: 1100px) {
  .kb-chat-shell {
    grid-template-columns: 220px minmax(0, 1fr);
  }

  .kb-chat-refpanel {
    display: none;
  }
}

@media (max-width: 768px) {
  .kb-chat-page {
    padding: 8px;
    min-height: calc(100vh - 53px);
  }

  .kb-chat-shell {
    position: relative;
    grid-template-columns: 1fr;
    height: calc(100vh - 69px);
    min-height: calc(100vh - 69px);
    gap: 0;
  }

  .kb-chat-sidebar {
    position: absolute;
    z-index: 20;
    top: 0;
    left: 0;
    bottom: 0;
    width: min(300px, 88vw);
    max-height: none;
    transform: translateX(-105%);
    transition: transform 0.25s ease;
    box-shadow: 8px 0 32px rgba(15, 23, 42, 0.12);
  }

  .kb-chat-shell--sidebar-open .kb-chat-sidebar {
    transform: translateX(0);
  }

  .kb-chat-shell--sidebar-open::before {
    content: '';
    position: absolute;
    inset: 0;
    z-index: 10;
    background: rgba(15, 23, 42, 0.35);
  }

  .kb-chat-sidebar-toggle {
    display: inline-flex;
    align-items: center;
    justify-content: center;
  }

  .kb-chat-main {
    min-height: 0;
    height: 100%;
  }

  .kb-chat-main__top {
    padding: 14px 16px;
    align-items: flex-start;
  }

  .kb-chat-main__top-left p {
    font-size: 12px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    max-width: 52vw;
  }

  .kb-chat-status {
    font-size: 11px;
    padding: 5px 8px;
  }

  .kb-chat-row__content {
    max-width: 88%;
  }

  .kb-chat-composer {
    padding: 12px;
  }
}
</style>
