<template>
  <div class="app-container">
    <kb-security-tip />
    <el-card shadow="never" v-loading="loading">
      <div slot="header"><span>机器码</span></div>
      <p class="desc">机器码用于申请 License。基于服务器硬件信息生成，重启后保持不变。</p>
      <el-input v-model="machineCode" readonly>
        <el-button slot="append" @click="copy">复制</el-button>
      </el-input>
      <div class="mt16">
        <el-button type="primary" @click="download">下载机器码文件</el-button>
      </div>
      <el-alert class="mt16" type="info" :closable="false" title="生成说明" description="机器码由操作系统、主机名、MAC 地址、磁盘信息与本地盐值经 SHA-256 生成。请将机器码提供给授权方以获取 License 文件。" />
    </el-card>
  </div>
</template>
<script>
import KbSecurityTip from '@/views/kb/components/KbSecurityTip'
import { getMachineCode } from '@/api/kb/license/biz'

export default {
  name: 'KbMoreMachine',
  components: { KbSecurityTip },
  data() {
    return { loading: true, machineCode: '' }
  },
  created() {
    getMachineCode().then(res => { this.machineCode = (res.data && res.data.machineCode) || ''; this.loading = false })
  },
  methods: {
    copy() {
      navigator.clipboard.writeText(this.machineCode).then(() => this.$modal.msgSuccess('已复制'))
    },
    download() {
      const blob = new Blob([this.machineCode], { type: 'text/plain' })
      const a = document.createElement('a')
      a.href = URL.createObjectURL(blob)
      a.download = 'machine-code.txt'
      a.click()
    }
  }
}
</script>
<style scoped>.desc { color: #6b7280; margin-bottom: 12px; }.mt16 { margin-top: 16px; }</style>
