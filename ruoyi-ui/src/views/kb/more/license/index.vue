<template>
  <div class="app-container">
    <kb-security-tip />
    <el-card shadow="never" v-loading="loading">
      <div slot="header"><span>授权信息</span></div>
      <el-descriptions v-if="license" :column="2" border>
        <el-descriptions-item label="授权状态"><el-tag :type="statusType">{{ statusLabel }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="授权编号">{{ license.licenseNo }}</el-descriptions-item>
        <el-descriptions-item label="授权企业">{{ license.enterpriseName }}</el-descriptions-item>
        <el-descriptions-item label="授权版本">{{ license.licenseVersion }}</el-descriptions-item>
        <el-descriptions-item label="最大用户数">{{ license.maxUsers }}</el-descriptions-item>
        <el-descriptions-item label="最大知识空间">{{ license.maxSpaces }}</el-descriptions-item>
        <el-descriptions-item label="最大文档数">{{ license.maxDocuments }}</el-descriptions-item>
        <el-descriptions-item label="到期时间">{{ license.expireTime }}</el-descriptions-item>
        <el-descriptions-item label="机器码" :span="2">{{ info.machineCode }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-else description="尚未配置 License" />
      <div class="mt16">
        <el-input v-model="licenseContent" type="textarea" :rows="6" placeholder="粘贴 License JSON 内容" />
        <div class="mt8">
          <el-upload :auto-upload="false" :limit="1" :on-change="handleFile">
            <el-button size="mini">选择 License 文件</el-button>
          </el-upload>
        </div>
        <div class="mt8">
          <el-button v-hasPermi="['kb:license:edit']" type="primary" @click="upload">上传 License</el-button>
          <el-button @click="verify">校验</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>
<script>
import KbSecurityTip from '@/views/kb/components/KbSecurityTip'
import { getLicenseCurrent, uploadLicense, uploadLicenseFile, verifyLicense } from '@/api/kb/license/biz'

export default {
  name: 'KbMoreLicense',
  components: { KbSecurityTip },
  data() {
    return { loading: true, info: {}, license: null, licenseContent: '', licenseFile: null }
  },
  computed: {
    statusLabel() {
      return { valid: '正常', expired: '已过期', invalid: '无效授权' }[this.info.licenseStatus] || '无效授权'
    },
    statusType() {
      return { valid: 'success', expired: 'warning', invalid: 'danger' }[this.info.licenseStatus] || 'info'
    }
  },
  created() { this.load() },
  methods: {
    load() {
      getLicenseCurrent().then(res => {
        this.info = res.data || {}
        this.license = this.info.license || null
        this.loading = false
      })
    },
    handleFile(file) { this.licenseFile = file.raw },
    upload() {
      if (this.licenseFile) {
        const fd = new FormData()
        fd.append('file', this.licenseFile)
        uploadLicenseFile(fd).then(() => { this.$modal.msgSuccess('上传成功'); this.load() })
      } else if (this.licenseContent) {
        uploadLicense({ content: this.licenseContent }).then(() => { this.$modal.msgSuccess('上传成功'); this.load() })
      } else {
        this.$modal.msgWarning('请填写或选择 License')
      }
    },
    verify() {
      verifyLicense({ content: this.licenseContent }).then(res => {
        this.$modal.msgSuccess(res.data.valid ? '校验通过' : '校验失败')
      })
    }
  }
}
</script>
<style scoped>.mt16 { margin-top: 16px; }.mt8 { margin-top: 8px; }</style>
