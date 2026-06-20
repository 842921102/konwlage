<template>
  <el-alert type="warning" :closable="false" show-icon class="kb-security-tip">
    本系统为私有化部署系统，客户文档、问答记录、知识库索引默认保存在客户部署环境中。请勿将 API Key、License 文件、备份文件泄露给无关人员。
  </el-alert>
</template>
<script>
export default { name: 'KbSecurityTip' }
</script>
<style scoped>
.kb-security-tip { margin-bottom: 16px; }
</style>
