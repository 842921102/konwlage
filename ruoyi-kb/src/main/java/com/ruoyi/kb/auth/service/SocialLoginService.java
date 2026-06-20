package com.ruoyi.kb.auth.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.enums.UserStatus;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.kb.audit.service.KbAuditService;
import com.ruoyi.kb.auth.adapter.SocialLoginAdapter;
import com.ruoyi.kb.auth.domain.KbLoginConfig;
import com.ruoyi.kb.auth.domain.KbUserSocialBind;
import com.ruoyi.kb.auth.domain.ThirdUserInfo;
import com.ruoyi.kb.auth.mapper.KbLoginConfigMapper;
import com.ruoyi.kb.auth.mapper.KbUserSocialBindMapper;
import com.ruoyi.system.service.ISysUserService;

@Service
public class SocialLoginService {
    private static final String STATE_KEY = "kb:social:state:";
    private static final int STATE_TTL_MINUTES = 10;

    @Autowired
    private List<SocialLoginAdapter> adapters;
    @Autowired
    private KbLoginConfigMapper loginConfigMapper;
    @Autowired
    private KbUserSocialBindMapper bindMapper;
    @Autowired
    private ISysUserService userService;
    @Autowired
    private ISocialLoginTokenBridge tokenBridge;
    @Autowired
    private RedisCache redisCache;
    @Autowired
    private KbAuditService auditService;

    @Value("${kb.social.frontend-redirect:http://localhost:80/login/social-callback}")
    private String frontendRedirect;

    @Value("${kb.social.public-base-url:http://localhost:8110}")
    private String publicBaseUrl;

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    public Map<String, Object> getLoginUrl(String provider) {
        KbLoginConfig config = requireEnabledConfig(provider, true);
        SocialLoginAdapter adapter = getAdapter(provider);
        String state = IdUtils.fastSimpleUUID();
        redisCache.setCacheObject(STATE_KEY + state, provider, STATE_TTL_MINUTES, TimeUnit.MINUTES);
        if (StringUtils.isEmpty(config.getRedirectUri())) {
            config.setRedirectUri(buildCallbackUrl(provider));
        }
        String loginUrl = adapter.buildAuthorizeUrl(config, state);
        Map<String, Object> result = new HashMap<>();
        result.put("provider", provider);
        result.put("state", state);
        result.put("loginUrl", loginUrl);
        result.put("mock", KbLoginConfigService.isMockMode(config));
        return result;
    }

    public String handleCallback(String provider, String code, String state) {
        validateState(provider, state);
        KbLoginConfig config = requireEnabledConfig(provider, true);
        ThirdUserInfo thirdUser = getThirdUserInfo(provider, code);
        Map<String, Object> loginResult = loginOrBind(thirdUser, config);
        String token = String.valueOf(loginResult.get("token"));
        return frontendRedirect + "?token=" + token;
    }

    public Map<String, Object> handleCallbackJson(String provider, String code, String state) {
        validateState(provider, state);
        KbLoginConfig config = requireEnabledConfig(provider, true);
        ThirdUserInfo thirdUser = getThirdUserInfo(provider, code);
        return loginOrBind(thirdUser, config);
    }

    public ThirdUserInfo getThirdUserInfo(String provider, String code) {
        KbLoginConfig config = loginConfigMapper.selectByProvider(provider);
        return getAdapter(provider).getUserInfo(config, code);
    }

    @Transactional
    public Map<String, Object> loginOrBind(ThirdUserInfo thirdUser, KbLoginConfig config) {
        if (thirdUser == null || StringUtils.isEmpty(thirdUser.getOpenId())) {
            throw new ServiceException("third-party user info invalid");
        }
        KbUserSocialBind existing = bindMapper.selectByProviderAndOpenId(thirdUser.getProvider(), thirdUser.getOpenId());
        if (existing != null && existing.getUserId() != null) {
            return issueToken(existing.getUserId(), thirdUser, existing);
        }
        String bindMode = config != null ? config.getBindMode() : "mobile_auto";
        if ("wechat".equals(thirdUser.getProvider()) && "mobile_auto".equals(bindMode)
            && StringUtils.isEmpty(thirdUser.getMobile())) {
            throw new ServiceException("wechat mobile unavailable, use manual bind");
        }
        if ("manual_bind".equals(bindMode)) {
            throw new ServiceException("account not bound, contact admin");
        }
        if ("apply_join".equals(bindMode)) {
            throw new ServiceException("apply_join_required");
        }
        SysUser user = matchUserByMobile(thirdUser.getMobile());
        if (user == null) {
            throw new ServiceException("mobile not matched, contact admin");
        }
        bindUser(thirdUser.getProvider(), thirdUser, user.getUserId(), "system");
        return issueToken(user.getUserId(), thirdUser, null);
    }

    @Transactional
    public void bindUser(String provider, ThirdUserInfo thirdUser, Long userId, String operator) {
        KbUserSocialBind bind = new KbUserSocialBind();
        bind.setUserId(userId);
        bind.setProvider(provider);
        bind.setOpenId(thirdUser.getOpenId());
        bind.setUnionId(thirdUser.getUnionId());
        bind.setExternalUserId(thirdUser.getExternalUserId());
        bind.setExternalUnionId(thirdUser.getExternalUnionId());
        bind.setNickname(thirdUser.getNickname());
        bind.setAvatar(thirdUser.getAvatar());
        bind.setMobile(thirdUser.getMobile());
        bind.setEmail(thirdUser.getEmail());
        bind.setBindStatus("bound");
        bind.setCreateBy(operator);
        bindMapper.insert(bind);
        auditService.logSocialAuth("social_bind", provider, userId, operator, "bind openId=" + mask(thirdUser.getOpenId()));
    }

