<template>
  <div class="app-container">
    <kb-security-tip />
    <el-card shadow="never" v-loading="loading">
      <div slot="header"><span>文件存储配置</span></div>
      <el-form ref="form" :model="form" label-width="140px" style="max-width: 720px">
        <el-form-item label="存储类型">
          <el-radio-group v-model="form.storageType">
            <el-radio label="local">本地存储</el-radio>
            <el-radio label="minio">MinIO（预留）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="本地路径"><el-input v-model="form.localPath" /></el-form-item>
        <el-form-item label="单文件大小(MB)"><el-input-number v-model="maxFileSizeMb" :min="1" :max="500" /></el-form-item>
        <el-form-item label="允许文件类型"><el-input v-model="form.allowFileTypes" placeholder="pdf,docx,txt,md" /></el-form-item>
        <template v-if="form.storageType === 'minio'">
          <el-form-item label="MinIO 地址"><el-input v-model="form.minioEndpoint" /></el-form-item>
          <el-form-item label="Bucket"><el-input v-model="form.minioBucket" /></el-form-item>
          <el-form-item label="Access Key"><el-input v-model="form.minioAccessKey" show-password /></el-form-item>
          <el-form-item label="Secret Key"><el-input v-model="form.minioSecretKey" show-password /></el-form-item>
        </template>
        <el-form-item>
          <el-button v-hasPermi="['kb:storage:edit']" type="primary" @click="submit">保存</el-button>
          <el-button @click="test">测试连接</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>
<script>
import KbSecurityTip from '@/views/kb/components/KbSecurityTip'
import { getStorageConfig, saveStorageConfig, testStorageConfig } from '@/api/kb/system/storage'

export default {
  name: 'KbMoreStorage',
  components: { KbSecurityTip },
  data() {
    return { loading: true, form: { storageType: 'local' }, maxFileSizeMb: 50 }
  },
  created() {
    getStorageConfig().then(res => {
      this.form = res.data || { storageType: 'local' }
      this.maxFileSizeMb = this.form.maxFileSize ? Math.round(this.form.maxFileSize / 1024 / 1024) : 50
      this.loading = false
    })
  },
  methods: {
    submit() {
      this.form.maxFileSize = this.maxFileSizeMb * 1024 * 1024
      saveStorageConfig(this.form).then(() => this.$modal.msgSuccess('保存成功'))
    },
    test() {
      testStorageConfig(this.form).then(() => this.$modal.msgSuccess('连接成功'))
    }
  }
}
</script>
