<template>
  <div class="kb-portal-layout">
    <header class="kb-portal-header">
      <div class="kb-portal-header__inner">
        <kb-top-nav />
        <div class="kb-portal-header__actions">
          <el-tooltip content="全屏" placement="bottom" class="kb-portal-header__screenfull">
            <screenfull class="kb-action-btn" />
          </el-tooltip>
          <el-dropdown trigger="hover" @command="handleCommand">
            <div class="kb-user-entry">
              <img :src="avatar" class="kb-user-avatar" alt="">
              <span class="kb-user-name">{{ nickName }}</span>
              <i class="el-icon-arrow-down" />
            </div>
            <el-dropdown-menu slot="dropdown">
              <router-link to="/user/profile">
                <el-dropdown-item>个人中心</el-dropdown-item>
              </router-link>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </header>
    <kb-knowledge-mobile-nav v-if="showKnowledgeMobileNav" />
    <kb-feedback-mobile-nav v-if="showFeedbackMobileNav" />
    <main class="kb-portal-main" :class="{ 'kb-portal-main--subnav': showSubMobileNav }">
      <router-view />
    </main>
    <kb-bottom-nav />
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import KbTopNav from './components/KbTopNav'
import KbBottomNav from './components/KbBottomNav'
import KbKnowledgeMobileNav from './components/KbKnowledgeMobileNav'
import KbFeedbackMobileNav from './components/KbFeedbackMobileNav'
import Screenfull from '@/components/Screenfull'

export default {
  name: 'KbPortalLayout',
  components: { KbTopNav, KbBottomNav, KbKnowledgeMobileNav, KbFeedbackMobileNav, Screenfull },
  computed: {
    ...mapGetters(['avatar', 'nickName']),
    showKnowledgeMobileNav() {
      const path = this.$route.path || ''
      return path === '/kb/knowledge' || path.startsWith('/kb/knowledge/')
    },
    showFeedbackMobileNav() {
      const path = this.$route.path || ''
      return path === '/kb/feedback' || path.startsWith('/kb/feedback/')
    },
    showSubMobileNav() {
      return this.showKnowledgeMobileNav || this.showFeedbackMobileNav
    }
  },
  methods: {
    handleCommand(command) {
      if (command === 'logout') {
        this.$confirm('确定退出系统吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$store.dispatch('LogOut').then(() => {
            this.$router.push('/login')
          })
        }).catch(() => {})
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.kb-portal-layout {
  min-height: 100vh;
  background: #fafbfc;
  --kb-bottom-nav-height: 0px;
}

@media (max-width: 768px) {
  .kb-portal-layout {
    --kb-bottom-nav-height: 56px;
  }
}

.kb-portal-header {
  background: #fff;
  border-bottom: 1px solid #eef0f3;

  &__inner {
    display: flex;
    align-items: center;
    height: 56px;
    padding: 0 24px;
    gap: 16px;
  }

  &__actions {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-shrink: 0;
    margin-left: auto;
  }
}

.kb-action-btn {
  cursor: pointer;
  font-size: 18px;
  color: #606266;
  padding: 8px;

  &:hover {
    color: #303133;
  }
}

.kb-user-entry {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 6px 10px;
  border-radius: 8px;

  &:hover {
    background: #f5f7fa;
  }
}

.kb-user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
}

.kb-user-name {
  font-size: 14px;
  color: #303133;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.kb-portal-main {
  min-height: calc(100vh - 57px);
  padding-bottom: calc(var(--kb-bottom-nav-height) + env(safe-area-inset-bottom, 0px));
  box-sizing: border-box;
}

.kb-portal-main--subnav {
  padding-top: 0;
}

@media (max-width: 768px) {
  .kb-portal-header__inner {
    height: 52px;
    padding: 0 12px;
    gap: 8px;
  }

  .kb-portal-header__screenfull {
    display: none;
  }

  .kb-portal-header__actions {
    gap: 4px;
  }

  .kb-user-entry {
    padding: 4px 6px;
  }

  .kb-user-name {
    display: none;
  }

  .kb-user-entry .el-icon-arrow-down {
    display: none;
  }

  .kb-portal-main {
    min-height: calc(100vh - 53px - var(--kb-bottom-nav-height) - env(safe-area-inset-bottom, 0px));
  }
}
</style>
