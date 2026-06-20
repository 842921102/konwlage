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
        return buildDocumentStatusResult(documentId, resp.getString("indexing_status"),
            resp.getInteger("completed_segments"), resp.getInteger("total_segments"), resp.getString("error"));
    }

    public Map<String, Object> getIndexingStatus(String datasetId, String batch, String documentId) {
        KbDifyConfig config = requireActiveConfig();
        if (StringUtils.isEmpty(batch)) {
            return getDocumentStatus(datasetId, documentId);
        }
        log.info("Dify getIndexingStatus datasetId={} batch={} documentId={}", datasetId, batch, documentId);
        JSONObject resp = httpClient.get(config.getDifyBaseUrl(), difyConfigService.resolveDatasetApiKey(config),
            "/datasets/" + datasetId + "/documents/" + batch + "/indexing-status");
        JSONArray data = resp.getJSONArray("data");
        if (data == null || data.isEmpty()) {
            return getDocumentStatus(datasetId, documentId);
        }
        JSONObject matched = null;
        for (int i = 0; i < data.size(); i++) {
            JSONObject item = data.getJSONObject(i);
            if (documentId.equals(item.getString("id"))) {
                matched = item;
                break;
            }
        }
        if (matched == null) {
            matched = data.getJSONObject(0);
        }
        return buildDocumentStatusResult(documentId, matched.getString("indexing_status"),
            matched.getInteger("completed_segments"), matched.getInteger("total_segments"), matched.getString("error"));
    }

    public void updateDocumentStatus(String datasetId, String documentId, String action) {
        if (StringUtils.isEmpty(datasetId) || StringUtils.isEmpty(documentId)) {
            return;
        }
        KbDifyConfig config = requireActiveConfig();
        JSONObject body = new JSONObject();
        body.put("document_ids", new JSONArray().fluentAdd(documentId));
        log.info("Dify updateDocumentStatus datasetId={} documentId={} action={}", datasetId, documentId, action);
        httpClient.patchJson(config.getDifyBaseUrl(), difyConfigService.resolveDatasetApiKey(config),
            "/datasets/" + datasetId + "/documents/status/" + action, body);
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

    public List<Map<String, Object>> retrieveChunks(String datasetId, String query, int topK) {
        if (StringUtils.isEmpty(datasetId) || StringUtils.isEmpty(query)) {
            return new ArrayList<>();
        }
        KbDifyConfig config = requireActiveConfig();
        JSONObject body = new JSONObject();
        body.put("query", StringUtils.substring(query, 0, 250));
        JSONObject retrievalModel = new JSONObject();
        retrievalModel.put("search_method", "semantic_search");
        retrievalModel.put("top_k", Math.max(1, topK));
        retrievalModel.put("score_threshold", 0);
        retrievalModel.put("score_threshold_enabled", false);
        body.put("retrieval_model", retrievalModel);
        log.info("Dify retrieve datasetId={} query={}", datasetId, DifyUtils.summarize(query, 80));
        JSONObject resp = httpClient.postJson(config.getDifyBaseUrl(), difyConfigService.resolveDatasetApiKey(config),
            "/datasets/" + datasetId + "/retrieve", body);
        List<Map<String, Object>> chunks = new ArrayList<>();
        JSONArray records = resp.getJSONArray("records");
        if (records == null) {
            return chunks;
        }
        for (int i = 0; i < records.size(); i++) {
            JSONObject record = records.getJSONObject(i);
            if (record == null) {
                continue;
            }
            JSONObject segment = record.getJSONObject("segment");
            if (segment == null) {
                continue;
            }
            Map<String, Object> item = new HashMap<>();
            item.put("documentId", segment.getString("document_id"));
            item.put("quoteContent", segment.getString("content"));
            item.put("score", record.getDouble("score"));
            item.put("difySegmentId", segment.getString("id"));
            item.put("datasetId", datasetId);
            JSONObject document = segment.getJSONObject("document");
            if (document != null) {
                item.put("documentName", document.getString("name"));
            }
            chunks.add(item);
        }
        return chunks;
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

    public Map<String, Object> getDocumentDetail(String datasetId, String documentId) {
        KbDifyConfig config = requireActiveConfig();
        log.info("Dify getDocumentDetail datasetId={} documentId={}", datasetId, documentId);
        JSONObject resp = httpClient.get(config.getDifyBaseUrl(), difyConfigService.resolveDatasetApiKey(config),
            "/datasets/" + datasetId + "/documents/" + documentId);
        Map<String, Object> result = new HashMap<>();
        result.put("difyDocumentId", documentId);
        result.put("name", resp.getString("name"));
        result.put("indexingStatus", resp.getString("indexing_status"));
        result.put("displayStatus", resp.getString("display_status"));
        result.put("enabled", resp.getBoolean("enabled"));
        Integer wordCount = resp.getInteger("word_count");
        if (wordCount == null) {
            wordCount = sumSegmentWordCount(datasetId, documentId);
        }
        result.put("wordCount", wordCount);
        result.put("tokens", resp.getInteger("tokens"));
        result.put("hitCount", resp.getInteger("hit_count"));
        result.put("docForm", resp.getString("doc_form"));
        result.put("error", resp.getString("error"));
        result.put("stageLabel", indexingStageLabel(resp.getString("indexing_status")));
        return result;
    }

    public Map<String, Object> listDocumentSegments(String datasetId, String documentId, int page, int limit, String keyword) {
        KbDifyConfig config = requireActiveConfig();
        StringBuilder path = new StringBuilder("/datasets/").append(datasetId)
            .append("/documents/").append(documentId)
            .append("/segments?page=").append(page).append("&limit=").append(limit);
        if (StringUtils.isNotEmpty(keyword)) {
            try {
                path.append("&keyword=").append(java.net.URLEncoder.encode(keyword, java.nio.charset.StandardCharsets.UTF_8));
            } catch (Exception ignored) {
                path.append("&keyword=").append(keyword);
            }
        }
        log.info("Dify listDocumentSegments datasetId={} documentId={} page={}", datasetId, documentId, page);
        JSONObject resp = httpClient.get(config.getDifyBaseUrl(), difyConfigService.resolveDatasetApiKey(config), path.toString());
        List<Map<String, Object>> segments = new ArrayList<>();
        JSONArray data = resp.getJSONArray("data");
        if (data != null) {
            for (int i = 0; i < data.size(); i++) {
                segments.add(parseSegment(data.getJSONObject(i)));
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("segments", segments);
        result.put("total", resp.getInteger("total"));
        result.put("page", resp.getInteger("page"));
        result.put("limit", resp.getInteger("limit"));
        result.put("hasMore", resp.getBoolean("has_more"));
        result.put("docForm", resp.getString("doc_form"));
        return result;
    }

    public Map<String, Object> updateDocumentSegment(String datasetId, String documentId, String segmentId,
            String content, String answer, Boolean enabled, List<String> keywords) {
        KbDifyConfig config = requireActiveConfig();
        JSONObject segmentBody = new JSONObject();
        if (content != null) {
            segmentBody.put("content", content);
        }
        if (answer != null) {
            segmentBody.put("answer", answer);
        }
        if (enabled != null) {
            segmentBody.put("enabled", enabled);
        }
        if (keywords != null) {
            segmentBody.put("keywords", keywords);
        }
        JSONObject body = new JSONObject();
        body.put("segment", segmentBody);
        log.info("Dify updateDocumentSegment datasetId={} documentId={} segmentId={}", datasetId, documentId, segmentId);
        JSONObject resp = httpClient.postJson(config.getDifyBaseUrl(), difyConfigService.resolveDatasetApiKey(config),
            "/datasets/" + datasetId + "/documents/" + documentId + "/segments/" + segmentId, body);
        Map<String, Object> result = new HashMap<>();
        JSONObject data = resp.getJSONObject("data");
        if (data != null) {
            result.put("segment", parseSegment(data));
        }
        result.put("docForm", resp.getString("doc_form"));
        return result;
    }

    private Map<String, Object> parseSegment(JSONObject item) {
        Map<String, Object> segment = new HashMap<>();
        segment.put("id", item.getString("id"));
        segment.put("position", item.getInteger("position"));
        segment.put("content", item.getString("content"));
        segment.put("answer", item.getString("answer"));
        segment.put("wordCount", item.getInteger("word_count"));
        segment.put("tokens", item.getInteger("tokens"));
        segment.put("hitCount", item.getInteger("hit_count"));
        segment.put("enabled", item.getBoolean("enabled"));
        segment.put("status", item.getString("status"));
        segment.put("keywords", item.getJSONArray("keywords"));
        return segment;
    }

    private Integer sumSegmentWordCount(String datasetId, String documentId) {
        int total = 0;
        int page = 1;
        final int pageSize = 100;
        final int maxPages = 50;
        while (page <= maxPages) {
            Map<String, Object> pageResult = listDocumentSegments(datasetId, documentId, page, pageSize, null);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> segments = (List<Map<String, Object>>) pageResult.get("segments");
            if (segments == null || segments.isEmpty()) {
                break;
            }
            for (Map<String, Object> segment : segments) {
                Object wordCount = segment.get("wordCount");
                if (wordCount instanceof Number) {
                    total += ((Number) wordCount).intValue();
                } else {
                    Object content = segment.get("content");
                    if (content != null) {
                        total += content.toString().length();
                    }
                }
            }
            Object hasMore = pageResult.get("hasMore");
            if (!(hasMore instanceof Boolean) || !((Boolean) hasMore)) {
                break;
            }
            page++;
        }
        return total > 0 ? total : null;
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

    public static String indexingStageLabel(String indexingStatus) {
        if (StringUtils.isEmpty(indexingStatus)) {
            return "处理中";
        }
        switch (indexingStatus) {
            case "waiting":
                return "排队中";
            case "parsing":
                return "解析中";
            case "cleaning":
                return "清洗中";
            case "splitting":
                return "分块中";
            case "indexing":
                return "向量化中";
            case "completed":
                return "索引完成";
            case "error":
                return "索引失败";
            default:
                return "处理中";
        }
    }

    private Map<String, Object> buildDocumentStatusResult(String documentId, String indexingStatus,
            Integer completedSegments, Integer totalSegments, String error) {
        Map<String, Object> result = new HashMap<>();
        result.put("documentId", documentId);
        result.put("status", mapIndexingStatus(indexingStatus));
        result.put("rawStatus", indexingStatus);
        result.put("stageLabel", indexingStageLabel(indexingStatus));
        result.put("progress", mapIndexingProgress(indexingStatus, completedSegments, totalSegments));
        if ("error".equals(indexingStatus) && StringUtils.isNotEmpty(error)) {
            result.put("error", error);
        }
        return result;
    }

    private int mapIndexingProgress(String indexingStatus, Integer completedSegments, Integer totalSegments) {
        if (StringUtils.isEmpty(indexingStatus)) {
            return 30;
        }
        switch (indexingStatus) {
            case "waiting":
                return 5;
            case "parsing":
                return 20;
            case "cleaning":
                return 35;
            case "splitting":
                return 50;
            case "indexing":
                if (completedSegments != null && totalSegments != null && totalSegments > 0) {
                    return 50 + (int) Math.round(completedSegments * 50.0 / totalSegments);
                }
                return 70;
            case "completed":
                return 100;
            case "error":
                return 0;
            default:
                return 30;
        }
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
