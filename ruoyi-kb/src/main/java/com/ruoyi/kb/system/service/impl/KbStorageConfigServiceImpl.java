package com.ruoyi.kb.system.service.impl;

import java.io.File;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.dify.util.DifyUtils;
import com.ruoyi.kb.system.domain.KbStorageConfig;
import com.ruoyi.kb.system.mapper.KbStorageConfigMapper;
import com.ruoyi.kb.system.service.IKbStorageConfigService;
import com.ruoyi.kb.system.storage.TencentCosStorageHelper;

@Service
public class KbStorageConfigServiceImpl implements IKbStorageConfigService {
    @Autowired
    private KbStorageConfigMapper storageConfigMapper;

    @Override
    public KbStorageConfig getActiveConfig() {
        KbStorageConfig config = storageConfigMapper.selectActiveKbStorageConfig();
        if (config == null) {
            config = new KbStorageConfig();
            config.setStorageType("local");
            config.setLocalPath("/upload");
            config.setMaxFileSize(52428800L);
            config.setAllowFileTypes("pdf,docx,txt,md");
            config.setCosPathPrefix("knowl/");
            config.setStatus("0");
        }
        return config;
    }

    @Override
    public KbStorageConfig getActiveConfigMasked() {
        return maskConfig(getActiveConfig());
    }

    @Override
    public int saveConfig(KbStorageConfig config, String username) {
        preserveSecretsOnUpdate(config);
        if (config.getId() == null) {
            config.setCreateBy(username);
            config.setStatus("0");
            return storageConfigMapper.insertKbStorageConfig(config);
        }
        config.setUpdateBy(username);
        return storageConfigMapper.updateKbStorageConfig(config);
    }

    @Override
    public boolean testConnection(KbStorageConfig config) {
        mergeSecretsForTest(config);
        if ("cos".equalsIgnoreCase(config.getStorageType())) {
            return TencentCosStorageHelper.testConnection(config);
        }
        if ("minio".equalsIgnoreCase(config.getStorageType())) {
            return StringUtils.isNotEmpty(config.getMinioEndpoint()) && StringUtils.isNotEmpty(config.getMinioBucket());
        }
        File dir = new File(StringUtils.isNotEmpty(config.getLocalPath()) ? config.getLocalPath() : "/upload");
        return dir.exists() || dir.mkdirs();
    }

    private KbStorageConfig maskConfig(KbStorageConfig config) {
        if (config == null) {
            return null;
        }
        KbStorageConfig masked = new KbStorageConfig();
        masked.setId(config.getId());
        masked.setStorageType(config.getStorageType());
        masked.setLocalPath(config.getLocalPath());
        masked.setMinioEndpoint(config.getMinioEndpoint());
        masked.setMinioBucket(config.getMinioBucket());
        masked.setMinioAccessKey(DifyUtils.maskApiKey(config.getMinioAccessKey()));
        masked.setMinioSecretKey(DifyUtils.maskApiKey(config.getMinioSecretKey()));
        masked.setCosSecretId(DifyUtils.maskApiKey(config.getCosSecretId()));
        masked.setCosSecretKey(DifyUtils.maskApiKey(config.getCosSecretKey()));
        masked.setCosRegion(config.getCosRegion());
        masked.setCosBucket(config.getCosBucket());
        masked.setCosPathPrefix(config.getCosPathPrefix());
        masked.setMaxFileSize(config.getMaxFileSize());
        masked.setAllowFileTypes(config.getAllowFileTypes());
        masked.setStatus(config.getStatus());
        masked.setRemark(config.getRemark());
        return masked;
    }

    private void preserveSecretsOnUpdate(KbStorageConfig incoming) {
        if (incoming.getId() == null) {
            return;
        }
        KbStorageConfig old = storageConfigMapper.selectKbStorageConfigById(incoming.getId());
        if (old == null) {
            return;
        }
        if (StringUtils.isEmpty(incoming.getMinioAccessKey()) || incoming.getMinioAccessKey().contains("****")) {
            incoming.setMinioAccessKey(old.getMinioAccessKey());
        }
        if (StringUtils.isEmpty(incoming.getMinioSecretKey()) || incoming.getMinioSecretKey().contains("****")) {
            incoming.setMinioSecretKey(old.getMinioSecretKey());
        }
        if (StringUtils.isEmpty(incoming.getCosSecretId()) || incoming.getCosSecretId().contains("****")) {
            incoming.setCosSecretId(old.getCosSecretId());
        }
        if (StringUtils.isEmpty(incoming.getCosSecretKey()) || incoming.getCosSecretKey().contains("****")) {
            incoming.setCosSecretKey(old.getCosSecretKey());
        }
    }

    private void mergeSecretsForTest(KbStorageConfig config) {
        if (config.getId() == null) {
            KbStorageConfig active = storageConfigMapper.selectActiveKbStorageConfig();
            if (active != null) {
                config.setId(active.getId());
            }
        }
        preserveSecretsOnUpdate(config);
    }
}
