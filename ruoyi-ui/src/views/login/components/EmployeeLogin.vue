<template>
  <div class="employee-login">
    <button type="button" class="back-link" @click="$emit('back')">
      <i class="el-icon-arrow-left" /> 返回
    </button>
    <h2 class="panel-title">员工登录</h2>
    <p class="panel-subtitle">请选择第三方登录方式进入企业知识库</p>
    <div class="social-list">
      <button
        v-for="item in visibleProviders"
        :key="item.provider"
        type="button"
        class="social-btn"
        :class="'social-btn--' + item.provider"
        :disabled="socialLoading && socialLoading !== item.provider"
        @click="handleSocialLogin(item.provider)"
      >
        <span class="social-btn__icon">{{ providerIcon(item.provider) }}</span>
        <span class="social-btn__text">
          <span class="social-btn__label">{{ providerBtnLabel(item) }}</span>
          <span v-if="socialLoading === item.provider" class="social-btn__hint">跳转中...</span>
        </span>
        <i v-if="socialLoading === item.provider" class="el-icon-loading social-btn__loading" />
        <i v-else class="el-icon-arrow-right social-btn__arrow" />
      </button>
    </div>
    <p v-if="!visibleProviders.length" class="empty-tip">暂无可用的第三方登录方式，请联系企业管理员在「登录配置」中启用。</p>
    <p class="footer-tip">没有账号？请联系企业管理员开通权限。</p>
  </div>
</template>

<script>
import { getSocialLoginUrl } from '@/api/kb/auth'
const PROVIDER_ORDER = ['dingtalk', 'wecom', 'wechat']
export default {
  name: 'EmployeeLogin',
  props: { providers: { type: Array, default: () => [] } },
  data() { return { socialLoading: '' } },
  computed: {
    visibleProviders() {
      return (this.providers || []).slice().sort((a, b) => {
        const ai = PROVIDER_ORDER.indexOf(a.provider)
        const bi = PROVIDER_ORDER.indexOf(b.provider)
        return (ai === -1 ? 99 : ai) - (bi === -1 ? 99 : bi)
      })
    }
  },
  methods: {
    providerBtnLabel(item) {
      const map = { dingtalk: '使用钉钉登录', wecom: '使用企业微信登录', wechat: '使用微信登录' }
      return map[item.provider] || item.providerLabel || item.provider
    },
    providerIcon(provider) {
      const map = { dingtalk: '钉', wecom: '企', wechat: '微' }
      return map[provider] || '登'
    },
    handleSocialLogin(provider) {
      this.socialLoading = provider
      getSocialLoginUrl(provider).then(res => {
        const data = res.data || {}
        if (data.loginUrl) window.location.href = data.loginUrl
        else this.$message.error('无法获取登录地址')
      }).catch(() => this.$message.error('第三方登录暂不可用')).finally(() => { this.socialLoading = '' })
    }
  }
}
</script>

<style lang="scss" scoped>
.employee-login { width: 100%; }
.back-link { display: inline-flex; align-items: center; gap: 4px; margin: 0 0 20px; padding: 0; border: none; background: none; color: #6b7280; font-size: 13px; cursor: pointer; &:hover { color: #2563eb; } }
.panel-title { margin: 0 0 8px; font-size: 24px; font-weight: 700; color: #111827; }
.panel-subtitle { margin: 0 0 24px; font-size: 14px; line-height: 1.6; color: #6b7280; }
.social-list { display: flex; flex-direction: column; gap: 12px; }
.social-btn { display: flex; align-items: center; gap: 14px; width: 100%; padding: 14px 16px; border: 1px solid #e5e7eb; border-radius: 12px; background: #fff; cursor: pointer; transition: border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease; text-align: left; &:hover:not(:disabled) { border-color: #bfdbfe; box-shadow: 0 8px 20px rgba(37, 99, 235, 0.08); transform: translateY(-1px); } &:disabled { opacity: 0.65; cursor: not-allowed; } }
.social-btn__icon { flex-shrink: 0; width: 40px; height: 40px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 16px; font-weight: 700; color: #fff; }
.social-btn--dingtalk .social-btn__icon { background: #0089ff; }
.social-btn--wecom .social-btn__icon { background: #2f7dde; }
.social-btn--wechat .social-btn__icon { background: #07c160; }
.social-btn__text { flex: 1; min-width: 0; }
.social-btn__label { display: block; font-size: 15px; font-weight: 600; color: #111827; }
.social-btn__hint { display: block; margin-top: 2px; font-size: 12px; color: #9ca3af; }
.social-btn__arrow, .social-btn__loading { color: #9ca3af; font-size: 16px; }
.empty-tip { margin: 8px 0 0; padding: 12px; background: #fffbeb; border-radius: 10px; font-size: 13px; line-height: 1.6; color: #92400e; }
.footer-tip { margin: 24px 0 0; font-size: 13px; color: #9ca3af; text-align: center; }
</style>
