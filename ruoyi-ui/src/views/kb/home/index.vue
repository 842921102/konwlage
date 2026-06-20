<template>
  <div class="kb-home" :class="{ 'kb-home--centered': !showResults }">
    <div class="kb-home__hero">
      <div class="kb-home__logo">
        <img v-if="logoUrl" :src="logoUrl" alt="logo" class="kb-home__logo-img">
        <svg v-else viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
          <rect width="48" height="48" rx="12" fill="#2563EB"/>
          <path d="M14 18h20M14 24h14M14 30h18" stroke="#fff" stroke-width="2.5" stroke-linecap="round"/>
          <circle cx="34" cy="30" r="4" fill="#93C5FD"/>
        </svg>
      </div>
      <h1 class="kb-home__title">{{ systemName }}</h1>
      <p class="kb-home__desc">搜索企业内部文件、知识和历史问答，也可以直接向 AI 提问</p>

      <div class="kb-home__search">
        <div class="kb-home__search-input">
          <i class="el-icon-search" />
          <input
            v-model="keyword"
            type="text"
            placeholder="搜索文件、知识、问题，或直接向 AI 提问"
            @keydown.enter="handleSearch"
          >
        </div>
        <div class="kb-home__search-bar">
          <div class="kb-home__filters">
            <button v-for="t in searchTypes" :key="t.value" type="button"
              class="kb-chip" :class="{ active: searchType === t.value }" @click="searchType = t.value">{{ t.label }}</button>
            <button type="button" class="kb-chip" @click="showKbPicker = true">
              <i class="el-icon-folder-opened" /> {{ selectedSpaceName }}
            </button>
          </div>
          <div class="kb-home__search-actions">
            <button type="button" class="kb-btn kb-btn--ghost" @click="handleSearch">搜索</button>
            <button type="button" class="kb-btn kb-btn--primary" @click="handleAiAsk">AI 提问</button>
          </div>
        </div>
      </div>

      <div v-if="showResults" v-loading="searching" class="kb-home__results">
        <template v-if="searchTotal > 0">
          <div v-if="resultData.documents && resultData.documents.length" class="kb-result-group">
            <h4>文档</h4>
            <div v-for="item in resultData.documents" :key="'d' + item.id" class="kb-result-item">
              <div class="kb-result-item__title">{{ item.docName || item.title }}</div>
              <div class="kb-result-item__meta">
                {{ item.spaceName }} · {{ item.docType }} · {{ item.updateTime }}
                · <el-tag size="mini">{{ publishLabel(item.publishStatus) }}</el-tag>
              </div>
              <el-button type="text" size="mini" @click="viewDoc(item)">查看</el-button>
            </div>
          </div>
          <div v-if="resultData.faqs && resultData.faqs.length" class="kb-result-group">
            <h4>FAQ</h4>
            <div v-for="item in resultData.faqs" :key="'f' + item.id" class="kb-result-item">
              <div class="kb-result-item__title">{{ displayQuestion(item.question || item.title) }}</div>
              <div class="kb-result-item__meta">{{ item.spaceName }} · {{ displaySummary(item.answerSummary) }}</div>
              <el-button type="text" size="mini" @click="viewFaq(item)">查看</el-button>
            </div>
          </div>
          <div v-if="resultData.chats && resultData.chats.length" class="kb-result-group">
            <h4>历史问答</h4>
            <div v-for="item in resultData.chats" :key="'c' + item.id" class="kb-result-item">
              <div class="kb-result-item__title">{{ displayQuestion(item.question || item.title) }}</div>
              <div class="kb-result-item__meta">
                {{ item.createTime }} · 引用 {{ item.refCount || 0 }} 条 · {{ displaySummary(item.answerSummary) }}
              </div>
              <el-button type="text" size="mini" @click="viewSession(item)">查看会话</el-button>
            </div>
          </div>
        </template>
        <div v-else-if="!searching" class="kb-no-result">
          <p>未找到相关内容，您可以：</p>
          <div class="kb-no-result__actions">
            <el-button type="primary" size="small" @click="handleAiAsk">向 AI 提问</el-button>
            <el-button size="small" @click="submitSuggestion">提交知识补充建议</el-button>
          </div>
        </div>
      </div>

      <div v-if="suggestions.length" class="kb-home-recommend">
        <div class="kb-home-recommend__head">
          <span class="kb-home-recommend__icon" aria-hidden="true">
            <svg viewBox="0 0 16 16" fill="none"><path d="M8 1.5l1.2 3.6L13 6.3l-3 2.2 1.1 3.5L8 10.2l-3.1 1.8 1.1-3.5-3-2.2 3.8-1.2L8 1.5z" fill="currentColor" opacity=".9"/></svg>
          </span>
          <span>试试这些问题</span>
          <button type="button" class="kb-home-recommend__refresh" @click="refreshSuggestions">换一批</button>
        </div>
        <div class="kb-home-recommend__chips">
          <button
            v-for="(item, i) in suggestions"
            :key="`${item.question}-${i}`"
            type="button"
            class="kb-home-recommend__chip"
            :style="{ animationDelay: `${i * 60}ms` }"
            @click="fillSuggestion(item)"
          >
            {{ displayQuestion(item.question) }}
          </button>
        </div>
      </div>

      <div class="kb-home__columns">
        <div class="kb-home__section kb-home__section--card">
          <h3>最近更新文档</h3>
          <ul class="kb-home__list">
            <li v-for="doc in recentDocs" :key="doc.id">
              <span>{{ doc.docName }}</span>
              <span>{{ doc.updateTime }}</span>
            </li>
            <li v-if="!recentDocs.length" class="kb-home__empty">暂无文档</li>
          </ul>
        </div>
        <div class="kb-home__section kb-home__section--card">
          <h3>常用知识空间</h3>
          <ul class="kb-home__list">
            <li v-for="space in spaces" :key="space.id">
              <router-link :to="'/kb/knowledge/space'">{{ space.spaceName }} ({{ space.docCount || 0 }})</router-link>
            </li>
            <li v-if="!spaces.length" class="kb-home__empty">暂无知识空间</li>
          </ul>
        </div>
      </div>
    </div>

    <el-dialog title="选择知识库" :visible.sync="showKbPicker" width="420px" append-to-body>
      <el-radio-group v-model="selectedSpaceId" class="kb-picker-list">
        <el-radio :label="null">全部知识库</el-radio>
        <el-radio v-for="space in spaces" :key="space.id" :label="space.id">{{ space.spaceName }} ({{ space.docCount || 0 }})</el-radio>
      </el-radio-group>
      <span slot="footer">
        <el-button @click="showKbPicker = false">取消</el-button>
        <el-button type="primary" @click="showKbPicker = false">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getHomeData, getDocumentDetail } from '@/api/kb/portal'
