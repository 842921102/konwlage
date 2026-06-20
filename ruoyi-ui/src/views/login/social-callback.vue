<template>
  <div class="login-callback">
    <p v-if="loading">正在完成登录，请稍候...</p>
    <p v-else class="error">{{ error }}</p>
  </div>
</template>

<script>
import { setToken } from '@/utils/auth'

export default {
  name: 'SocialCallback',
  data() {
    return { loading: true, error: '' }
  },
  created() {
    const token = this.$route.query.token
    const err = this.$route.query.error
    if (token) {
      setToken(token)
      this.$store.commit('SET_TOKEN', token)
      const target = '/kb/home'
      this.$router.replace({ path: target }).catch(() => {})
      return
    }
    this.loading = false
    this.error = decodeURIComponent(err || '登录失败，请重试或联系管理员')
    setTimeout(() => this.$router.replace({ path: '/login' }), 3000)
  }
}
</script>

<style scoped>
.login-callback { display:flex; align-items:center; justify-content:center; height:100vh; }
.error { color:#f56c6c; }
</style>
