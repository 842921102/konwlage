package com.ruoyi.kb.auth.adapter;

import com.ruoyi.kb.auth.domain.KbLoginConfig;
import com.ruoyi.kb.auth.domain.ThirdUserInfo;

public interface SocialLoginAdapter {
    String provider();

    String buildAuthorizeUrl(KbLoginConfig config, String state);

    ThirdUserInfo getUserInfo(KbLoginConfig config, String code);
}
