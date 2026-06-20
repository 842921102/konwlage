package com.ruoyi.kb.system.service;

import com.ruoyi.kb.system.domain.KbStorageConfig;

public interface IKbStorageConfigService {
    KbStorageConfig getActiveConfig();
    KbStorageConfig getActiveConfigMasked();
    int saveConfig(KbStorageConfig config, String username);
    boolean testConnection(KbStorageConfig config);
}
