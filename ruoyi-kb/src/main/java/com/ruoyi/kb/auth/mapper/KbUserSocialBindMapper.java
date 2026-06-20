package com.ruoyi.kb.auth.mapper;

import java.util.List;
import com.ruoyi.kb.auth.domain.KbUserSocialBind;

public interface KbUserSocialBindMapper {
    KbUserSocialBind selectById(Long id);

    KbUserSocialBind selectByProviderAndOpenId(String provider, String openId);

    List<KbUserSocialBind> selectByUserId(Long userId);

    int insert(KbUserSocialBind entity);

    int update(KbUserSocialBind entity);

    int deleteById(Long id);
}
