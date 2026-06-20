<template>
  <div class="kb-search-sub">
    <div class="kb-search-sub__header">
      <h2>搜索知识</h2>
      <el-input
        v-model="keyword"
        placeholder="输入知识标题或内容关键词"
        prefix-icon="el-icon-search"
        clearable
        @keyup.enter.native="doSearch"
      />
      <el-button type="primary" style="margin-top:12px" @click="doSearch">搜索</el-button>
    </div>
    <el-empty v-if="!results.length" description="输入关键词开始搜索（接口接入中）" />
    <div v-else class="kb-search-sub__list">
      <div v-for="(item, i) in results" :key="i" class="kb-search-sub__item">{{ item }}</div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'KbSearchKnowledge',
  data() {
    return { keyword: '', results: [] }
  },
  methods: {
    doSearch() {
      if (!this.keyword.trim()) return
      this.results = ['搜索结果接口接入中：' + this.keyword]
    }
  }
}
</script>

<style lang="scss" scoped>
.kb-search-sub { max-width: 760px; margin: 40px auto; padding: 0 24px; }
.kb-search-sub__header h2 { margin: 0 0 16px; font-size: 20px; color: #111827; }
.kb-search-sub__item { padding: 14px 16px; background: #fff; border: 1px solid #e5e7eb; border-radius: 10px; margin-bottom: 10px; font-size: 14px; }
</style>
