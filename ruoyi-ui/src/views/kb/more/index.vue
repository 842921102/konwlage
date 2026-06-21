<template>
  <div class="kb-more-page">
    <div class="kb-more-page__header">
      <h2>更多</h2>
      <p>企业配置、权限安全、AI 模型与私有化部署设置</p>
    </div>
    <div v-for="group in visibleGroups" :key="group.title" class="kb-more-group">
      <h3>{{ group.title }}</h3>
      <div class="kb-more-grid">
        <router-link v-for="item in group.items" :key="item.path" :to="item.path" class="kb-more-card">
          <span>{{ item.title }}</span>
          <small>{{ item.desc }}</small>
        </router-link>
      </div>
    </div>
    <div v-if="!visibleGroups.length" class="kb-more-page__empty">
      当前角色暂无可访问的配置项，请联系管理员在角色管理中分配菜单权限。
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import { filterItemsByAccessibleRoutes } from '@/utils/kbPortalNav'

const GROUPS = [
  {
    title: '企业配置',
    items: [
      { title: '企业信息', path: '/kb/more/enterprise', desc: '企业基本信息' },
      { title: '系统外观', path: '/kb/more/appearance', desc: 'Logo 与主题' },
      { title: '文件存储', path: '/kb/more/storage', desc: '存储策略' }
    ]
  },
  {
    title: 'AI 与模型',
    items: [
      { title: '模型配置', path: '/kb/more/modelConfig', desc: '模型参数' },
      { title: 'AI 引擎配置', path: '/kb/more/aiEngine', desc: '智能问答引擎内网对接' },
      { title: '脱敏配置', path: '/kb/more/masking', desc: '敏感信息脱敏' }
    ]
  },
  {
    title: '权限与安全',
    items: [
      { title: '成员管理', path: '/kb/more/member', desc: '系统成员' },
      { title: '角色权限', path: '/kb/more/role', desc: '角色分配' },
      { title: '空间权限', path: '/kb/more/permSpace', desc: '知识空间 ACL' },
      { title: '登录配置', path: '/kb/more/loginConfig', desc: '钉钉/企微/微信登录' },
      { title: '操作日志', path: '/kb/more/operlog', desc: '系统操作审计' },
      { title: '访问日志', path: '/kb/more/docView', desc: '文档访问记录' },
      { title: '下载日志', path: '/kb/more/downloadLog', desc: '文档下载记录' },
      { title: '导出日志', path: '/kb/more/exportLog', desc: '数据导出审计' }
    ]
  },
  {
    title: '私有化部署',
    items: [
      { title: '授权信息', path: '/kb/more/licenseInfo', desc: 'License 管理' },
      { title: '机器码', path: '/kb/more/machine', desc: '部署机器码' },
      { title: '备份恢复', path: '/kb/more/backup', desc: '数据备份' },
      { title: '版本信息', path: '/kb/more/version', desc: '系统版本' },
      { title: '升级记录', path: '/kb/more/upgrade', desc: '升级历史' }
    ]
  },
  {
    title: '高级配置',
    items: [
      { title: '用户管理', path: '/kb/more/admin/user', desc: 'RuoYi 用户' },
      { title: '菜单管理', path: '/kb/more/admin/menu', desc: 'RuoYi 菜单' },
      { title: '部门管理', path: '/kb/more/admin/dept', desc: 'RuoYi 部门' },
      { title: '岗位管理', path: '/kb/more/admin/post', desc: 'RuoYi 岗位' },
      { title: '字典管理', path: '/kb/more/admin/dict', desc: 'RuoYi 字典' },
      { title: '参数设置', path: '/kb/more/admin/config', desc: 'RuoYi 参数' },
      { title: '登录日志', path: '/kb/more/admin/logininfor', desc: '登录审计' },
      { title: '在线用户', path: '/kb/more/admin/online', desc: '在线会话' },
      { title: '定时任务', path: '/kb/more/admin/job', desc: '任务调度' },
      { title: '通知公告', path: '/kb/more/admin/notice', desc: '系统通知' },
      { title: '数据监控', path: '/kb/more/admin/druid', desc: 'Druid 监控' },
      { title: '服务监控', path: '/kb/more/admin/server', desc: '服务器状态' },
      { title: '缓存监控', path: '/kb/more/admin/cache', desc: 'Redis 缓存' },
      { title: '表单构建', path: '/kb/more/admin/build', desc: '可视化表单' },
      { title: '代码生成', path: '/kb/more/admin/gen', desc: '代码生成器' },
      { title: '系统接口', path: '/kb/more/admin/swagger', desc: 'Swagger API' }
    ]
  }
]

export default {
  name: 'KbMoreHub',
  computed: {
    ...mapGetters(['sidebarRouters', 'topbarRouters', 'permission_routes']),
    visibleGroups() {
      const menuRouters = (this.topbarRouters && this.topbarRouters.length)
        ? this.topbarRouters
        : this.sidebarRouters
      return GROUPS.map(group => ({
        title: group.title,
        items: filterItemsByAccessibleRoutes(group.items, menuRouters, '/kb/more', this.permission_routes)
      })).filter(group => group.items.length)
    }
  }
}
</script>

<style lang="scss" scoped>
.kb-more-page { padding: 32px 24px; max-width: 1100px; margin: 0 auto; }
.kb-more-page__header h2 { margin: 0 0 8px; font-size: 22px; }
.kb-more-page__header p { margin: 0 0 24px; color: #6b7280; font-size: 14px; }
.kb-more-group { margin-bottom: 28px; h3 { margin: 0 0 12px; font-size: 15px; color: #374151; } }
.kb-more-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 12px; }
.kb-more-card { display: flex; flex-direction: column; gap: 4px; padding: 16px; background: #fff; border: 1px solid #e5e7eb; border-radius: 10px; text-decoration: none; color: #111827;
  small { color: #9ca3af; font-size: 12px; }
  &:hover { border-color: #2563eb; }
}
.kb-more-page__empty {
  padding: 48px 24px;
  text-align: center;
  color: #9ca3af;
  border: 1px dashed #e5e7eb;
  border-radius: 12px;
  background: #fafbfc;
}

@media (max-width: 768px) {
  .kb-more-page {
    padding: 20px 16px 32px;
  }

  .kb-more-grid {
    grid-template-columns: 1fr;
  }
}
</style>
