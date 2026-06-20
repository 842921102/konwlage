<template>
  <header class="kb-top-nav">
    <router-link to="/kb/home" class="kb-top-nav__brand">
      <span class="kb-top-nav__logo">KB</span>
      <span class="kb-top-nav__brand-text">企业知识库</span>
    </router-link>

    <nav v-if="navItems.length" class="kb-top-nav__menu kb-top-nav__menu--desktop">
      <router-link
        v-for="item in navItems"
        :key="item.path"
        :to="item.path"
        class="kb-top-nav__link"
        :class="{ active: isActive(item) }"
      >
        {{ item.title }}
      </router-link>
    </nav>

    <button
      v-if="navItems.length"
      type="button"
      class="kb-top-nav__menu-btn"
      aria-label="打开导航菜单"
      @click="mobileMenuOpen = true"
    >
      <i class="el-icon-menu" />
    </button>

    <el-drawer
      :visible.sync="mobileMenuOpen"
      direction="ltr"
      size="min(320px, 86vw)"
      :with-header="false"
      custom-class="kb-top-nav-drawer"
      append-to-body
    >
      <div class="kb-top-nav-drawer__head">
        <router-link to="/kb/home" class="kb-top-nav__brand" @click.native="mobileMenuOpen = false">
          <span class="kb-top-nav__logo">KB</span>
          <span class="kb-top-nav__brand-text">企业知识库</span>
        </router-link>
        <button type="button" class="kb-top-nav-drawer__close" aria-label="关闭菜单" @click="mobileMenuOpen = false">
          <i class="el-icon-close" />
        </button>
      </div>
      <nav class="kb-top-nav-drawer__menu">
        <router-link
          v-for="item in navItems"
          :key="'m-' + item.path"
          :to="item.path"
          class="kb-top-nav-drawer__link"
          :class="{ active: isActive(item) }"
          @click.native="mobileMenuOpen = false"
        >
          {{ item.title }}
          <i class="el-icon-arrow-right" />
        </router-link>
      </nav>
    </el-drawer>
  </header>
</template>

<script>
import { mapGetters } from 'vuex'
import { getKbTopNavItems, isKbNavActive } from '@/utils/kbPortalNav'

export default {
  name: 'KbTopNav',
  data() {
    return {
      mobileMenuOpen: false
    }
  },
  computed: {
    ...mapGetters(['sidebarRouters', 'topbarRouters', 'permission_routes']),
    navItems() {
      const menuRouters = (this.topbarRouters && this.topbarRouters.length)
        ? this.topbarRouters
        : this.sidebarRouters
      return getKbTopNavItems(menuRouters, this.permission_routes)
    }
  },
  watch: {
    $route() {
      this.mobileMenuOpen = false
    }
  },
  methods: {
    isActive(item) {
      return isKbNavActive(this.$route, item)
    }
  }
}
</script>

<style lang="scss" scoped>
.kb-top-nav {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 16px;
  overflow: hidden;
}

.kb-top-nav__brand {
  display: flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  flex-shrink: 0;
}

.kb-top-nav__logo {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: #2563eb;
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}

.kb-top-nav__brand-text {
  font-size: 15px;
  font-weight: 600;
  color: #111827;
  white-space: nowrap;
}

.kb-top-nav__menu {
  display: flex;
  align-items: center;
  gap: 2px;
  flex-wrap: nowrap;
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  scrollbar-width: none;

  &::-webkit-scrollbar {
    display: none;
  }
}

.kb-top-nav__link {
  padding: 8px 14px;
  font-size: 14px;
  color: #606266;
  text-decoration: none;
  border-radius: 8px;
  white-space: nowrap;

  &:hover {
    color: #303133;
    background: #f5f7fa;
  }

  &.active {
    color: #2563eb;
    background: #eff6ff;
    font-weight: 500;
  }
}

.kb-top-nav__menu-btn {
  display: none;
  margin-left: auto;
  width: 40px;
  height: 40px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  background: #fff;
  color: #374151;
  cursor: pointer;
  flex-shrink: 0;

  i {
    font-size: 18px;
  }

  &:active {
    background: #f3f4f6;
  }
}

@media (max-width: 768px) {
  .kb-top-nav__menu--desktop {
    display: none;
  }

  .kb-top-nav__menu-btn {
    display: inline-flex;
    align-items: center;
    justify-content: center;
  }

  .kb-top-nav__brand-text {
    font-size: 14px;
  }
}

@media (max-width: 400px) {
  .kb-top-nav__brand-text {
    display: none;
  }
}
</style>

<style lang="scss">
.kb-top-nav-drawer {
  .el-drawer__body {
    padding: 0;
  }
}

.kb-top-nav-drawer__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 16px 12px;
  border-bottom: 1px solid #f3f4f6;
}

.kb-top-nav-drawer__close {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 8px;
  background: #f3f4f6;
  color: #6b7280;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.kb-top-nav-drawer__menu {
  display: flex;
  flex-direction: column;
  padding: 8px 12px 24px;
}

.kb-top-nav-drawer__link {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 12px;
  margin-bottom: 4px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 500;
  color: #374151;
  text-decoration: none;

  i {
    color: #d1d5db;
    font-size: 14px;
  }

  &.active {
    background: #eff6ff;
    color: #2563eb;

    i {
      color: #2563eb;
    }
  }

  &:active {
    background: #f9fafb;
  }
}
</style>
