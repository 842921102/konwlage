<template>
  <div class="app-container">
    <el-alert title="第三方登录密钥仅保存在服务端，页面展示已脱敏。未配置真实凭证时将自动走模拟登录。微信登录须绑定 RuoYi 系统用户，不会绕过权限体系。" type="info" show-icon :closable="false" class="mb8" />
    <el-table v-loading="loading" :data="configList">
      <el-table-column label="登录方式" prop="providerLabel" width="120" />
      <el-table-column label="启用" width="80" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.enabled === '1' ? 'success' : 'info'" size="mini">{{ scope.row.enabled === '1' ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="员工可用" width="90" align="center">
        <template slot-scope="scope">{{ scope.row.isEmployeeLogin === '1' ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column label="管理员可用" width="100" align="center">
        <template slot-scope="scope">{{ scope.row.isAdminLogin === '1' ? '是' : '否' }}</template>
      </el-table-column>
      <el-table-column label="绑定模式" width="130">
        <template slot-scope="scope">{{ bindModeLabel(scope.row.bindMode) }}</template>
      </el-table-column>
      <el-table-column label="AppID / 企业 ID" min-width="140" :show-overflow-tooltip="true">
        <template slot-scope="scope">{{ credentialDisplay(scope.row) }}</template>
      </el-table-column>
      <el-table-column label="密钥" width="100" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.clientSecretMasked || (scope.row.clientSecretConfigured ? '****' : '未配置') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template slot-scope="scope">
          <el-button size="mini" type="text" @click="openEdit(scope.row)" v-hasPermi="['kb:loginConfig:edit']">配置</el-button>
          <el-button size="mini" type="text" @click="handleTest(scope.row)" v-hasPermi="['kb:loginConfig:edit']">测试</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="dialogTitle" :visible.sync="open" width="680px" append-to-body @closed="resetForm">
      <el-form ref="formRef" :model="form" label-width="130px">
        <el-form-item label="启用"><el-switch v-model="form.enabled" active-value="1" inactive-value="0" /></el-form-item>
        <el-form-item label="员工登录"><el-switch v-model="form.isEmployeeLogin" active-value="1" inactive-value="0" /></el-form-item>
        <el-form-item label="管理员登录">
          <el-switch v-model="form.isAdminLogin" active-value="1" inactive-value="0" />
          <div v-if="isWechat || isWecom" class="form-tip">建议关闭，保留账号密码作为管理员兜底登录方式</div>
        </el-form-item>
        <el-form-item label="绑定模式">
          <el-select v-model="form.bindMode" style="width:100%">
            <el-option label="手机号自动匹配" value="mobile_auto" />
            <el-option label="管理员手动绑定" value="manual_bind" />
            <el-option label="申请加入（预留）" value="apply_join" />
          </el-select>
          <div v-if="isWechat" class="form-tip">微信扫码登录通常不返回手机号，建议使用「管理员手动绑定」或「申请加入」，勿默认手机号自动匹配。</div>
        </el-form-item>

        <template v-if="isWecom">
          <el-form-item label="企业 ID CorpId">
            <el-input v-model="form.corpId" placeholder="wwxxxxxxxxxxxxxxxx" />
            <div class="form-tip">来自企业微信管理后台 → 我的企业 → 企业信息 → 企业 ID</div>
          </el-form-item>
          <el-form-item label="应用 AgentId">
            <el-input v-model="form.agentId" placeholder="1000002" />
            <div class="form-tip">来自企业微信管理后台 → 应用管理 → 自建应用 → AgentId</div>
          </el-form-item>
          <el-form-item label="应用 Secret">
            <el-input v-model="form.clientSecret" type="password" :placeholder="secretPlaceholder" show-password />
            <div class="form-tip">来自企业微信管理后台 → 应用管理 → 自建应用 → Secret；保存后仅展示脱敏值</div>
            <div v-if="form.clientSecretConfigured && !form.clientSecret" class="form-tip">当前已配置：{{ form.clientSecretMasked || '****' }}</div>
          </el-form-item>
          <el-form-item label="回调地址">
            <el-input v-model="form.redirectUri" :placeholder="form.suggestedCallbackUrl">
              <el-button slot="append" @click="applySuggestedCallback">使用默认</el-button>
            </el-input>
            <div class="form-tip">默认：当前系统域名 + /kb/auth/wecom/callback，例如 {{ form.suggestedCallbackUrl || 'https://kb.example.com/kb/auth/wecom/callback' }}</div>
          </el-form-item>
          <el-form-item label="授权范围 Scope">
            <el-input v-model="form.scope" placeholder="snsapi_base" />
            <div class="form-tip">默认填写 snsapi_base</div>
          </el-form-item>
          <el-alert title="企业微信暂不需要 Client ID，请使用企业 ID 与应用 Secret 完成配置。" type="info" :closable="false" show-icon class="mb8" />
          <div class="provider-tip-block">
            <p>企业微信后台也需要配置可信域名：</p>
            <p>企业微信管理后台 → 应用管理 → 自建应用 → 网页授权及 JS-SDK → 可信域名。</p>
            <p>如果使用 PC 网页扫码登录，还需要配置：</p>
            <p>企业微信授权登录 → Web 网页 → 授权回调域。</p>
          </div>
        </template>

        <template v-else-if="isWechat">
          <el-alert title="个人微信扫码登录，适用于微信开放平台「网站应用」，与企业微信登录不同。" type="info" :closable="false" show-icon class="mb8" />
          <el-form-item label="AppID">
            <el-input v-model="form.clientId" placeholder="wx1234567890abcdef" />
            <div class="form-tip">微信开放平台 → 管理中心 → 网站应用 → AppID</div>
          </el-form-item>
          <el-form-item label="AppSecret">
            <el-input v-model="form.clientSecret" type="password" :placeholder="secretPlaceholder" show-password />
            <div class="form-tip">微信开放平台 → 管理中心 → 网站应用 → AppSecret；保存后仅展示脱敏值</div>
            <div v-if="form.clientSecretConfigured && !form.clientSecret" class="form-tip">当前已配置：{{ form.clientSecretMasked || '****' }}</div>
          </el-form-item>
          <el-form-item label="回调地址">
            <el-input v-model="form.redirectUri" :placeholder="form.suggestedCallbackUrl">
              <el-button slot="append" @click="applySuggestedCallback">使用默认</el-button>
            </el-input>
            <div class="form-tip">默认：当前系统域名 + /kb/auth/wechat/callback，例如 {{ form.suggestedCallbackUrl || 'https://kb.example.com/kb/auth/wechat/callback' }}</div>
          </el-form-item>
          <el-form-item label="Scope">
            <el-input v-model="form.scope" placeholder="snsapi_login" />
            <div class="form-tip">默认填写 snsapi_login</div>
          </el-form-item>
          <div class="provider-tip-block">
            <p>请在微信开放平台的网站应用中配置授权回调域，例如 kb.example.com。</p>
            <p>授权回调域通常填写域名，不填写完整路径。</p>
            <p>微信登录成功后必须绑定到 RuoYi 系统用户，未绑定账号无法直接进入系统。</p>
          </div>
        </template>

        <template v-else-if="form.provider === 'dingtalk'">
          <el-form-item label="Client ID"><el-input v-model="form.clientId" placeholder="留空则模拟登录" /></el-form-item>
          <el-form-item label="Client Secret">
            <el-input v-model="form.clientSecret" type="password" :placeholder="secretPlaceholder" show-password />
          </el-form-item>
          <el-form-item label="Agent ID"><el-input v-model="form.agentId" /></el-form-item>
          <el-form-item label="回调地址">
            <el-input v-model="form.redirectUri" :placeholder="form.suggestedCallbackUrl || defaultCallbackPlaceholder">
              <el-button slot="append" @click="applySuggestedCallback">使用默认</el-button>
            </el-input>
          </el-form-item>
          <el-form-item label="Scope"><el-input v-model="form.scope" /></el-form-item>
        </template>

        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listLoginConfig, updateLoginConfig, testLoginConfig } from '@/api/kb/loginConfig'

const BIND_MODE_LABELS = {
  mobile_auto: '手机号自动匹配',
  manual_bind: '管理员手动绑定',
  apply_join: '申请加入（预留）'
}

export default {
  name: 'KbLoginConfig',
  data() {
    return {
      loading: false,
      configList: [],
      open: false,
      form: {},
      secretPlaceholder: '不修改请留空'
    }
  },
  computed: {
    isWecom() {
      return this.form.provider === 'wecom'
    },
    isWechat() {
      return this.form.provider === 'wechat'
    },
    dialogTitle() {
      return '配置 - ' + (this.form.providerLabel || this.form.provider || '')
    },
    defaultCallbackPlaceholder() {
      return this.form.suggestedCallbackUrl || 'https://kb.example.com/kb/auth/' + (this.form.provider || 'provider') + '/callback'
    }
  },
  created() { this.getList() },
  methods: {
    bindModeLabel(mode) {
      return BIND_MODE_LABELS[mode] || mode || '-'
    },
    credentialDisplay(row) {
      if (row.provider === 'wecom') {
        return row.corpId || '未配置'
      }
      if (row.provider === 'wechat') {
        return row.clientId || '未配置'
      }
      return row.clientId || '未配置'
    },
    getList() {
      this.loading = true
      listLoginConfig().then(res => {
        this.configList = res.data || []
        this.loading = false
      })
    },
    applyProviderDefaults(form, provider) {
      if (provider === 'wecom') {
        if (!form.isEmployeeLogin) form.isEmployeeLogin = '1'
        if (!form.isAdminLogin) form.isAdminLogin = '0'
        if (!form.bindMode) form.bindMode = 'mobile_auto'
        if (!form.scope) form.scope = 'snsapi_base'
      } else if (provider === 'wechat') {
        if (!form.isEmployeeLogin) form.isEmployeeLogin = '1'
        if (!form.isAdminLogin) form.isAdminLogin = '0'
        if (!form.bindMode) form.bindMode = 'manual_bind'
        if (!form.scope) form.scope = 'snsapi_login'
      }
      if ((provider === 'wecom' || provider === 'wechat') && !form.redirectUri && form.suggestedCallbackUrl) {
        form.redirectUri = form.suggestedCallbackUrl
      }
    },
    openEdit(row) {
      const form = { ...row, clientSecret: '' }
      this.applyProviderDefaults(form, row.provider)
      this.form = form
      if (row.clientSecretConfigured) {
        this.secretPlaceholder = '已配置，不修改请留空'
      } else if (row.provider === 'wecom') {
        this.secretPlaceholder = '请输入应用 Secret'
      } else if (row.provider === 'wechat') {
        this.secretPlaceholder = '请输入 AppSecret'
      } else {
        this.secretPlaceholder = '请输入密钥'
      }
      this.open = true
    },
    applySuggestedCallback() {
      if (this.form.suggestedCallbackUrl) {
        this.form.redirectUri = this.form.suggestedCallbackUrl
      }
    },
    resetForm() {
      this.form = {}
      this.secretPlaceholder = '不修改请留空'
    },
    submit() {
      const payload = { ...this.form }
      if (!payload.clientSecret) delete payload.clientSecret
      if (payload.provider === 'wecom') {
        delete payload.clientId
      }
      updateLoginConfig(payload).then(() => {
        this.$modal.msgSuccess('保存成功')
        this.open = false
        this.getList()
      })
    },
    handleTest(row) {
      testLoginConfig(row.provider).then(res => {
        this.$modal.msgSuccess((res.data && res.data.message) || '测试完成')
      })
    }
  }
}
</script>

<style scoped>
.form-tip {
  margin-top: 4px;
  color: #909399;
  font-size: 12px;
  line-height: 1.5;
}
.provider-tip-block {
  margin-top: 8px;
  padding: 12px 14px;
  background: #f4f4f5;
  border-radius: 4px;
  color: #606266;
  font-size: 12px;
  line-height: 1.7;
}
.provider-tip-block p {
  margin: 0 0 6px;
}
.provider-tip-block p:last-child {
  margin-bottom: 0;
}
.mb8 {
  margin-bottom: 8px;
}
</style>
