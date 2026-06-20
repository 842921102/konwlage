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
    <main class="kb-portal-main">
      <router-view />
    </main>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import KbTopNav from './components/KbTopNav'
import Screenfull from '@/components/Screenfull'

export default {
  name: 'KbPortalLayout',
  components: { KbTopNav, Screenfull },
  computed: {
    ...mapGetters(['avatar', 'nickName'])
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
    min-height: calc(100vh - 53px);
  }
}
</style>
