package com.ruoyi.kb.auth.adapter;

import org.springframework.stereotype.Component;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.auth.domain.KbLoginConfig;
import com.ruoyi.kb.auth.domain.ThirdUserInfo;

@Component
public class WechatLoginAdapter implements SocialLoginAdapter {
    @Override
    public String provider() {
        return "wechat";
    }

    @Override
    public String buildAuthorizeUrl(KbLoginConfig config, String state) {
        if (isMock(config)) {
            return config.getRedirectUri() + "?code=mock_" + state + "&state=" + state;
        }
        return "https://open.weixin.qq.com/connect/qrconnect?appid=" + config.getClientId()
            + "&redirect_uri=" + encode(config.getRedirectUri())
            + "&response_type=code&scope=" + defaultScope(config, "snsapi_login")
            + "&state=" + state + "#wechat_redirect";
    }

    @Override
    public ThirdUserInfo getUserInfo(KbLoginConfig config, String code) {
        if (code != null && code.startsWith("mock_")) {
            return mockUser(code.substring(5));
        }
        ThirdUserInfo info = new ThirdUserInfo();
        info.setProvider(provider());
        info.setOpenId("wechat_pending_" + code);
        info.setNickname("WeChat User");
        info.setMock(true);
        return info;
    }

    static ThirdUserInfo mockUser(String state) {
        ThirdUserInfo info = new ThirdUserInfo();
        info.setProvider("wechat");
        info.setOpenId("mock_wechat_" + state);
        info.setUnionId("mock_union_wechat");
        info.setNickname("Mock WeChat");
        info.setMobile("15888888888");
        info.setMock(true);
        return info;
    }

    private boolean isMock(KbLoginConfig config) {
        return StringUtils.isEmpty(config.getClientId()) || StringUtils.isEmpty(config.getClientSecret());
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
