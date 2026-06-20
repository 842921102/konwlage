<template>
  <div class="kb-profile-page">
    <div class="kb-profile-shell">
      <section class="kb-profile-hero">
        <div class="kb-profile-hero__main">
          <userAvatar />
          <div class="kb-profile-hero__info">
            <div class="kb-profile-hero__title-row">
              <h2>{{ user.nickName || user.userName || '—' }}</h2>
              <span v-if="roleGroup" class="kb-profile-badge">{{ roleGroup }}</span>
            </div>
            <p class="kb-profile-hero__sub">@{{ user.userName || '—' }}</p>
            <div class="kb-profile-hero__tags">
              <span v-if="user.dept"><i class="el-icon-office-building" />{{ user.dept.deptName }}<template v-if="postGroup"> · {{ postGroup }}</template></span>
              <span v-if="user.email"><i class="el-icon-message" />{{ user.email }}</span>
              <span v-if="user.phonenumber"><i class="el-icon-mobile-phone" />{{ user.phonenumber }}</span>
              <span v-if="user.createTime"><i class="el-icon-time" />注册于 {{ user.createTime }}</span>
            </div>
          </div>
        </div>
      </section>

      <section class="kb-profile-panel">
        <div class="kb-profile-nav">
          <button
            type="button"
            class="kb-profile-nav__item"
            :class="{ 'is-active': selectedTab === 'userinfo' }"
            @click="selectedTab = 'userinfo'"
          >
            基本资料
          </button>
          <button
            type="button"
            class="kb-profile-nav__item"
            :class="{ 'is-active': selectedTab === 'resetPwd' }"
            @click="selectedTab = 'resetPwd'"
          >
            修改密码
          </button>
        </div>

        <div class="kb-profile-panel__body">
          <userInfo v-show="selectedTab === 'userinfo'" :user="user" />
          <resetPwd v-show="selectedTab === 'resetPwd'" />
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import userAvatar from "./userAvatar"
import userInfo from "./userInfo"
import resetPwd from "./resetPwd"
import { getUserProfile } from "@/api/system/user"

export default {
  name: "Profile",
  components: { userAvatar, userInfo, resetPwd },
  data() {
    return {
      user: {},
      roleGroup: "",
      postGroup: "",
      selectedTab: "userinfo"
    }
  },
  created() {
    const activeTab = this.$route.params && this.$route.params.activeTab
    if (activeTab) {
      this.selectedTab = activeTab
    }
    this.getUser()
  },
  methods: {
    getUser() {
      getUserProfile().then(response => {
        this.user = response.data
        this.roleGroup = response.roleGroup
        this.postGroup = response.postGroup
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.kb-profile-page {
  min-height: calc(100vh - 57px);
  padding: 40px 24px 56px;
  background:
    radial-gradient(circle at top right, rgba(37, 99, 235, 0.08), transparent 28%),
    #f8fafc;
}

.kb-profile-shell {
  max-width: 760px;
  margin: 0 auto;
}

.kb-profile-hero {
  background: linear-gradient(135deg, #ffffff 0%, #f8fbff 100%);
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  padding: 28px 32px;
  box-shadow: 0 8px 30px rgba(15, 23, 42, 0.06);
  margin-bottom: 20px;

  &__main {
    display: flex;
    align-items: center;
    gap: 24px;
  }

  ::v-deep .user-info-head {
    flex-shrink: 0;
  }

  &__info {
    flex: 1;
    min-width: 0;
  }

  &__title-row {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
    margin-bottom: 6px;

    h2 {
      margin: 0;
      font-size: 24px;
      font-weight: 600;
      color: #111827;
      line-height: 1.2;
    }
  }

  &__sub {
    margin: 0 0 14px;
    font-size: 14px;
    color: #6b7280;
  }

  &__tags {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;

    span {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      padding: 6px 12px;
      border-radius: 999px;
      background: #fff;
      border: 1px solid #e5e7eb;
      font-size: 13px;
      color: #4b5563;
      line-height: 1.4;

      i {
        color: #2563eb;
        font-size: 14px;
      }
    }
  }
}

.kb-profile-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 999px;
  background: #eff6ff;
  color: #2563eb;
  font-size: 12px;
  font-weight: 600;
}

.kb-profile-panel {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(15, 23, 42, 0.05);
}

.kb-profile-nav {
  display: flex;
  gap: 8px;
  padding: 16px 20px 0;
  border-bottom: 1px solid #f3f4f6;

  &__item {
    position: relative;
    border: none;
    background: transparent;
    padding: 12px 18px;
    font-size: 14px;
    font-weight: 500;
    color: #6b7280;
    cursor: pointer;
    border-radius: 10px 10px 0 0;
    transition: color 0.2s ease, background 0.2s ease;

    &:hover {
      color: #2563eb;
      background: #f8fafc;
    }

    &.is-active {
      color: #2563eb;
      background: #eff6ff;
      font-weight: 600;

      &::after {
        content: '';
        position: absolute;
        left: 18px;
        right: 18px;
        bottom: -1px;
        height: 2px;
        background: #2563eb;
        border-radius: 2px 2px 0 0;
      }
    }
  }
}

.kb-profile-panel__body {
  padding: 28px 32px 32px;
}

@media (max-width: 640px) {
  .kb-profile-page {
    padding: 24px 16px 40px;
  }

  .kb-profile-hero {
    padding: 24px 20px;

    &__main {
      flex-direction: column;
      align-items: flex-start;
    }
  }

  .kb-profile-panel__body {
    padding: 20px;
  }
}
</style>
