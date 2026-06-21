<template>
  <div v-loading="loading" class="kb-analysis-dashboard">
    <header class="kb-module-hub__hero kb-module-hub--violet">
      <div class="kb-module-hub__hero-inner">
        <div class="kb-module-hub__hero-text">
          <span class="kb-module-hub__badge">Data Insights</span>
          <h1>数据分析</h1>
          <p>洞察知识库使用、问答质量与知识缺口，辅助持续优化企业知识资产。</p>
        </div>
        <div class="kb-analysis-dashboard__hero-actions">
          <el-button round icon="el-icon-refresh" :loading="loading" @click="loadData">刷新数据</el-button>
        </div>
      </div>
      <el-alert
        v-if="stats.scoped"
        class="kb-analysis-dashboard__scope-alert"
        title="当前仅展示您有查看权限的知识空间统计数据"
        type="info"
        :closable="false"
        show-icon
      />
    </header>

    <div class="kb-analysis-dashboard__body">
      <section class="kb-analysis-dashboard__kpi">
        <div
          v-for="item in kpiCards"
          :key="item.key"
          class="kb-analysis-kpi"
          :class="'kb-analysis-kpi--' + item.tone"
        >
          <div class="kb-analysis-kpi__head">
            <div class="kb-analysis-kpi__icon"><i :class="item.icon" /></div>
            <span v-if="item.extra" class="kb-analysis-kpi__trend">{{ item.extra }}</span>
          </div>
          <strong>{{ displayValue(item.key, item.suffix) }}</strong>
          <span>{{ item.label }}</span>
        </div>
      </section>

      <section class="kb-analysis-dashboard__quality">
        <div v-for="item in qualityCards" :key="item.key" class="kb-analysis-quality">
          <div :ref="item.ref" class="kb-analysis-quality__chart" />
          <div class="kb-analysis-quality__meta">
            <h3>{{ item.label }}</h3>
            <p>{{ item.desc }}</p>
          </div>
        </div>
      </section>

      <section class="kb-analysis-dashboard__charts">
        <article class="kb-analysis-panel">
          <div class="kb-analysis-panel__head">
            <h3>高频问题 TOP10</h3>
            <span>按提问次数排序</span>
          </div>
          <div class="kb-analysis-panel__body">
            <div ref="questionChart" class="kb-analysis-panel__chart" />
          </div>
        </article>

        <article class="kb-analysis-panel">
          <div class="kb-analysis-panel__head">
            <h3>文档引用热度</h3>
            <span>AI 回答引用次数</span>
          </div>
          <div class="kb-analysis-panel__body">
            <div ref="documentChart" class="kb-analysis-panel__chart" />
          </div>
        </article>
      </section>

      <section class="kb-analysis-dashboard__panels">
        <article class="kb-analysis-panel">
          <div class="kb-analysis-panel__head">
            <h3>知识空间使用</h3>
            <span>文档与提问分布</span>
          </div>
          <div class="kb-analysis-panel__body">
            <div ref="spaceChart" class="kb-analysis-panel__chart" />
          </div>
        </article>

        <article class="kb-analysis-panel">
          <div class="kb-analysis-panel__head">
            <h3>知识缺口</h3>
            <span>需补充的知识盲点</span>
          </div>
          <div class="kb-analysis-panel__body">
            <ul v-if="gapList.length" class="kb-analysis-rank">
              <li v-for="(item, index) in gapList" :key="index">
                <span class="kb-analysis-rank__index">{{ index + 1 }}</span>
                <div class="kb-analysis-rank__main">
                  <p class="kb-analysis-rank__title">{{ item.question || '—' }}</p>
                  <p class="kb-analysis-rank__meta">
                    <span class="kb-analysis-gap__tag">{{ sourceLabel(item.sourceType) }}</span>
                    · {{ item.spaceName || '未知空间' }}
                  </p>
                  <div class="kb-analysis-rank__bar">
                    <i :style="{ width: gapBarWidth(item.occurrenceCount) }" />
                  </div>
                </div>
                <span class="kb-analysis-rank__value">{{ item.occurrenceCount || 0 }} 次</span>
              </li>
            </ul>
            <div v-else class="kb-module-hub__empty">暂无知识缺口数据</div>
          </div>
        </article>
      </section>

      <section v-if="analysisLinks.length" class="kb-analysis-dashboard__links">
        <h3>详细报表</h3>
        <div class="kb-analysis-dashboard__link-grid">
          <router-link v-for="item in analysisLinks" :key="item.path" :to="item.path" class="kb-analysis-dashboard__link">
            <span>{{ item.title }}</span>
            <small>{{ item.desc }}</small>
          </router-link>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { debounce } from '@/utils'
