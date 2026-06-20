package com.ruoyi.kb.auth.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class KbLoginConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String provider;
    private String enabled;
    private String clientId;
    private String clientSecret;
    private String corpId;
    private String agentId;
    private String redirectUri;
    private String scope;
    private String bindMode;
    private String isAdminLogin;
    private String isEmployeeLogin;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
    public String getEnabled() { return enabled; }
    public void setEnabled(String enabled) { this.enabled = enabled; }
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    public String getClientSecret() { return clientSecret; }
    public void setClientSecret(String clientSecret) { this.clientSecret = clientSecret; }
    public String getCorpId() { return corpId; }
    public void setCorpId(String corpId) { this.corpId = corpId; }
    public String getAgentId() { return agentId; }
    public void setAgentId(String agentId) { this.agentId = agentId; }
    public String getRedirectUri() { return redirectUri; }
    public void setRedirectUri(String redirectUri) { this.redirectUri = redirectUri; }
    public String getScope() { return scope; }
    public void setScope(String scope) { this.scope = scope; }
    public String getBindMode() { return bindMode; }
    public void setBindMode(String bindMode) { this.bindMode = bindMode; }
    public String getIsAdminLogin() { return isAdminLogin; }
    public void setIsAdminLogin(String isAdminLogin) { this.isAdminLogin = isAdminLogin; }
    public String getIsEmployeeLogin() { return isEmployeeLogin; }
    public void setIsEmployeeLogin(String isEmployeeLogin) { this.isEmployeeLogin = isEmployeeLogin; }
}
