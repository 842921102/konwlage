<template>
  <issue-board default-status="closed" page-title="已关闭" />
</template>
<script>
import IssueBoard from '../../components/IssueBoard'
export default { name: 'KbFeedbackClosed', components: { IssueBoard } }
</script>
