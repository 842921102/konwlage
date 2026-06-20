package com.ruoyi.kb.auth.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.auth.domain.KbLoginConfig;
import com.ruoyi.kb.auth.mapper.KbLoginConfigMapper;

@Service
public class KbLoginConfigService {
    @Autowired
    private KbLoginConfigMapper loginConfigMapper;

    @Value("${kb.social.public-base-url:http://localhost:8080}")
    private String publicBaseUrl;

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    public List<Map<String, Object>> listConfigs() {
        return loginConfigMapper.selectList(new KbLoginConfig()).stream()
            .map(this::toView)
            .collect(Collectors.toList());
    }

    public Map<String, Object> getConfig(String provider) {
        KbLoginConfig config = loginConfigMapper.selectByProvider(provider);
        return config == null ? null : toView(config);
    }

    public int updateConfig(KbLoginConfig config, String operator) {
        KbLoginConfig existing = loginConfigMapper.selectByProvider(config.getProvider());
        if (existing == null) {
            applyProviderDefaults(config);
            config.setCreateBy(operator);
            return loginConfigMapper.insert(config);
        }
        config.setId(existing.getId());
        config.setUpdateBy(operator);
        if (StringUtils.isEmpty(config.getClientSecret())) {
            config.setClientSecret(null);
        }
        if ("wecom".equals(config.getProvider())) {
            config.setClientId("");
        }
        return loginConfigMapper.update(config);
    }

    public Map<String, Object> testConfig(String provider) {
        KbLoginConfig config = loginConfigMapper.selectByProvider(provider);
        Map<String, Object> result = new HashMap<>();
        if (config == null) {
            result.put("success", false);
            result.put("message", "config not found");
            return result;
        }
        boolean mock = isMockMode(config);
        result.put("success", true);
        result.put("mock", mock);
        result.put("message", mock ? mockModeMessage(config.getProvider()) : readyMessage(config.getProvider()));
        result.put("provider", provider);
        return result;
    }

    public static boolean isMockMode(KbLoginConfig config) {
        if (config == null) {
            return true;
        }
        if ("wecom".equals(config.getProvider())) {
            return StringUtils.isEmpty(config.getCorpId()) || StringUtils.isEmpty(config.getClientSecret());
        }
        if ("wechat".equals(config.getProvider())) {
            return StringUtils.isEmpty(config.getClientId()) || StringUtils.isEmpty(config.getClientSecret());
        }
        return StringUtils.isEmpty(config.getClientId());
    }

    public String buildSuggestedCallbackUrl(String provider) {
        String base = StringUtils.isNotEmpty(publicBaseUrl) ? publicBaseUrl.trim() : "http://localhost:8080";
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        String prefix = normalizeContextPath(contextPath);
        return base + prefix + "/kb/auth/" + provider + "/callback";
    }

    private String normalizeContextPath(String path) {
        if (StringUtils.isEmpty(path) || "/".equals(path)) {
            return "";
        }
        return path.startsWith("/") ? path : "/" + path;
    }

    private void applyProviderDefaults(KbLoginConfig config) {
        if ("wecom".equals(config.getProvider())) {
            applyWecomDefaults(config);
        } else if ("wechat".equals(config.getProvider())) {
            applyWechatDefaults(config);
        }
    }

    private void applyWecomDefaults(KbLoginConfig config) {
        if (StringUtils.isEmpty(config.getIsEmployeeLogin())) {
            config.setIsEmployeeLogin("1");
        }
        if (StringUtils.isEmpty(config.getIsAdminLogin())) {
            config.setIsAdminLogin("0");
        }
        if (StringUtils.isEmpty(config.getBindMode())) {
            config.setBindMode("mobile_auto");
        }
        if (StringUtils.isEmpty(config.getScope())) {
            config.setScope("snsapi_base");
        }
        if (StringUtils.isEmpty(config.getRedirectUri())) {
            config.setRedirectUri(buildSuggestedCallbackUrl("wecom"));
        }
    }