import { kbSearch, submitSearchSuggestion } from '@/api/kb/mvp'
import { cleanQuestionText, formatAiAnswer } from '@/utils/kbText'

export default {
  name: 'KbHome',
  data() {
    return {
      keyword: '',
      searchType: 'all',
      searchTypes: [
        { label: '全部', value: 'all' },
        { label: '文档', value: 'document' },
        { label: 'FAQ', value: 'faq' },
        { label: '历史问答', value: 'chat' },
        { label: 'AI 提问', value: 'ai' }
      ],
      systemName: '企业私有化 AI 知识库',
      logoUrl: '',
      showKbPicker: false,
      selectedSpaceId: null,
      showResults: false,
      searching: false,
      resultData: { documents: [], faqs: [], chats: [] },
      searchTotal: 0,
      recentDocs: [],
      spaces: [],
      allSuggestions: [],
      suggestions: []
    }
  },
  computed: {
    selectedSpaceName() {
      if (!this.selectedSpaceId) return '全部知识库'
      const space = this.spaces.find(s => s.id === this.selectedSpaceId)
      return space ? space.spaceName : '选择知识库'
    }
  },
  created() {
    getHomeData().then(res => {
      const data = res.data || {}
      this.systemName = data.systemName || this.systemName
      this.logoUrl = data.logoUrl || ''
      this.spaces = data.spaces || []
      this.recentDocs = data.recentDocs || []
      this.allSuggestions = data.suggestions || []
      this.suggestions = this.pickRandomSuggestions(this.allSuggestions)
    })
  },
  methods: {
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
      const target = pool.length >= 6 ? (Math.random() < 0.5 ? 5 : 6) : Math.min(pool.length, 6)
      return pool.slice(0, target)
    },
    publishLabel(s) {
      return { draft: '草稿', pending: '待审核', published: '已发布', disabled: '已停用', expired: '已过期' }[s] || s
    },
    fillSuggestion(item) {
      const q = this.displayQuestion(item.question)
      if (!q) return
      this.keyword = q
      this.showResults = false
      if (item.spaceId) {
        this.selectedSpaceId = item.spaceId
      }
      this.$nextTick(() => {
        const input = this.$el.querySelector('.kb-home__search-input input')
        if (input) input.focus()
      })
    },
    displayQuestion(text) {
      return cleanQuestionText(text)
    },
    displaySummary(text) {
      const value = formatAiAnswer(text || '')
      if (!value) return ''
      return value.length > 80 ? `${value.slice(0, 80)}…` : value
    },
    handleSearch() {
      const q = this.keyword.trim()
      if (!q) return
      if (this.searchType === 'ai') {
        this.handleAiAsk()
        return
      }
      this.showResults = true
      this.searching = true
      kbSearch({ keyword: q, spaceId: this.selectedSpaceId, searchType: this.searchType }).then(res => {
        const data = res.data || {}
        if (data.redirect === 'chat') {
          this.handleAiAsk()
          return
        }
        this.resultData = data
        this.searchTotal = data.total || 0
      }).finally(() => { this.searching = false })
    },
    handleAiAsk() {
      const q = this.keyword.trim()
      if (!q) {
        this.$message.warning('请输入问题')
        return
      }
      this.$router.push({ path: '/kb/chat', query: { q, spaceId: this.selectedSpaceId } })
    },
    submitSuggestion() {
      submitSearchSuggestion({ keyword: this.keyword.trim(), spaceId: this.selectedSpaceId }).then(() => {
        this.$message.success('已提交知识补充建议，管理员将尽快处理')
      })
    },
    viewDoc(item) {
      getDocumentDetail(item.id).then(res => {
        const doc = res.data
        if (doc.fileUrl) {
          window.open(process.env.VUE_APP_BASE_API + doc.fileUrl, '_blank')
        } else {
          this.$alert(`文档：${doc.docName}`, '文档详情')
        }
      }).catch(err => {
        this.$message.error((err && err.msg) || '无权查看该文档')
      })
    },
    viewFaq(item) {
      this.$alert(item.answer || item.answerSummary, item.question || item.title)
    },
    viewSession(item) {
      if (item.sessionId) {
        this.$router.push({ path: '/kb/chat', query: { sessionId: item.sessionId } })
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.kb-home { min-height: calc(100vh - 57px); padding: 48px 24px 64px; background: #fafbfc; box-sizing: border-box; }
.kb-home__hero { max-width: 900px; margin: 0 auto; text-align: center; }
.kb-home__logo { display: flex; justify-content: center; margin-bottom: 20px; svg, .kb-home__logo-img { width: 56px; height: 56px; border-radius: 12px; } }
.kb-home__title { margin: 0 0 12px; font-size: 32px; font-weight: 600; color: #111827; }
.kb-home__desc { margin: 0 0 32px; font-size: 15px; line-height: 1.6; color: #6b7280; }
.kb-home__search { text-align: left; background: #fff; border: 1px solid #e5e7eb; border-radius: 16px; box-shadow: 0 8px 30px rgba(17,24,39,.06); padding: 16px; }
.kb-home__search-input { display: flex; align-items: center; gap: 10px; padding: 4px 8px 12px; border-bottom: 1px solid #f3f4f6;
  i { color: #9ca3af; font-size: 18px; }
  input { flex: 1; border: none; outline: none; font-size: 16px; background: transparent; }
}
.kb-home__search-bar { display: flex; align-items: center; justify-content: space-between; gap: 12px; padding-top: 12px; flex-wrap: wrap; }
.kb-home__filters { display: flex; flex-wrap: wrap; gap: 8px; }
.kb-home__search-actions { display: flex; gap: 8px; }
.kb-chip { display: inline-flex; align-items: center; gap: 4px; padding: 8px 12px; border: 1px solid #e5e7eb; border-radius: 999px; background: #fff; font-size: 13px; cursor: pointer;
  &.active { background: #eff6ff; border-color: #2563eb; color: #2563eb; }
}
.kb-btn { padding: 9px 18px; border-radius: 999px; font-size: 14px; cursor: pointer; border: 1px solid transparent;
  &--ghost { background: #fff; border-color: #e5e7eb; }
  &--primary { background: #2563eb; color: #fff; }
}
.kb-home__results { margin-top: 20px; text-align: left; background: #fff; border: 1px solid #e5e7eb; border-radius: 12px; padding: 16px; }
.kb-result-group { margin-bottom: 16px; h4 { margin: 0 0 8px; font-size: 14px; color: #374151; } }
.kb-result-item { padding: 12px 0; border-bottom: 1px solid #f3f4f6; &__title { font-size: 14px; color: #111827; margin-bottom: 4px; } &__meta { font-size: 12px; color: #9ca3af; margin-bottom: 4px; } }
.kb-no-result { text-align: center; padding: 24px; color: #6b7280; &__actions { margin-top: 12px; display: flex; gap: 8px; justify-content: center; } }
.kb-home__section { margin-top: 28px; text-align: left; h3 { margin: 0 0 12px; font-size: 15px; font-weight: 600; color: #374151; }
  &--card { background: #fff; border: 1px solid #e5e7eb; border-radius: 12px; padding: 16px 18px; }
}
.kb-home__columns { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-top: 8px; }
.kb-home-recommend {
  margin-top: 22px;
  text-align: center;

  &__head {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    margin-bottom: 14px;
    font-size: 13px;
    color: #6b7280;
  }

  &__icon {
    display: inline-flex;
    width: 16px;
    height: 16px;
    color: #2563eb;
  }

  &__refresh {
    margin-left: 2px;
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

  &__chips {
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    gap: 10px;
  }

  &__chip {
    display: inline-block;
    max-width: min(100%, 380px);
    padding: 10px 18px;
    border: 1px solid #e8ecf1;
    border-radius: 999px;
    background: rgba(255, 255, 255, 0.85);
    font-size: 13px;
    line-height: 1.45;
    color: #374151;
    cursor: pointer;
    text-align: center;
    transition: border-color 0.2s ease, color 0.2s ease, transform 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
    box-shadow: 0 1px 3px rgba(15, 23, 42, 0.04);
    animation: kb-recommend-chip-in 0.4s ease both;

    &:hover {
      border-color: #93c5fd;
      color: #2563eb;
      background: #fff;
      transform: translateY(-2px);
      box-shadow: 0 6px 16px rgba(37, 99, 235, 0.1);
    }
  }
}

@keyframes kb-recommend-chip-in {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.kb-home__chips { display: flex; flex-wrap: wrap; gap: 10px; justify-content: center; }
.kb-suggestion { padding: 10px 16px; border: 1px solid #e5e7eb; border-radius: 999px; background: #fff; font-size: 13px; cursor: pointer; }
.kb-home__list { list-style: none; padding: 0; margin: 0;
  li { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid #f3f4f6; font-size: 14px;
    span:last-child { color: #9ca3af; font-size: 12px; }
    a { color: #2563eb; text-decoration: none; }
  }
}
.kb-home__empty { color: #9ca3af; justify-content: center !important; }
.kb-picker-list { display: flex; flex-direction: column; gap: 12px; }
@media (max-width: 768px) {
  .kb-home {
    display: flex;
    flex-direction: column;
    padding: 16px;
    min-height: calc(100vh - 53px - 56px - env(safe-area-inset-bottom, 0px));
    box-sizing: border-box;
  }

  .kb-home--centered {
    justify-content: center;
  }

  .kb-home__hero {
    width: 100%;
  }

  .kb-home__title {
    font-size: 24px;
  }

  .kb-home__desc {
    font-size: 14px;
    margin-bottom: 24px;
  }

  .kb-home__search {
    padding: 12px;
    border-radius: 14px;
  }

  .kb-home__search-input input {
    font-size: 16px;
  }

  .kb-home__search-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .kb-home__search-actions {
    width: 100%;

    .kb-btn {
      flex: 1;
      text-align: center;
    }
  }

  .kb-home__filters {
    width: 100%;
  }

  .kb-home__columns {
    display: none;
  }

  .kb-home-recommend__chip {
    max-width: 100%;
    font-size: 12px;
    padding: 9px 14px;
  }

  .kb-no-result__actions {
    flex-direction: column;
    align-items: stretch;
  }
}

@media (max-width: 480px) {
  .kb-home__title {
    font-size: 22px;
  }

  .kb-chip {
    font-size: 12px;
    padding: 7px 10px;
  }
}
</style>
