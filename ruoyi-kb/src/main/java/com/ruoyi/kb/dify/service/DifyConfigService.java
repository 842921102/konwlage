package com.ruoyi.kb.dify.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.dify.client.DifyHttpClient;
import com.ruoyi.kb.dify.domain.KbAiEngineConfigVo;
import com.ruoyi.kb.dify.exception.DifyException;
import com.ruoyi.kb.model.domain.KbDifyConfig;
import com.ruoyi.kb.model.mapper.KbDifyConfigMapper;

@Service
public class DifyConfigService {
    @Autowired
    private KbDifyConfigMapper difyConfigMapper;
    @Autowired
    private DifyHttpClient httpClient;

    public boolean isComplete(KbDifyConfig config) {
        return config != null
            && StringUtils.isNotEmpty(config.getDifyBaseUrl())
            && StringUtils.isNotEmpty(config.getApiKey())
            && StringUtils.isNotEmpty(config.getDatasetApiKey())
            && StringUtils.isNotEmpty(config.getAppId());
    }

    public KbDifyConfig getActiveConfig() {
        KbDifyConfig query = new KbDifyConfig();
        query.setStatus("0");
        List<KbDifyConfig> list = difyConfigMapper.selectKbDifyConfigList(query);
        if (list == null || list.isEmpty()) {
            return null;
        }
        KbDifyConfig config = list.get(0);
        return isComplete(config) ? config : null;
    }

    public KbAiEngineConfigVo toView(KbDifyConfig config) {
        if (config == null) {
            return null;
        }
        KbAiEngineConfigVo vo = new KbAiEngineConfigVo();
        vo.setId(config.getId());
        vo.setServiceAddress(config.getDifyBaseUrl());
        vo.setChatApiKeyConfigured(StringUtils.isNotEmpty(config.getApiKey()));
        vo.setDatasetApiKeyConfigured(StringUtils.isNotEmpty(config.getDatasetApiKey()));
        vo.setAppId(config.getAppId());
        vo.setDatasetId(config.getDatasetId());
        vo.setStatus(config.getStatus());
        vo.setRemark(config.getRemark());
        vo.setCreateTime(config.getCreateTime());
        vo.setUpdateTime(config.getUpdateTime());
        vo.setReady(isComplete(config) && "0".equals(config.getStatus()));
        return vo;
    }

    public KbAiEngineConfigVo getEnabledConfigView() {
        KbDifyConfig query = new KbDifyConfig();
        query.setStatus("0");
        List<KbDifyConfig> list = difyConfigMapper.selectKbDifyConfigList(query);
        if (list == null || list.isEmpty()) {
            return null;
        }
        return toView(list.get(0));
    }

    public void enableConfig(Long id, String username) {
        KbDifyConfig target = difyConfigMapper.selectKbDifyConfigById(id);
        if (!isComplete(target)) {
            throw new DifyException("\u914d\u7f6e\u4e0d\u5b8c\u6574\uff0c\u8bf7\u586b\u5199 AI \u670d\u52a1\u5730\u5740\u3001Chat \u5e94\u7528 API Key\u3001App ID \u548c\u77e5\u8bc6\u5e93 Service API Key");
        }
        List<KbDifyConfig> all = difyConfigMapper.selectKbDifyConfigList(new KbDifyConfig());
        for (KbDifyConfig item : all) {
            KbDifyConfig update = new KbDifyConfig();
            update.setId(item.getId());
            update.setStatus(item.getId().equals(id) ? "0" : "1");
            update.setUpdateBy(username);
            difyConfigMapper.updateKbDifyConfig(update);
        }
    }

    public String testConnection(Long id) {
        KbDifyConfig config = difyConfigMapper.selectKbDifyConfigById(id);
        if (config == null || StringUtils.isEmpty(config.getDifyBaseUrl())) {
            throw new DifyException("\u8bf7\u5148\u586b\u5199 AI \u670d\u52a1\u5730\u5740");
        }
        if (StringUtils.isEmpty(config.getDatasetApiKey())) {
            throw new DifyException("\u8bf7\u5148\u586b\u5199\u77e5\u8bc6\u5e93 Service API Key\uff08\u6d4b\u8bd5\u8fde\u63a5\u4f1a\u8c03\u7528 GET /v1/datasets\uff09");
        }
        httpClient.get(config.getDifyBaseUrl(), config.getDatasetApiKey(), "/datasets?page=1&limit=1");
        if (StringUtils.isEmpty(config.getApiKey()) || StringUtils.isEmpty(config.getAppId())) {
            return "\u77e5\u8bc6\u5e93\u8fde\u63a5\u6210\u529f\uff1bChat \u5e94\u7528 API Key \u6216 App ID \u672a\u914d\u7f6e\uff0cAI \u95ee\u7b54\u6682\u4e0d\u53ef\u7528";
        }
        return "\u8fde\u63a5\u6210\u529f\uff1a\u77e5\u8bc6\u5e93\u4e0e Chat \u5e94\u7528\u914d\u7f6e\u5747\u5df2\u5c31\u7eea";
    }

    public void preserveApiKeyOnUpdate(KbDifyConfig incoming) {
        if (incoming.getId() == null) {
            return;
        }
        KbDifyConfig old = difyConfigMapper.selectKbDifyConfigById(incoming.getId());
        if (old == null) {
            return;
        }
        if (shouldPreserve(incoming.getApiKey())) {
            incoming.setApiKey(old.getApiKey());
        }
        if (shouldPreserve(incoming.getDatasetApiKey())) {
            incoming.setDatasetApiKey(old.getDatasetApiKey());
        }
    }

    private boolean shouldPreserve(String key) {
        return StringUtils.isEmpty(key) || key.contains("****");
    }

    public String resolveDatasetApiKey(KbDifyConfig config) {
        if (config == null || StringUtils.isEmpty(config.getDatasetApiKey())) {
            throw new DifyException("\u77e5\u8bc6\u5e93 Service API Key \u672a\u914d\u7f6e");
        }
        return config.getDatasetApiKey();
    }

    public String resolveChatApiKey(KbDifyConfig config) {
        if (config == null || StringUtils.isEmpty(config.getApiKey())) {
            throw new DifyException("Chat \u5e94\u7528 API Key \u672a\u914d\u7f6e");
        }
        return config.getApiKey();
    }
}
