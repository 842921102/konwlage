<template>
  <div class="app-container">
    <el-card shadow="never">
      <div slot="header"><span>文档上传</span></div>
      <el-form ref="form" :model="form" label-width="100px" style="max-width: 640px">
        <el-form-item label="知识空间" required>
          <el-select v-model="form.spaceId" placeholder="请选择知识空间" style="width: 100%">
            <el-option v-for="space in spaces" :key="space.id" :label="space.spaceName" :value="space.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="文档文件" required>
          <el-upload
            ref="upload"
            :auto-upload="false"
            :limit="1"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            drag
            action="#"
          >
            <i class="el-icon-upload" />
            <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
            <div slot="tip" class="el-upload__tip">支持 PDF、Word、Excel 等常见格式，上传后进入待审核状态</div>
          </el-upload>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="uploading" @click="submitUpload">上传并提交审核</el-button>
          <el-button @click="$router.push('/kb/knowledge/document')">查看文档列表</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { listSpaces, uploadDocument } from '@/api/kb/portal'

export default {
  name: 'KbDocumentUpload',
  data() {
    return {
      spaces: [],
      file: null,
      uploading: false,
      form: { spaceId: null }
    }
  },
  created() {
    listSpaces().then(res => {
      this.spaces = res.data || []
      if (this.spaces.length) this.form.spaceId = this.spaces[0].id
    })
  },
  methods: {
    handleFileChange(file) {
      this.file = file.raw
    },
    handleFileRemove() {
      this.file = null
    },
    submitUpload() {
      if (!this.form.spaceId) {
        this.$message.warning('请选择知识空间')
        return
      }
      if (!this.file) {
        this.$message.warning('请选择文件')
        return
      }
      const data = new FormData()
      data.append('file', this.file)
      data.append('spaceId', this.form.spaceId)
      this.uploading = true
      uploadDocument(data).then(() => {
        this.$modal.msgSuccess('上传成功，已进入文档审核流程')
        this.file = null
        this.$refs.upload.clearFiles()
      }).finally(() => {
        this.uploading = false
      })
    }
  }
}
</script>
