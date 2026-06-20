package com.ruoyi.kb.auth.adapter;

import org.springframework.stereotype.Component;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.auth.domain.KbLoginConfig;
import com.ruoyi.kb.auth.domain.ThirdUserInfo;

@Component
public class WeComLoginAdapter implements SocialLoginAdapter {
    @Override
    public String provider() {
        return "wecom";
    }

    @Override
    public String buildAuthorizeUrl(KbLoginConfig config, String state) {
        if (isMock(config)) {
            return config.getRedirectUri() + "?code=mock_" + state + "&state=" + state;
        }
        return "https://open.weixin.qq.com/connect/oauth2/authorize?appid=" + config.getCorpId()
            + "&redirect_uri=" + encode(config.getRedirectUri())
            + "&response_type=code&scope=" + defaultScope(config, "snsapi_base")
            + "&state=" + state + "#wechat_redirect";
    }

    @Override
    public ThirdUserInfo getUserInfo(KbLoginConfig config, String code) {
        if (code != null && code.startsWith("mock_")) {
            return mockUser(code.substring(5));
        }
        ThirdUserInfo info = new ThirdUserInfo();
        info.setProvider(provider());
        info.setOpenId("wecom_pending_" + code);
        info.setNickname("WeCom User");
        info.setMock(true);
        return info;
    }

    static ThirdUserInfo mockUser(String state) {
        ThirdUserInfo info = new ThirdUserInfo();
        info.setProvider("wecom");
        info.setOpenId("mock_wecom_" + state);
        info.setUnionId("mock_union_wecom");
        info.setExternalUserId("mock_wc_user");
        info.setNickname("Mock WeCom");
        info.setMobile("15888888888");
        info.setMock(true);
        return info;
    }

    private boolean isMock(KbLoginConfig config) {
        return StringUtils.isEmpty(config.getCorpId()) || StringUtils.isEmpty(config.getClientSecret());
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
