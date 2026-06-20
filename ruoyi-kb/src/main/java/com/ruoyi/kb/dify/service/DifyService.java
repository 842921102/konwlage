package com.ruoyi.kb.dify.service;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.dify.client.DifyHttpClient;
import com.ruoyi.kb.dify.exception.DifyException;
import com.ruoyi.kb.dify.util.DifyUtils;
import com.ruoyi.kb.model.domain.KbDifyConfig;

@Service
public class DifyService {
    private static final Logger log = LoggerFactory.getLogger(DifyService.class);

    @Autowired
    private DifyHttpClient httpClient;
    @Autowired
    private DifyConfigService difyConfigService;

    public boolean isConfigured() {
        return difyConfigService.getActiveConfig() != null;
    }

    public void testConnection(KbDifyConfig config) {
        requireConfig(config);
        httpClient.get(config.getDifyBaseUrl(), difyConfigService.resolveDatasetApiKey(config), "/datasets?page=1&limit=1");
        log.info("Dify connection test success baseUrl={}", config.getDifyBaseUrl());
    }

    public Map<String, Object> createDataset(String name, String description) {
        KbDifyConfig config = requireActiveConfig();
        String datasetKey = difyConfigService.resolveDatasetApiKey(config);
        JSONObject body = new JSONObject();
        body.put("name", name);
        body.put("description", StringUtils.isEmpty(description) ? name : description);
        log.info("Dify createDataset name={}", name);
        JSONObject resp = httpClient.postJson(config.getDifyBaseUrl(), datasetKey, "/datasets", body);
        Map<String, Object> result = new HashMap<>();
        result.put("datasetId", resp.getString("id"));
        result.put("name", resp.getString("name"));
        result.put("status", "success");
        return result;
    }

    public Map<String, Object> uploadDocument(String datasetId, File file, Map<String, Object> metadata) {
        KbDifyConfig config = requireActiveConfig();
        if (StringUtils.isEmpty(datasetId)) {
            throw new DifyException("Dataset ID is empty");
        }
        Map<String, String> fields = new HashMap<>();
        JSONObject data = new JSONObject();
        data.put("indexing_technique", "high_quality");
        data.put("process_rule", new JSONObject().fluentPut("mode", "automatic"));
        if (metadata != null && !metadata.isEmpty()) {
            data.putAll(metadata);
        }
        fields.put("data", data.toJSONString());
        log.info("Dify uploadDocument datasetId={} file={}", datasetId, file.getName());
        JSONObject resp = httpClient.uploadFile(config.getDifyBaseUrl(), difyConfigService.resolveDatasetApiKey(config),
            "/datasets/" + datasetId + "/document/create_by_file", file, fields);
        JSONObject document = resp.getJSONObject("document");
        Map<String, Object> result = new HashMap<>();
        if (document != null) {
            result.put("documentId", document.getString("id"));
            result.put("status", document.getString("indexing_status"));
        }
        result.put("batch", resp.getString("batch"));
        result.put("datasetId", datasetId);
        result.put("fileName", file.getName());
        return result;
    }

    public Map<String, Object> getDocumentStatus(String datasetId, String documentId) {
        KbDifyConfig config = requireActiveConfig();
        log.info("Dify getDocumentStatus datasetId={} documentId={}", datasetId, documentId);
        JSONObject resp = httpClient.get(config.getDifyBaseUrl(), difyConfigService.resolveDatasetApiKey(config),
            "/datasets/" + datasetId + "/documents/" + documentId);
        Map<String, Object> result = new HashMap<>();
        result.put("documentId", documentId);
        String indexingStatus = resp.getString("indexing_status");
        result.put("status", mapIndexingStatus(indexingStatus));
        result.put("rawStatus", indexingStatus);
        result.put("progress", "completed".equals(indexingStatus) ? 100 : 50);
        if ("error".equals(indexingStatus)) {
            result.put("error", resp.getString("error"));
        }
        return result;
    }

