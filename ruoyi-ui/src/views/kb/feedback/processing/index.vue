<template>
  <issue-board default-status="processing" page-title="处理中" />
</template>
<script>
import IssueBoard from '../../components/IssueBoard'
export default { name: 'KbFeedbackProcessing', components: { IssueBoard } }
</script>
