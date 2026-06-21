<template>
  <div class="account-login">
    <div class="account-login__brand">
      <div class="account-login__logo">KB</div>
      <div>
        <h2 class="panel-title">欢迎登录</h2>
        <p class="panel-subtitle">使用账号密码进入企业知识库</p>
      </div>
    </div>

    <el-form ref="loginForm" :model="loginForm" :rules="loginRules" class="login-form" @submit.native.prevent="handleLogin">
      <el-form-item prop="username">
        <el-input v-model="loginForm.username" type="text" auto-complete="off" placeholder="用户名">
          <svg-icon slot="prefix" icon-class="user" class="el-input__icon input-icon" />
        </el-input>
      </el-form-item>
      <el-form-item prop="password">
        <el-input v-model="loginForm.password" type="password" auto-complete="off" placeholder="密码" @keyup.enter.native="handleLogin">
          <svg-icon slot="prefix" icon-class="password" class="el-input__icon input-icon" />
        </el-input>
      </el-form-item>
      <el-form-item v-if="captchaEnabled" prop="code">
        <div class="code-row">
          <el-input v-model="loginForm.code" auto-complete="off" placeholder="验证码" @keyup.enter.native="handleLogin">
            <svg-icon slot="prefix" icon-class="validCode" class="el-input__icon input-icon" />
          </el-input>
          <img :src="codeUrl" class="login-code-img" alt="验证码" @click="getCode">
        </div>
      </el-form-item>
      <el-checkbox v-model="loginForm.rememberMe" class="remember-me">记住我</el-checkbox>
      <el-button :loading="loading" type="primary" class="submit-btn" @click.native.prevent="handleLogin">
        {{ loading ? '登录中...' : '登 录' }}
      </el-button>
    </el-form>

    <div class="test-account-tip">
      <span class="test-account-tip__label">测试登录账号</span>
      <p class="test-account-tip__row">登录账号：<strong>test</strong></p>
      <p class="test-account-tip__row">登录密码：<strong>123456</strong></p>
    </div>

    <p class="login-tip">没有账号？请联系企业管理员开通权限。</p>
  </div>
</template>

<script>
import { getCodeImg } from '@/api/login'
import Cookies from 'js-cookie'
import { encrypt, decrypt } from '@/utils/jsencrypt'

export default {
  name: 'AccountLogin',
  props: {
    redirect: { type: String, default: undefined }
  },
  data() {
    return {
      codeUrl: '',
      loginForm: { username: '', password: '', rememberMe: false, code: '', uuid: '' },
      loginRules: {
        username: [{ required: true, trigger: 'blur', message: '请输入用户名' }],
        password: [{ required: true, trigger: 'blur', message: '请输入密码' }],
        code: [{ required: true, trigger: 'change', message: '请输入验证码' }]
      },
      loading: false,
      captchaEnabled: true
    }
  },
  created() {
    this.getCode()
    this.getCookie()
  },
  methods: {
    getCode() {
      getCodeImg().then(res => {
        this.captchaEnabled = res.captchaEnabled === undefined ? true : res.captchaEnabled
        if (this.captchaEnabled) {
          this.codeUrl = 'data:image/gif;base64,' + res.img
          this.loginForm.uuid = res.uuid
          this.loginRules.code = [{ required: true, trigger: 'change', message: '请输入验证码' }]
        } else {
          this.loginRules.code = []
        }
      })
    },
    getCookie() {
      const username = Cookies.get('username')
      const password = Cookies.get('password')
      const rememberMe = Cookies.get('rememberMe')
      this.loginForm.username = username === undefined ? '' : username
      this.loginForm.password = password === undefined ? '' : decrypt(password)
      this.loginForm.rememberMe = rememberMe === undefined ? false : Boolean(rememberMe)
    },
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (!valid) return
        this.loading = true
        if (this.loginForm.rememberMe) {
          Cookies.set('username', this.loginForm.username, { expires: 30 })
          Cookies.set('password', encrypt(this.loginForm.password), { expires: 30 })
          Cookies.set('rememberMe', this.loginForm.rememberMe, { expires: 30 })
        } else {
          Cookies.remove('username')
          Cookies.remove('password')
          Cookies.remove('rememberMe')
        }
        this.$store.dispatch('Login', this.loginForm).then(() => {
          const target = this.redirect
          const path = (!target || target === '/' || target === '/index') ? '/kb/home' : target
          this.$router.push({ path }).catch(() => {})
        }).catch(() => {
          this.loading = false
          if (this.captchaEnabled) this.getCode()
        })
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.account-login {
  width: 100%;
}

.account-login__brand {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 28px;
}

.account-login__logo {
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: linear-gradient(145deg, #3b82f6, #2563eb);
  color: #fff;
  font-size: 14px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 20px rgba(37, 99, 235, 0.24);
}

.panel-title {
  margin: 0 0 4px;
  font-size: 24px;
  font-weight: 700;
  color: #111827;
}

.panel-subtitle {
  margin: 0;
  font-size: 14px;
  line-height: 1.5;
  color: #6b7280;
}

.login-form {
  ::v-deep .el-input__inner {
    height: 44px;
    line-height: 44px;
    border-radius: 10px;
  }

  ::v-deep .el-form-item {
    margin-bottom: 18px;
  }
}

.input-icon {
  width: 14px;
  margin-left: 2px;
}

.code-row {
  display: flex;
  gap: 12px;

  .el-input {
    flex: 1;
  }
}

.login-code-img {
  width: 120px;
  height: 44px;
  border-radius: 10px;
  border: 1px solid #dcdfe6;
  cursor: pointer;
  object-fit: cover;
}

.remember-me {
  margin: 0 0 20px;
  color: #606266;
}

.submit-btn {
  width: 100%;
  height: 44px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
}

.test-account-tip {
  margin-top: 20px;
  padding: 12px 14px;
  background: #f0f9ff;
  border: 1px solid #bae6fd;
  border-radius: 10px;
}

.test-account-tip__label {
  display: inline-block;
  margin-bottom: 6px;
  padding: 2px 8px;
  font-size: 12px;
  font-weight: 600;
  color: #0369a1;
  background: #e0f2fe;
  border-radius: 6px;
}

.test-account-tip__row {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: #334155;

  strong {
    color: #0f172a;
    font-weight: 600;
  }
}

.login-tip {
  margin: 16px 0 0;
  font-size: 13px;
  color: #9ca3af;
  text-align: center;
}
</style>
