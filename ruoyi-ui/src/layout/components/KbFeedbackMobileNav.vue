<template>
  <nav v-if="tabs.length" class="kb-sub-mobile-nav kb-sub-mobile-nav--feedback" :aria-label="navLabel">
    <router-link
      v-for="item in tabs"
      :key="item.path"
      :to="item.path"
      class="kb-sub-mobile-nav__item"
      :class="{ active: isActive(item) }"
    >
      <i :class="item.icon" />
      <span>{{ item.label }}</span>
    </router-link>
  </nav>
</template>

<script>
import { mapGetters } from 'vuex'
import { collectAccessiblePaths } from '@/utils/kbPortalNav'

const FEEDBACK_TABS = [
  { label: '\u6982\u89c8', path: '/kb/feedback/index', icon: 'el-icon-s-grid', exact: true },
  { label: '\u5168\u90e8', path: '/kb/feedback/issue', icon: 'el-icon-tickets' },
  { label: '\u5f85\u5904\u7406', path: '/kb/feedback/pendingIssue', icon: 'el-icon-time' },
  { label: '\u5904\u7406\u4e2d', path: '/kb/feedback/processing', icon: 'el-icon-loading' },
  { label: '\u5df2\u89e3\u51b3', path: '/kb/feedback/resolved', icon: 'el-icon-circle-check' },
  { label: '\u5df2\u5173\u95ed', path: '/kb/feedback/closed', icon: 'el-icon-circle-close' }
]

export default {
  name: 'KbFeedbackMobileNav',
  data() {
    return {
      navLabel: '\u95ee\u9898\u53cd\u9988\u5bfc\u822a'
    }
  },
  computed: {
    ...mapGetters(['permission_routes']),
    accessiblePaths() {
      return new Set(collectAccessiblePaths(this.permission_routes))
    },
    tabs() {
      return FEEDBACK_TABS.filter(item => this.accessiblePaths.has(item.path))
    }
  },
  methods: {
    isActive(item) {
      const current = this.$route.path.replace(/\/$/, '') || '/'
      const target = item.path.replace(/\/$/, '')
      if (item.exact) {
        return current === target
      }
      return current === target || current.startsWith(target + '/')
    }
  }
}
</script>