import { getAnalysisOverview } from '@/api/kb/mvp'
import { mapGetters } from 'vuex'
import { filterItemsByAccessibleRoutes } from '@/utils/kbPortalNav'

const ANALYSIS_LINKS = [
  { title: '高频问题', path: '/kb/analysis/hotQuestion', desc: '提问次数 TOP 榜' },
  { title: '知识缺口', path: '/kb/analysis/knowledgeGap', desc: '待补充的知识点' },
  { title: '文档热度', path: '/kb/analysis/hotDocument', desc: '被引用最多的文档' },
  { title: '使用统计', path: '/kb/analysis/usage', desc: '整体使用情况' },
  { title: '用户满意率', path: '/kb/analysis/satisfaction', desc: '低分反馈分析' }
]

const SOURCE_LABELS = {
  no_reference: '无引用回答',
  low_score: '低满意回答',
  search_miss: '搜索未命中',
  feedback: '员工反馈',
  chat: 'AI 问答'
}

export default {
  name: 'KbAnalysisIndex',
  data() {
    return {
      loading: true,
      stats: {},
      charts: {},
      resizeHandler: null,
      kpiCards: [
        { key: 'spaceCount', label: '知识空间', icon: 'el-icon-folder-opened', tone: 'blue' },
        { key: 'documentCount', label: '文档总数', icon: 'el-icon-document', tone: 'indigo', extra: '' },
        { key: 'questionCount', label: '总提问次数', icon: 'el-icon-chat-dot-round', tone: 'violet', extra: '' },
        { key: 'pendingIssueCount', label: '待处理反馈', icon: 'el-icon-warning-outline', tone: 'amber' }
      ],
      qualityCards: [
        { key: 'satisfactionRate', ref: 'satisfactionGauge', label: '用户满意率', desc: '基于问答反馈中「有用」评价占比' },
        { key: 'knowledgeHitRate', ref: 'hitGauge', label: '知识命中率', desc: 'AI 回答成功引用知识库内容的比例' }
      ]
    }
  },
  computed: {
    ...mapGetters(['permission_routes']),
    analysisLinks() {
      return filterItemsByAccessibleRoutes(ANALYSIS_LINKS, this.permission_routes, '/kb/analysis', this.permission_routes)
    },
    gapList() {
      return this.stats.knowledgeGaps || []
    },
    maxGapCount() {
      const counts = this.gapList.map(item => Number(item.occurrenceCount) || 0)
      return Math.max(...counts, 1)
    }
  },
  created() {
    this.loadData()
  },
  mounted() {
    this.resizeHandler = debounce(() => this.resizeCharts(), 120)
    window.addEventListener('resize', this.resizeHandler)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeHandler)
    Object.values(this.charts).forEach(chart => chart && chart.dispose())
    this.charts = {}
  },
  methods: {
    loadData() {
      this.loading = true
      getAnalysisOverview().then(res => {
        this.stats = res.data || {}
        this.kpiCards[1].extra = `已发布 ${this.stats.publishedDocumentCount || 0}`
        this.kpiCards[2].extra = `今日 ${this.stats.todayQuestionCount || 0}`
        this.loading = false
        this.$nextTick(() => {
          this.renderCharts()
        })
      }).catch(() => {
        this.loading = false
      })
    },
    displayValue(key, suffix) {
      const val = this.stats[key]
      if ((key === 'satisfactionRate' || key === 'knowledgeHitRate') && val != null) {
        return `${val}%`
      }
      if (suffix && val != null) return `${val}${suffix}`
      return val != null ? val : 0
    },
    sourceLabel(sourceType) {
      return SOURCE_LABELS[sourceType] || sourceType || '其他'
    },
    gapBarWidth(count) {
      const value = Number(count) || 0
      return `${Math.max(8, Math.round(value / this.maxGapCount * 100))}%`
    },
    renderCharts() {
      this.renderGauge('satisfactionGauge', this.stats.satisfactionRate || 0, '#7c3aed')
      this.renderGauge('hitGauge', this.stats.knowledgeHitRate || 0, '#2563eb')
      this.renderQuestionChart()
      this.renderDocumentChart()
      this.renderSpaceChart()
    },
    getChartRef(name) {
      const ref = this.$refs[name]
      return Array.isArray(ref) ? ref[0] : ref
    },
    renderGauge(refName, value, color) {
      const el = this.getChartRef(refName)
      if (!el) return
      if (this.charts[refName]) this.charts[refName].dispose()
      const chart = echarts.init(el)
      chart.setOption({
        series: [{
          type: 'gauge',
          startAngle: 90,
          endAngle: -270,
          radius: '92%',
          pointer: { show: false },
          progress: {
            show: true,
            overlap: false,
            roundCap: true,
            clip: false,
            itemStyle: { color }
          },
          axisLine: { lineStyle: { width: 10, color: [[1, '#eef2ff']] } },
          splitLine: { show: false },
          axisTick: { show: false },
          axisLabel: { show: false },
          data: [{ value: Number(value) || 0 }],
          detail: {
            valueAnimation: true,
            fontSize: 22,
            fontWeight: 700,
            color: '#111827',
            offsetCenter: [0, 0],
            formatter: '{value}%'
          }
        }]
      })
      this.charts[refName] = chart
    },
    renderQuestionChart() {
      const el = this.getChartRef('questionChart')
      if (!el) return
      if (this.charts.question) this.charts.question.dispose()
      const data = (this.stats.hotQuestions || []).slice(0, 10)
      const chart = echarts.init(el)
      chart.setOption({
        color: ['#7c3aed'],
        grid: { left: 12, right: 12, top: 12, bottom: 0, containLabel: true },
        tooltip: { trigger: 'axis' },
        xAxis: {
          type: 'category',
          data: data.map(item => this.truncate(item.question, 8)),
          axisLabel: { color: '#6b7280', interval: 0, rotate: data.length > 6 ? 24 : 0 }
        },
        yAxis: {
          type: 'value',
          splitLine: { lineStyle: { color: '#f3f4f6' } },
          axisLabel: { color: '#9ca3af' }
        },
        series: [{
          type: 'bar',
          barWidth: 24,
          itemStyle: { borderRadius: [8, 8, 0, 0] },
          data: data.map(item => item.askCount || 0)
        }]
      })
      this.charts.question = chart
    },
    renderDocumentChart() {
      const el = this.getChartRef('documentChart')
      if (!el) return
      if (this.charts.document) this.charts.document.dispose()
      const data = (this.stats.hotDocuments || []).slice(0, 8).reverse()
      const chart = echarts.init(el)
      chart.setOption({
        color: ['#2563eb'],
        grid: { left: 12, right: 24, top: 8, bottom: 8, containLabel: true },
        tooltip: { trigger: 'axis' },
        xAxis: {
          type: 'value',
          splitLine: { lineStyle: { color: '#f3f4f6' } },
          axisLabel: { color: '#9ca3af' }
        },
        yAxis: {
          type: 'category',
          data: data.map(item => this.truncate(item.docName, 14)),
          axisLabel: { color: '#6b7280' }
        },
        series: [{
          type: 'bar',
          barWidth: 16,
          itemStyle: { borderRadius: [0, 8, 8, 0] },
          data: data.map(item => item.refCount || 0)
        }]
      })
      this.charts.document = chart
    },
    renderSpaceChart() {
      const el = this.getChartRef('spaceChart')
      if (!el) return
      if (this.charts.space) this.charts.space.dispose()
      const data = this.stats.usageStats || []
      const chart = echarts.init(el)
      chart.setOption({
        color: ['#7c3aed', '#2563eb'],
        legend: {
          data: ['文档数', '提问数'],
          right: 0,
          top: 0,
          textStyle: { color: '#6b7280' }
        },
        grid: { left: 12, right: 12, top: 36, bottom: 0, containLabel: true },
        tooltip: { trigger: 'axis' },
        xAxis: {
          type: 'category',
          data: data.map(item => this.truncate(item.spaceName, 8)),
          axisLabel: { color: '#6b7280', interval: 0 }
        },
        yAxis: {
          type: 'value',
          splitLine: { lineStyle: { color: '#f3f4f6' } },
          axisLabel: { color: '#9ca3af' }
        },
        series: [
          {
            name: '文档数',
            type: 'bar',
            barWidth: 18,
            itemStyle: { borderRadius: [8, 8, 0, 0] },
            data: data.map(item => item.docCount || 0)
          },
          {
            name: '提问数',
            type: 'bar',
            barWidth: 18,
            itemStyle: { borderRadius: [8, 8, 0, 0] },
            data: data.map(item => item.questionCount || 0)
          }
        ]
      })
      this.charts.space = chart
    },
    resizeCharts() {
      Object.values(this.charts).forEach(chart => chart && chart.resize())
    },
    truncate(text, max) {
      const value = text || '—'
      return value.length > max ? `${value.slice(0, max)}…` : value
    }
  }
}
</script>
