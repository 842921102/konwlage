<template>
  <nav v-if="tabs.length" class="kb-sub-mobile-nav" :aria-label="navLabel">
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

const KNOWLEDGE_TABS = [
  { label: '\u6982\u89c8', path: '/kb/knowledge/index', icon: 'el-icon-s-grid', exact: true },
  { label: '\u7a7a\u95f4', path: '/kb/knowledge/space', icon: 'el-icon-folder-opened' },
  { label: '\u6587\u6863', path: '/kb/knowledge/document', icon: 'el-icon-document' },
  { label: 'FAQ', path: '/kb/knowledge/faq', icon: 'el-icon-question' }
]

export default {
  name: 'KbKnowledgeMobileNav',
  data() {
    return {
      navLabel: '\u77e5\u8bc6\u5e93\u5bfc\u822a'
    }
  },
  computed: {
    ...mapGetters(['permission_routes']),
    accessiblePaths() {
      return new Set(collectAccessiblePaths(this.permission_routes))
    },
    tabs() {
      return KNOWLEDGE_TABS.filter(item => this.accessiblePaths.has(item.path))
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
