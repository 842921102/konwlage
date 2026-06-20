<template>
  <nav v-if="navItems.length" class="kb-bottom-nav" :aria-label="navLabel">
    <router-link
      v-for="item in navItems"
      :key="item.path"
      :to="item.path"
      class="kb-bottom-nav__item"
      :class="{ active: isActive(item) }"
    >
      <i :class="tabIcon(item)" />
      <span>{{ item.title }}</span>
    </router-link>
  </nav>
</template>

<script>
import { mapGetters } from 'vuex'
import { getKbTopNavItems, isKbNavActive } from '@/utils/kbPortalNav'

const TAB_ICONS = {
  '/kb/home': 'el-icon-s-home',
  '/kb/chat': 'el-icon-chat-dot-round',
  '/kb/knowledge': 'el-icon-reading',
  '/kb/feedback': 'el-icon-chat-line-square'
}

const BOTTOM_NAV_HIDDEN_PREFIXES = new Set(['/kb/analysis', '/kb/more'])

export default {
  name: 'KbBottomNav',
  data() {
    return {
      navLabel: '\u5e95\u90e8\u5bfc\u822a'
    }
  },
  computed: {
    ...mapGetters(['sidebarRouters', 'topbarRouters', 'permission_routes']),
    navItems() {
      const menuRouters = (this.topbarRouters && this.topbarRouters.length)
        ? this.topbarRouters
        : this.sidebarRouters
      return getKbTopNavItems(menuRouters, this.permission_routes)
        .filter(item => !BOTTOM_NAV_HIDDEN_PREFIXES.has(item.prefix || item.path))
    }
  },
  methods: {
    isActive(item) {
      return isKbNavActive(this.$route, item)
    },
    tabIcon(item) {
      const prefix = item.prefix || item.path
      return TAB_ICONS[prefix] || 'el-icon-menu'
    }
  }
}
</script>

<style lang="scss" scoped>
.kb-bottom-nav {
  display: none;
}

@media (max-width: 768px) {
  .kb-bottom-nav {
    display: flex;
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 1000;
    align-items: stretch;
    justify-content: space-around;
    min-height: 56px;
    padding: 6px 4px calc(6px + env(safe-area-inset-bottom, 0px));
    background: rgba(255, 255, 255, 0.96);
    border-top: 1px solid #eef0f3;
    box-shadow: 0 -4px 20px rgba(15, 23, 42, 0.06);
    backdrop-filter: blur(10px);
    -webkit-backdrop-filter: blur(10px);
  }

  .kb-bottom-nav__item {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 2px;
    padding: 2px 4px;
    text-decoration: none;
    color: #6b7280;
    border-radius: 10px;
    transition: color 0.15s ease, background 0.15s ease;

    i {
      font-size: 20px;
      line-height: 1;
    }

    span {
      font-size: 10px;
      line-height: 1.2;
      max-width: 100%;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    &.active {
      color: #2563eb;
      background: #eff6ff;
      font-weight: 500;
    }

    &:active {
      background: #f3f4f6;
    }
  }
}
</style>
