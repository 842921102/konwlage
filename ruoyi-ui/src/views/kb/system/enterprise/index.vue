<template>
  <div class="app-container">
    <el-card shadow="never" v-loading="loading">
      <div slot="header"><span>企业信息</span></div>
      <el-form ref="form" :model="form" label-width="140px" style="max-width: 640px">
        <el-form-item label="企业名称"><el-input v-model="form.enterpriseName" /></el-form-item>
        <el-form-item label="统一社会信用代码"><el-input v-model="form.creditCode" /></el-form-item>
        <el-form-item label="联系人"><el-input v-model="form.contactName" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="form.contactPhone" /></el-form-item>
        <el-form-item label="系统名称"><el-input v-model="form.systemName" /></el-form-item>
        <el-form-item label="部署类型">
          <el-select v-model="form.deploymentType" style="width: 100%">
            <el-option label="私有化部署" value="private" />
            <el-option label="混合部署" value="hybrid" />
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
import { getEnterpriseInfo, updateEnterprise } from '@/api/kb/system/enterprise'

export default {
  name: 'KbEnterprise',
  data() {
    return {
      loading: true,
      form: {}
    }
  },
  created() {
    getEnterpriseInfo().then(res => {
      this.form = res.data || {}
      this.loading = false
    })
  },
  methods: {
    submit() {
      updateEnterprise(this.form).then(() => {
        this.$modal.msgSuccess('保存成功')
      })
    }
  }
}
</script>
