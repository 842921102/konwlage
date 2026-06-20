<template>
  <issue-board default-status="resolved" page-title="已解决" />
</template>
<script>
import IssueBoard from '../../components/IssueBoard'
export default { name: 'KbFeedbackResolved', components: { IssueBoard } }
</script>