    public Map<String, Object> chat(String appId, String userId, String query, String conversationId, Map<String, Object> inputs) {
        KbDifyConfig config = requireActiveConfig();
        String useAppId = StringUtils.isNotEmpty(appId) ? appId : config.getAppId();
        if (StringUtils.isEmpty(useAppId)) {
            throw new DifyException("App ID 未配置");
        }
        JSONObject body = new JSONObject();
        body.put("query", query);
        body.put("response_mode", "blocking");
        body.put("user", userId);
        body.put("inputs", inputs == null ? new JSONObject() : new JSONObject(inputs));
        if (StringUtils.isNotEmpty(conversationId) && !"null".equals(conversationId)) {
            body.put("conversation_id", conversationId);
        }
        log.info("Dify chat appId={} user={} query={}", useAppId, userId, DifyUtils.summarize(query, 80));
        JSONObject resp = httpClient.postJson(config.getDifyBaseUrl(), difyConfigService.resolveChatApiKey(config), "/chat-messages", body);
        Map<String, Object> result = new HashMap<>();
        result.put("conversationId", resp.getString("conversation_id"));
        result.put("messageId", resp.getString("message_id"));
        result.put("answer", resp.getString("answer"));
        result.put("references", parseReferences(resp));
        result.put("hasReference", !((List<?>) result.get("references")).isEmpty());
        log.info("Dify chat done conversationId={} answer={}", result.get("conversationId"), DifyUtils.summarize(String.valueOf(result.get("answer")), 120));
        return result;
    }

    public Map<String, Object> deleteDocument(String datasetId, String documentId) {
        KbDifyConfig config = requireActiveConfig();
        log.info("Dify deleteDocument datasetId={} documentId={}", datasetId, documentId);
        httpClient.requestDelete(config.getDifyBaseUrl(), difyConfigService.resolveDatasetApiKey(config), "/datasets/" + datasetId + "/documents/" + documentId);
        Map<String, Object> result = new HashMap<>();
        result.put("documentId", documentId);
        result.put("status", "deleted");
        return result;
    }

    private List<Map<String, Object>> parseReferences(JSONObject resp) {
        List<Map<String, Object>> refs = new ArrayList<>();
        JSONObject metadata = resp.getJSONObject("metadata");
        if (metadata == null) {
            return refs;
        }
        JSONArray resources = metadata.getJSONArray("retriever_resources");
        if (resources == null) {
            return refs;
        }
        for (int i = 0; i < resources.size(); i++) {
            JSONObject item = resources.getJSONObject(i);
            Map<String, Object> ref = new HashMap<>();
            ref.put("documentId", item.getString("document_id"));
            ref.put("documentName", item.getString("document_name"));
            ref.put("quoteContent", item.getString("content"));
            ref.put("score", item.getDouble("score"));
            ref.put("sectionTitle", item.getString("segment_id"));
            ref.put("difySegmentId", item.getString("segment_id"));
            ref.put("datasetId", item.getString("dataset_id"));
            refs.add(ref);
        }
        return refs;
    }

    private String mapIndexingStatus(String indexingStatus) {
        if (StringUtils.isEmpty(indexingStatus)) {
            return "parsing";
        }
        switch (indexingStatus) {
            case "completed":
                return "success";
            case "error":
                return "failed";
            case "waiting":
                return "pending";
            default:
                return "parsing";
        }
    }

    private KbDifyConfig requireActiveConfig() {
        KbDifyConfig config = difyConfigService.getActiveConfig();
        if (config == null) {
            throw new DifyException("AI 引擎未配置，请先在后台完成 AI 引擎配置");
        }
        requireConfig(config);
        return config;
    }

    private void requireConfig(KbDifyConfig config) {
        if (config == null || StringUtils.isEmpty(config.getDifyBaseUrl())) {
            throw new DifyException("AI \u670d\u52a1\u5730\u5740\u672a\u914d\u7f6e");
        }
    }
}
