package com.ruoyi.kb.auth.service;

/**
 * Bridge to RuoYi token/login infrastructure (implemented in ruoyi-admin).
 */
public interface ISocialLoginTokenBridge {
    String createTokenForUser(Long userId);

    void recordLoginSuccess(String username, String provider);
}
