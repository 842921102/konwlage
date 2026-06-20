<template>
  <div class="app-container">
    <el-card shadow="never" v-loading="loading">
      <div slot="header"><span>版本信息</span></div>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="产品名称">{{ version.productName || '企业私有化 AI 知识库系统' }}</el-descriptions-item>
        <el-descriptions-item label="当前版本">{{ version.currentVersion || 'v1.0.0' }}</el-descriptions-item>
        <el-descriptions-item label="构建号">{{ version.buildNo }}</el-descriptions-item>
        <el-descriptions-item label="部署方式">{{ deploymentDesc }}</el-descriptions-item>
        <el-descriptions-item label="数据库">{{ version.dbVersion || 'knowl_db' }}</el-descriptions-item>
        <el-descriptions-item label="后端服务">Java RuoYi ({{ javaVersion }})</el-descriptions-item>
        <el-descriptions-item label="AI 引擎">内置私有化引擎 {{ version.difyVersion ? ('(' + version.difyVersion + ')') : '(未配置)' }}</el-descriptions-item>
        <el-descriptions-item label="授权状态"><el-tag :type="licenseStatus === 'valid' ? 'success' : 'warning'">{{ licenseStatus }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="上次更新时间">{{ parseTime(version.updateTime || version.releaseDate) }}</el-descriptions-item>
      </el-descriptions>
      <el-alert class="mt16" type="info" :closable="false" title="部署模式说明">
        <div>1. 客户云服务器私有化部署：部署在客户云服务器，员工通过客户域名访问，数据保存在客户服务器。</div>
        <div>2. 客户内网部署：部署在公司内网，通过内网/VPN/专线访问。</div>
        <div>3. 完全离线部署：部署在内网且不能访问公网，适合高安全客户（后续版本支持）。</div>
      </el-alert>
    </el-card>
  </div>
</template>
<script>
import { getVersionInfo } from '@/api/kb/ops/version'

export default {
  name: 'KbMoreVersion',
  data() {
    return { loading: true, version: {}, javaVersion: '', licenseStatus: '', deploymentDesc: '' }
  },
  created() {
    getVersionInfo().then(res => {
      const data = res.data || {}
      this.version = data.version || {}
      this.javaVersion = data.javaVersion || ''
      this.licenseStatus = data.licenseStatus || 'invalid'
      this.deploymentDesc = data.deploymentDesc || ''
      this.loading = false
    })
  }
}
</script>
<style scoped>.mt16 { margin-top: 16px; }</style>