    private void applyWechatDefaults(KbLoginConfig config) {
        if (StringUtils.isEmpty(config.getIsEmployeeLogin())) {
            config.setIsEmployeeLogin("1");
        }
        if (StringUtils.isEmpty(config.getIsAdminLogin())) {
            config.setIsAdminLogin("0");
        }
        if (StringUtils.isEmpty(config.getBindMode())) {
            config.setBindMode("manual_bind");
        }
        if (StringUtils.isEmpty(config.getScope())) {
            config.setScope("snsapi_login");
        }
        if (StringUtils.isEmpty(config.getRedirectUri())) {
            config.setRedirectUri(buildSuggestedCallbackUrl("wechat"));
        }
    }

    private Map<String, Object> toView(KbLoginConfig config) {
        Map<String, Object> view = new HashMap<>();
        view.put("id", config.getId());
        view.put("provider", config.getProvider());
        view.put("providerLabel", providerLabel(config.getProvider()));
        view.put("enabled", config.getEnabled());
        view.put("clientId", config.getClientId());
        view.put("clientSecretMasked", maskSecret(config.getClientSecret()));
        view.put("clientSecretConfigured", StringUtils.isNotEmpty(config.getClientSecret()));
        view.put("corpId", config.getCorpId());
        view.put("agentId", config.getAgentId());
        view.put("redirectUri", config.getRedirectUri());
        view.put("scope", config.getScope());
        view.put("bindMode", config.getBindMode());
        view.put("isAdminLogin", config.getIsAdminLogin());
        view.put("isEmployeeLogin", config.getIsEmployeeLogin());
        view.put("remark", config.getRemark());
        view.put("suggestedCallbackUrl", buildSuggestedCallbackUrl(config.getProvider()));
        view.put("mock", isMockMode(config));
        return view;
    }

    public static String maskSecret(String secret) {
        if (StringUtils.isEmpty(secret)) {
            return "";
        }
        if (secret.length() <= 4) {
            return "****";
        }
        return "****" + secret.substring(secret.length() - 4);
    }

    private String providerLabel(String provider) {
        switch (provider) {
            case "password": return "\u8d26\u53f7\u5bc6\u7801";
            case "dingtalk": return "\u9489\u9489";
            case "wecom": return "\u4f01\u4e1a\u5fae\u4fe1";
            case "wechat": return "\u5fae\u4fe1\u626b\u7801";
            default: return provider;
        }
    }

    private String mockModeMessage(String provider) {
        if ("wecom".equals(provider)) {
            return "\u6a21\u62df\u6a21\u5f0f\uff08\u672a\u914d\u7f6e\u4f01\u4e1a ID \u6216\u5e94\u7528 Secret\uff09";
        }
        if ("wechat".equals(provider)) {
            return "\u6a21\u62df\u6a21\u5f0f\uff08\u672a\u914d\u7f6e AppID \u6216 AppSecret\uff09";
        }
        return "\u6a21\u62df\u6a21\u5f0f\uff08\u672a\u914d\u7f6e Client ID\uff09";
    }

    private String readyMessage(String provider) {
        if ("wecom".equals(provider)) {
            return "\u4f01\u4e1a\u5fae\u4fe1\u914d\u7f6e\u5df2\u4fdd\u5b58\uff0c\u53ef\u8fdb\u884c\u771f\u5b9e OAuth \u767b\u5f55";
        }
        if ("wechat".equals(provider)) {
            return "\u5fae\u4fe1\u914d\u7f6e\u5df2\u4fdd\u5b58\uff0c\u53ef\u8fdb\u884c\u771f\u5b9e\u626b\u7801\u767b\u5f55";
        }
        return "\u914d\u7f6e\u5df2\u4fdd\u5b58\uff0c\u53ef\u8fdb\u884c\u771f\u5b9e OAuth \u767b\u5f55";
    }
}
