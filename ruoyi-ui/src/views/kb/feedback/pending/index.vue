<template>
  <issue-board default-status="pending" page-title="待处理" />
</template>
<script>
import IssueBoard from '@/views/kb/components/IssueBoard'
export default { name: 'KbFeedbackPending', components: { IssueBoard } }
</script>
