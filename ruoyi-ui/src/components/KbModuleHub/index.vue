<template>
  <div class="kb-module-hub" :class="'kb-module-hub--' + theme">
    <header class="kb-module-hub__hero">
      <div class="kb-module-hub__hero-inner">
        <div class="kb-module-hub__hero-text">
          <span v-if="badge" class="kb-module-hub__badge">{{ badge }}</span>
          <h1>{{ title }}</h1>
          <p>{{ subtitle }}</p>
        </div>
        <div v-if="$slots.heroActions" class="kb-module-hub__hero-actions">
          <slot name="heroActions" />
        </div>
      </div>
    </header>

    <div class="kb-module-hub__body">
      <section v-if="stats.length" class="kb-module-hub__stats">
        <component
          :is="stat.path ? 'router-link' : 'div'"
          v-for="stat in stats"
          :key="stat.label"
          :to="stat.path"
          class="kb-module-hub__stat"
          :class="'kb-module-hub__stat--' + (stat.tone || 'default')"
        >
          <div class="kb-module-hub__stat-icon">
            <i :class="stat.icon" />
          </div>
          <div class="kb-module-hub__stat-meta">
            <strong>{{ stat.value }}</strong>
            <span>{{ stat.label }}</span>
          </div>
        </component>
      </section>

      <slot />

      <section v-if="modules.length" class="kb-module-hub__modules">
        <div class="kb-module-hub__section-head">
          <h2>{{ modulesTitle }}</h2>
          <p v-if="modulesDesc">{{ modulesDesc }}</p>
        </div>
        <div class="kb-module-hub__grid">
          <router-link
            v-for="item in modules"
            :key="item.path"
            :to="item.path"
            class="kb-module-card"
            :class="'kb-module-card--' + (item.tone || 'blue')"
          >
            <div class="kb-module-card__icon">
              <i :class="item.icon" />
            </div>
            <div class="kb-module-card__body">
              <h3>{{ item.title }}</h3>
              <p>{{ item.desc }}</p>
            </div>
            <i class="el-icon-arrow-right kb-module-card__arrow" />
          </router-link>
        </div>
      </section>

      <section v-if="recentTitle" class="kb-module-hub__recent">
        <div class="kb-module-hub__section-head kb-module-hub__section-head--row">
          <div>
            <h2>{{ recentTitle }}</h2>
            <p v-if="recentDesc">{{ recentDesc }}</p>
          </div>
          <router-link v-if="recentLink" :to="recentLink.path" class="kb-module-hub__link">
            {{ recentLink.label }} <i class="el-icon-arrow-right" />
          </router-link>
        </div>
        <div v-loading="recentLoading" class="kb-module-hub__recent-panel">
          <slot name="recent">
            <div v-if="!recentLoading && !recentEmpty" class="kb-module-hub__empty">暂无数据</div>
          </slot>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
export default {
  name: 'KbModuleHub',
  props: {
    title: { type: String, required: true },
    subtitle: { type: String, default: '' },
    badge: { type: String, default: '' },
    theme: { type: String, default: 'blue' },
    stats: { type: Array, default: () => [] },
    modules: { type: Array, default: () => [] },
    modulesTitle: { type: String, default: '功能模块' },
    modulesDesc: { type: String, default: '' },
    recentTitle: { type: String, default: '' },
    recentDesc: { type: String, default: '' },
    recentLink: { type: Object, default: null },
    recentLoading: { type: Boolean, default: false },
    recentEmpty: { type: Boolean, default: true }
  }
}
</script>
