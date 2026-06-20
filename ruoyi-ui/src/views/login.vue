<template>
  <div class="kb-login-page">
    <div class="kb-login-page__left">
      <ProductIntro />
    </div>

    <div class="kb-login-page__right">
      <div class="kb-login-card">
        <AccountLogin :redirect="redirect" />
      </div>
    </div>

    <footer class="kb-login-footer">
      <p v-if="footerTip" class="kb-login-footer__privacy">{{ footerTip }}</p>
      <p v-if="copyrightText" class="kb-login-footer__copy">{{ copyrightText }}</p>
    </footer>
  </div>
</template>

<script>
import ProductIntro from './login/components/ProductIntro.vue'
import AccountLogin from './login/components/AdminLogin.vue'
import { getEnterprisePublic } from '@/api/kb/system/enterprise'

const DEFAULT_FOOTER_TIP = '企业资料保存在客户自己的服务器环境中，平台方不托管客户业务资料。'
const DEFAULT_COPYRIGHT = '© 2026 企业知识库系统 All Rights Reserved'

export default {
  name: 'Login',
  components: { ProductIntro, AccountLogin },
  data() {
    return {
      redirect: undefined,
      footerTip: DEFAULT_FOOTER_TIP,
      copyrightText: DEFAULT_COPYRIGHT
    }
  },
  created() {
    this.loadBranding()
  },
  watch: {
    $route: {
      handler(route) {
        this.redirect = route.query && route.query.redirect
      },
      immediate: true
    }
  },
  methods: {
    loadBranding() {
      getEnterprisePublic().then(res => {
        const data = res.data || {}
        this.footerTip = data.loginFooterTip || DEFAULT_FOOTER_TIP
        this.copyrightText = data.copyrightInfo || DEFAULT_COPYRIGHT
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.kb-login-page {
  display: flex;
  min-height: 100vh;
  background: #f8fafc;
  position: relative;
}

.kb-login-page__left {
  flex: 0 0 55%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(160deg, #eff6ff 0%, #dbeafe 45%, #f0f9ff 100%);
  border-right: 1px solid rgba(226, 232, 240, 0.8);
}

.kb-login-page__right {
  flex: 0 0 45%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 40px 88px;
  background: #f9fafb;
}

.kb-login-card {
  width: 100%;
  max-width: 420px;
  padding: 36px 32px 32px;
  background: #fff;
  border: 1px solid #eef2f7;
  border-radius: 16px;
  box-shadow: 0 16px 40px rgba(15, 23, 42, 0.08);
}

.kb-login-footer {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 16px 24px 20px;
  text-align: center;
  background: linear-gradient(180deg, rgba(248, 250, 252, 0) 0%, rgba(248, 250, 252, 0.95) 40%);
}

.kb-login-footer__privacy {
  margin: 0 0 6px;
  font-size: 12px;
  color: #6b7280;
  line-height: 1.5;
}

.kb-login-footer__copy {
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
}

@media (max-width: 960px) {
  .kb-login-page {
    flex-direction: column;
  }

  .kb-login-page__left,
  .kb-login-page__right {
    flex: none;
    width: 100%;
  }

  .kb-login-page__left {
    padding: 24px 0 8px;
    border-right: none;
    border-bottom: 1px solid #e5e7eb;
  }

  .kb-login-page__right {
    padding: 24px 20px 96px;
  }

  .kb-login-card {
    max-width: 480px;
  }
}

@media (max-width: 640px) {
  .kb-login-page__left {
    display: none;
  }

  .kb-login-page__right {
    flex: 1;
    padding: 32px 16px 80px;
    align-items: flex-start;
  }

  .kb-login-card {
    max-width: none;
    padding: 28px 20px 24px;
    border-radius: 14px;
    box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
  }

  .kb-login-footer {
    padding: 12px 16px 16px;
    padding-bottom: calc(16px + env(safe-area-inset-bottom, 0px));
  }

  .kb-login-footer__privacy {
    font-size: 11px;
  }
}
</style>
