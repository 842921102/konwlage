<template>
  <div class="product-intro">
    <div class="product-intro__brand">
      <div class="product-intro__logo">KB</div>
      <div>
        <div class="product-intro__system-name">企业私有化 AI 知识库</div>
        <div class="product-intro__tagline">Enterprise Private AI Knowledge Base</div>
      </div>
    </div>

    <h1 class="product-intro__headline">让企业资料真正被搜索、被使用、被沉淀</h1>
    <p class="product-intro__subhead">
      把企业制度、流程、培训资料、产品文档、FAQ 统一沉淀为可搜索、可追溯、可维护的 AI 知识库。员工可以搜索文件、查询知识，也可以直接向 AI 提问。
    </p>
    <p class="product-intro__privacy">
      资料部署在企业自己的服务器中，文档、数据库、问答记录和知识库索引均保存在客户自己的环境内。
    </p>

    <div class="product-intro__features">
      <div v-for="item in features" :key="item.title" class="feature-card">
        <div class="feature-card__icon">{{ item.icon }}</div>
        <div class="feature-card__body">
          <div class="feature-card__title">{{ item.title }}</div>
          <div class="feature-card__desc">{{ item.desc }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ProductIntro',
  data() {
    return {
      features: [
        { icon: '搜', title: '企业知识搜索', desc: '统一搜索企业文档、FAQ、历史问答和知识空间。' },
        { icon: '问', title: 'AI 智能问答', desc: '员工可以基于企业资料直接提问，回答支持引用来源。' },
        { icon: '锁', title: '权限安全可控', desc: '资料可按部门、角色、人员设置访问权限。' },
        { icon: '私', title: '私有化部署', desc: '系统部署在客户自己的服务器，资料不托管到平台方。' }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.product-intro { max-width: 640px; padding: 48px 56px; }
.product-intro__brand { display: flex; align-items: center; gap: 14px; margin-bottom: 36px; }
.product-intro__logo { width: 48px; height: 48px; border-radius: 12px; background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%); color: #fff; font-size: 18px; font-weight: 700; display: flex; align-items: center; justify-content: center; box-shadow: 0 8px 20px rgba(37, 99, 235, 0.25); }
.product-intro__system-name { font-size: 20px; font-weight: 600; color: #111827; line-height: 1.3; }
.product-intro__tagline { margin-top: 4px; font-size: 12px; color: #6b7280; letter-spacing: 0.02em; }
.product-intro__headline { margin: 0 0 16px; font-size: 28px; font-weight: 700; line-height: 1.35; color: #111827; }
.product-intro__subhead { margin: 0 0 16px; font-size: 15px; line-height: 1.75; color: #4b5563; }
.product-intro__privacy { margin: 0 0 32px; padding: 12px 16px; background: rgba(255, 255, 255, 0.72); border: 1px solid rgba(37, 99, 235, 0.12); border-radius: 10px; font-size: 13px; line-height: 1.65; color: #374151; }
.product-intro__features { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
.feature-card { display: flex; gap: 12px; padding: 16px; background: rgba(255, 255, 255, 0.85); border: 1px solid rgba(226, 232, 240, 0.9); border-radius: 12px; transition: box-shadow 0.2s ease, transform 0.2s ease; }
.feature-card:hover { box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06); transform: translateY(-1px); }
.feature-card__icon { flex-shrink: 0; width: 36px; height: 36px; border-radius: 10px; background: #eff6ff; color: #2563eb; font-size: 14px; font-weight: 700; display: flex; align-items: center; justify-content: center; }
.feature-card__title { font-size: 14px; font-weight: 600; color: #111827; margin-bottom: 4px; }
.feature-card__desc { font-size: 12px; line-height: 1.55; color: #6b7280; }
@media (max-width: 1100px) {
  .product-intro { padding: 32px 28px; }
  .product-intro__features { grid-template-columns: 1fr; }
  .product-intro__headline { font-size: 24px; }
}
</style>
