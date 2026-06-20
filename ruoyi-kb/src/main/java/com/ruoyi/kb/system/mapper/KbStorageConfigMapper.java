package com.ruoyi.kb.system.mapper;

import com.ruoyi.kb.system.domain.KbStorageConfig;

public interface KbStorageConfigMapper {
    KbStorageConfig selectKbStorageConfigById(Long id);
    KbStorageConfig selectActiveKbStorageConfig();
    int insertKbStorageConfig(KbStorageConfig entity);
    int updateKbStorageConfig(KbStorageConfig entity);
}
