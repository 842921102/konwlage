<template>
  <div class="app-container">
    <kb-security-tip />
    <el-alert type="info" :closable="false" show-icon class="mb16">
      本系统部署在客户自有服务器环境中，企业资料、问答记录、知识库索引均保存在客户本地环境。
    </el-alert>
    <el-card shadow="never" v-loading="loading">
      <div slot="header"><span>企业信息</span></div>
      <el-form ref="form" :model="form" label-width="140px" style="max-width: 720px">
        <el-form-item label="企业名称"><el-input v-model="form.enterpriseName" /></el-form-item>
        <el-form-item label="统一社会信用代码"><el-input v-model="form.creditCode" /></el-form-item>
        <el-form-item label="联系人"><el-input v-model="form.contactName" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.contactPhone" /></el-form-item>
        <el-form-item label="系统名称"><el-input v-model="form.systemName" /></el-form-item>
        <el-form-item label="登录页底部说明">
          <el-input v-model="form.loginFooterTip" type="textarea" :rows="2" placeholder="显示在登录页底部，如数据安全与部署说明" />
        </el-form-item>
        <el-form-item label="版权信息">
          <el-input v-model="form.copyrightInfo" placeholder="如 © 2026 某某公司 All Rights Reserved" />
        </el-form-item>
        <el-form-item label="企业 Logo">
          <el-input v-model="form.logoUrl" placeholder="Logo 地址，或通过上传获取" />
          <el-upload class="mt8" :action="uploadUrl" :headers="headers" :show-file-list="false" :on-success="handleLogoSuccess">
            <el-button size="mini" type="primary">上传 Logo</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="部署类型">
          <el-select v-model="form.deploymentType" style="width: 100%">
            <el-option label="客户云服务器私有化部署" value="cloud_private" />
            <el-option label="客户内网部署" value="intranet" />
            <el-option label="完全离线部署" value="offline" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
        <el-form-item>
          <el-button v-hasPermi="['kb:enterprise:edit']" type="primary" @click="submit">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>
<script>
import { getToken } from '@/utils/auth'
import KbSecurityTip from '@/views/kb/components/KbSecurityTip'
import { getEnterpriseInfo, updateEnterprise } from '@/api/kb/system/enterprise'

export default {
  name: 'KbMoreEnterprise',
  components: { KbSecurityTip },
  data() {
    return {
      loading: true,
      form: {},
      uploadUrl: process.env.VUE_APP_BASE_API + '/common/upload',
      headers: { Authorization: 'Bearer ' + getToken() }
    }
  },
  created() {
    getEnterpriseInfo().then(res => {
      this.form = res.data || {}
      if (!this.form.loginFooterTip) {
        this.form.loginFooterTip = '企业资料保存在客户自己的服务器环境中，平台方不托管客户业务资料。'
      }
      if (!this.form.copyrightInfo) {
        this.form.copyrightInfo = '© 2026 企业知识库系统 All Rights Reserved'
      }
      this.loading = false
    })
  },
  methods: {
    handleLogoSuccess(res) {
      if (res.code === 200) this.form.logoUrl = res.url
    },
    submit() {
      updateEnterprise(this.form).then(() => this.$modal.msgSuccess('保存成功'))
    }
  }
}
</script>
<style scoped>.mb16 { margin-bottom: 16px; }.mt8 { margin-top: 8px; }</style>