    @Transactional
    public void unbindUser(String provider, Long userId, String operator) {
        List<KbUserSocialBind> binds = bindMapper.selectByUserId(userId);
        for (KbUserSocialBind bind : binds) {
            if (provider.equals(bind.getProvider())) {
                bind.setBindStatus("unbound");
                bind.setUpdateBy(operator);
                bindMapper.update(bind);
                auditService.logSocialAuth("social_unbind", provider, userId, operator, "unbind id=" + bind.getId());
                return;
            }
        }
        throw new ServiceException("bind record not found");
    }

    public List<KbUserSocialBind> listUserBinds(Long userId) {
        return bindMapper.selectByUserId(userId);
    }

    public List<Map<String, Object>> listEmployeeProviders() {
        KbLoginConfig query = new KbLoginConfig();
        query.setEnabled("1");
        List<Map<String, Object>> list = new ArrayList<>();
        for (KbLoginConfig config : loginConfigMapper.selectList(query)) {
            if (!"1".equals(config.getIsEmployeeLogin())) {
                continue;
            }
            if ("password".equals(config.getProvider())) {
                continue;
            }
            Map<String, Object> item = new HashMap<>();
            item.put("provider", config.getProvider());
            item.put("providerLabel", providerLabel(config.getProvider()));
            list.add(item);
        }
        return list;
    }

    private Map<String, Object> issueToken(Long userId, ThirdUserInfo thirdUser, KbUserSocialBind existingBind) {
        SysUser user = userService.selectUserById(userId);
        validateSysUser(user);
        String token = tokenBridge.createTokenForUser(userId);
        if (existingBind != null) {
            existingBind.setLastLoginTime(new java.util.Date());
            existingBind.setNickname(thirdUser.getNickname());
            existingBind.setAvatar(thirdUser.getAvatar());
            bindMapper.update(existingBind);
        }
        tokenBridge.recordLoginSuccess(user.getUserName(), thirdUser.getProvider());
        auditService.logSocialAuth("social_login", thirdUser.getProvider(), userId, user.getUserName(),
            "login openId=" + mask(thirdUser.getOpenId()));
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", userId);
        return result;
    }

    private SysUser matchUserByMobile(String mobile) {
        if (StringUtils.isEmpty(mobile)) {
            return null;
        }
        SysUser query = new SysUser();
        query.setPhonenumber(mobile);
        List<SysUser> users = userService.selectUserList(query);
        for (SysUser user : users) {
            if (mobile.equals(user.getPhonenumber())) {
                return user;
            }
        }
        return null;
    }

    private void validateSysUser(SysUser user) {
        if (user == null) {
            throw new ServiceException("user not found");
        }
        if (UserStatus.DELETED.getCode().equals(user.getDelFlag())) {
            throw new ServiceException("user deleted");
        }
        if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
            throw new ServiceException("user disabled");
        }
    }

    private void validateState(String provider, String state) {
        if (StringUtils.isEmpty(state)) {
            throw new ServiceException("invalid state");
        }
        String cached = redisCache.getCacheObject(STATE_KEY + state);
        if (StringUtils.isEmpty(cached) || !provider.equals(cached)) {
            throw new ServiceException("state expired or invalid");
        }
        redisCache.deleteObject(STATE_KEY + state);
    }

    private KbLoginConfig requireEnabledConfig(String provider, boolean employee) {
        KbLoginConfig config = loginConfigMapper.selectByProvider(provider);
        if (config == null || !"1".equals(config.getEnabled())) {
            throw new ServiceException("login provider disabled");
        }
        if (employee && !"1".equals(config.getIsEmployeeLogin())) {
            throw new ServiceException("provider not allowed for employee login");
        }
        return config;
    }

    private SocialLoginAdapter getAdapter(String provider) {
        for (SocialLoginAdapter adapter : adapters) {
            if (provider.equals(adapter.provider())) {
                return adapter;
            }
        }
        throw new ServiceException("unsupported provider: " + provider);
    }

    public String getFrontendErrorUrl(String message) {
        try {
            return frontendRedirect + "?error=" + java.net.URLEncoder.encode(message, "UTF-8");
        } catch (Exception e) {
            return frontendRedirect + "?error=login_failed";
        }
    }

    private String buildCallbackUrl(String provider) {
        String base = StringUtils.isNotEmpty(publicBaseUrl) ? publicBaseUrl.trim() : "http://localhost:8110";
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

    private String providerLabel(String provider) {
        if ("dingtalk".equals(provider)) {
            return "DingTalk";
        }
        if ("wecom".equals(provider)) {
            return "WeCom";
        }
        if ("wechat".equals(provider)) {
            return "WeChat";
        }
        return provider;
    }

    private String mask(String value) {
        if (StringUtils.isEmpty(value) || value.length() <= 6) {
            return "****";
        }
        return value.substring(0, 3) + "****" + value.substring(value.length() - 3);
    }
}
