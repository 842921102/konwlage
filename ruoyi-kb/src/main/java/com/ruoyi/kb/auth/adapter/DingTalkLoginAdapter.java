package com.ruoyi.kb.auth.adapter;

import org.springframework.stereotype.Component;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.auth.domain.KbLoginConfig;
import com.ruoyi.kb.auth.domain.ThirdUserInfo;

@Component
public class DingTalkLoginAdapter implements SocialLoginAdapter {
    @Override
    public String provider() {
        return "dingtalk";
    }

    @Override
    public String buildAuthorizeUrl(KbLoginConfig config, String state) {
        if (isMock(config)) {
            return config.getRedirectUri() + "?code=mock_" + state + "&state=" + state;
        }
        return "https://login.dingtalk.com/oauth2/auth?client_id=" + config.getClientId()
            + "&response_type=code&scope=" + defaultScope(config, "openid")
            + "&state=" + state + "&redirect_uri=" + encode(config.getRedirectUri());
    }

    @Override
    public ThirdUserInfo getUserInfo(KbLoginConfig config, String code) {
        if (code != null && code.startsWith("mock_")) {
            return mockUser(code.substring(5));
        }
        ThirdUserInfo info = new ThirdUserInfo();
        info.setProvider(provider());
        info.setOpenId("dingtalk_pending_" + code);
        info.setNickname("DingTalk User");
        info.setMock(true);
        return info;
    }

    static ThirdUserInfo mockUser(String state) {
        ThirdUserInfo info = new ThirdUserInfo();
        info.setProvider("dingtalk");
        info.setOpenId("mock_dingtalk_" + state);
        info.setUnionId("mock_union_dingtalk");
        info.setExternalUserId("mock_dt_user");
        info.setNickname("Mock DingTalk");
        info.setMobile("15888888888");
        info.setMock(true);
        return info;
    }

    private boolean isMock(KbLoginConfig config) {
        return StringUtils.isEmpty(config.getClientId());
    }

    private String defaultScope(KbLoginConfig config, String fallback) {
        return StringUtils.isNotEmpty(config.getScope()) ? config.getScope() : fallback;
    }

    private String encode(String url) {
        try {
            return java.net.URLEncoder.encode(url, "UTF-8");
        } catch (Exception e) {
            return url;
        }
    }
}
