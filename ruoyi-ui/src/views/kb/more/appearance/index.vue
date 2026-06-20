<template>
  <div class="app-container">
    <el-card shadow="never" v-loading="loading">
      <div slot="header"><span>系统外观</span></div>
      <el-form ref="form" :model="form" label-width="140px" style="max-width: 720px">
        <el-form-item label="系统名称"><el-input v-model="form.systemName" /></el-form-item>
        <el-form-item label="登录页标题"><el-input v-model="form.loginTitle" /></el-form-item>
        <el-form-item label="版权信息"><el-input v-model="form.copyrightInfo" /></el-form-item>
        <el-form-item label="系统 Logo"><el-input v-model="form.logoUrl" /></el-form-item>
        <el-form-item label="登录页背景"><el-input v-model="form.loginBgUrl" placeholder="背景图 URL" /></el-form-item>
        <el-form-item label="主题色"><el-color-picker v-model="form.themeColor" /></el-form-item>
        <el-form-item label="首页说明文案"><el-input v-model="form.homeDesc" type="textarea" :rows="3" /></el-form-item>
        <el-form-item>
          <el-button v-hasPermi="['kb:enterprise:edit']" type="primary" @click="submit">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>
<script>
import { getEnterpriseInfo, updateEnterprise } from '@/api/kb/system/enterprise'

export default {
  name: 'KbMoreAppearance',
  data() {
    return { loading: true, form: {} }
  },
  created() {
    getEnterpriseInfo().then(res => {
      this.form = res.data || {}
      if (!this.form.themeColor) this.form.themeColor = '#2563EB'
      this.loading = false
    })
  },
  methods: {
    submit() {
      updateEnterprise(this.form).then(() => this.$modal.msgSuccess('保存成功'))
    }
  }
}
</script>
