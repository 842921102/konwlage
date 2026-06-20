<template>
  <div class="app-container">
    <kb-security-tip />
    <el-card shadow="never" v-loading="loading">
      <div slot="header"><span>文件存储配置</span></div>
      <el-form ref="form" :model="form" label-width="140px" style="max-width: 720px">
        <el-form-item label="存储类型">
          <el-radio-group v-model="form.storageType">
            <el-radio label="local">本地存储</el-radio>
            <el-radio label="cos">腾讯云 COS</el-radio>
            <el-radio label="minio">MinIO（预留）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.storageType === 'local'" label="本地路径">
          <el-input v-model="form.localPath" placeholder="/upload" />
        </el-form-item>
        <el-form-item label="单文件大小(MB)">
          <el-input-number v-model="maxFileSizeMb" :min="1" :max="500" />
        </el-form-item>
        <el-form-item label="允许文件类型">
          <el-input v-model="form.allowFileTypes" placeholder="pdf,docx,txt,md" />
        </el-form-item>
        <template v-if="form.storageType === 'cos'">
          <el-form-item label="SecretId">
            <el-input v-model="form.cosSecretId" placeholder="腾讯云 API 密钥 SecretId" />
          </el-form-item>
          <el-form-item label="SecretKey">
            <el-input v-model="form.cosSecretKey" show-password placeholder="腾讯云 API 密钥 SecretKey" />
          </el-form-item>
          <el-form-item label="地域 Region">
            <el-select v-model="form.cosRegion" filterable allow-create placeholder="如 ap-guangzhou" style="width: 100%">
              <el-option v-for="item in cosRegions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="Bucket">
            <el-input v-model="form.cosBucket" placeholder="存储桶名称，如 knowl-1250000000" />
          </el-form-item>
          <el-form-item label="路径前缀">
            <el-input v-model="form.cosPathPrefix" placeholder="knowl/" />
            <div class="form-tip">对象将保存在 Bucket 的该目录下，建议以 / 结尾</div>
          </el-form-item>
        </template>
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
    return {
      loading: true,
      form: { storageType: 'local', cosPathPrefix: 'knowl/' },
      maxFileSizeMb: 50,
      cosRegions: [
        { label: '广州 ap-guangzhou', value: 'ap-guangzhou' },
        { label: '上海 ap-shanghai', value: 'ap-shanghai' },
        { label: '北京 ap-beijing', value: 'ap-beijing' },
        { label: '南京 ap-nanjing', value: 'ap-nanjing' },
        { label: '成都 ap-chengdu', value: 'ap-chengdu' },
        { label: '重庆 ap-chongqing', value: 'ap-chongqing' },
        { label: '香港 ap-hongkong', value: 'ap-hongkong' },
        { label: '新加坡 ap-singapore', value: 'ap-singapore' }
      ]
    }
  },
  created() {
    getStorageConfig().then(res => {
      this.form = res.data || { storageType: 'local', cosPathPrefix: 'knowl/' }
      if (!this.form.cosPathPrefix) this.form.cosPathPrefix = 'knowl/'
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
      const payload = { ...this.form, maxFileSize: this.maxFileSizeMb * 1024 * 1024 }
      testStorageConfig(payload).then(() => this.$modal.msgSuccess('连接成功')).catch(() => {})
    }
  }
}
</script>
<style scoped>
.form-tip { margin-top: 6px; font-size: 12px; color: #909399; line-height: 1.5; }
</style>
