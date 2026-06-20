package com.ruoyi.kb.document.service.impl;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.id.SnowflakeIdUtils;
import com.ruoyi.kb.dify.exception.DifyException;
import com.ruoyi.kb.dify.service.DifyService;
import com.ruoyi.kb.document.domain.KbDocument;
import com.ruoyi.kb.document.domain.KbParseTask;
import com.ruoyi.kb.document.mapper.KbDocumentMapper;
import com.ruoyi.kb.document.mapper.KbParseTaskMapper;
import com.ruoyi.kb.document.service.IKbDocumentService;
import com.ruoyi.kb.permission.domain.PermissionTarget;
import com.ruoyi.kb.permission.service.DocumentPermissionService;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;
import com.ruoyi.kb.publish.domain.KbPublishRecord;
import com.ruoyi.kb.publish.mapper.KbPublishRecordMapper;
import com.ruoyi.kb.space.domain.KbSpace;
import com.ruoyi.kb.space.mapper.KbSpaceMapper;
import com.ruoyi.kb.system.storage.IKbFileStorageService;

@Service
public class KbDocumentServiceImpl implements IKbDocumentService {
    private static final Logger log = LoggerFactory.getLogger(KbDocumentServiceImpl.class);
    private static final Set<String> SUPPORTED_TYPES = new HashSet<>(Arrays.asList("pdf", "docx", "txt", "md"));

    @Autowired
    private KbDocumentMapper kbDocumentMapper;
    @Autowired
    private KbParseTaskMapper parseTaskMapper;
    @Autowired
    private KbPublishRecordMapper publishRecordMapper;
    @Autowired
    private KbSpaceMapper spaceMapper;
    @Autowired
    private DifyService difyService;
    @Autowired
    private KbSpacePermissionService permissionService;
    @Autowired
    private DocumentPermissionService documentPermissionService;
    @Autowired
    private IKbFileStorageService fileStorageService;

    @Override
    public List<KbDocument> selectKbDocumentListForUser(Long userId, KbDocument q) {
        List<KbDocument> all = kbDocumentMapper.selectKbDocumentList(q);
        List<KbDocument> filtered = new ArrayList<>();
        for (KbDocument doc : all) {
            if (documentPermissionService.canView(userId, doc.getId())) {
                filtered.add(doc);
            }
        }
        return filtered;
    }

    @Override
    public KbDocument selectKbDocumentById(Long id) {
        return kbDocumentMapper.selectKbDocumentById(id);
    }

    @Override
    public List<KbDocument> selectKbDocumentList(KbDocument q) {
        return kbDocumentMapper.selectKbDocumentList(q);
    }

    @Override
    public int insertKbDocument(KbDocument entity) {
        if (entity.getId() == null) {
            entity.setId(SnowflakeIdUtils.nextId());
        }
        return kbDocumentMapper.insertKbDocument(entity);
    }

    @Override
    public int updateKbDocument(KbDocument entity) {
        return kbDocumentMapper.updateKbDocument(entity);
    }

    @Override
    public int deleteKbDocumentByIds(Long[] ids) {
        if (ids != null) {
            for (Long id : ids) {
                deleteFromDifyIfNeeded(kbDocumentMapper.selectKbDocumentById(id));
            }
        }
        return kbDocumentMapper.deleteKbDocumentByIds(ids);
    }

    @Override
    public KbDocument uploadDocument(Long userId, String username, MultipartFile file, Long spaceId, Long categoryId) {
        return uploadDocument(userId, username, file, spaceId, categoryId, "inherit", null);
    }

    @Override
    public KbDocument uploadDocument(Long userId, String username, MultipartFile file, Long spaceId, Long categoryId,
                                     String permissionMode, List<PermissionTarget> targets) {
        try {
            String originalName = file.getOriginalFilename();
            String docType = resolveDocType(originalName);
            if (!SUPPORTED_TYPES.contains(docType)) {
                throw new DifyException("暂未支持该文件类型，当前支持：PDF、DOCX、TXT、MD");
            }
            String fileName = fileStorageService.upload(file);

            KbDocument document = new KbDocument();
            document.setSpaceId(spaceId);
            document.setCategoryId(categoryId);
            document.setDocName(originalName);
            document.setDocType(docType);
            document.setFileUrl(fileName);
            document.setFileSize(file.getSize());
            document.setVersionNo("1.0");
            document.setOwnerUserId(userId);
            document.setUploadUserId(userId);
            document.setPermissionMode(StringUtils.isEmpty(permissionMode) ? "inherit" : permissionMode);
            document.setIsPublic("all".equals(permissionMode) ? "1" : "0");
            document.setParseStatus("pending");
            document.setPublishStatus("draft");
            document.setCreateBy(username);
            document.setId(SnowflakeIdUtils.nextId());
            kbDocumentMapper.insertKbDocument(document);

            KbParseTask task = new KbParseTask();
            task.setDocumentId(document.getId());
            task.setSpaceId(spaceId);
            task.setTaskStatus("pending");
            task.setProgress(0);
            task.setCreateBy(username);
            parseTaskMapper.insertKbParseTask(task);

            KbSpace space = spaceMapper.selectKbSpaceById(spaceId);
            if (space != null && StringUtils.isNotEmpty(space.getDifyDatasetId())) {
                uploadToDify(document, space, task, username);
            } else {
                document.setParseStatus("pending");
                document.setFailReason("知识空间未绑定 AI 知识库");
                kbDocumentMapper.updateKbDocument(document);
            }
            if ("custom".equals(document.getPermissionMode()) && targets != null && !targets.isEmpty()) {
                documentPermissionService.saveDocumentPermission(document.getId(), "custom", targets, userId, username);
            }
            return document;
        } catch (DifyException e) {
            throw e;
        } catch (Exception e) {
            throw new DifyException("文档上传失败：" + e.getMessage(), e);
        }
    }

    @Override
    public KbDocument resyncDocument(Long documentId, String username) {
        KbDocument document = kbDocumentMapper.selectKbDocumentById(documentId);
        if (document == null) {
            throw new DifyException("文档不存在");
        }
        if (StringUtils.isNotEmpty(document.getDifyDocumentId())) {
            refreshParseStatus(documentId, username);
            return kbDocumentMapper.selectKbDocumentById(documentId);
        }
        KbSpace space = spaceMapper.selectKbSpaceById(document.getSpaceId());
        if (space == null || StringUtils.isEmpty(space.getDifyDatasetId())) {
            throw new DifyException("知识空间未绑定 AI 知识库，请先在知识空间执行「同步 AI 引擎」");
        }
        KbParseTask query = new KbParseTask();
        query.setDocumentId(documentId);
        List<KbParseTask> tasks = parseTaskMapper.selectKbParseTaskList(query);
        KbParseTask task;
        if (tasks.isEmpty()) {
            task = new KbParseTask();
            task.setDocumentId(documentId);
            task.setSpaceId(document.getSpaceId());
            task.setTaskStatus("pending");
            task.setProgress(0);
            task.setCreateBy(username);
            parseTaskMapper.insertKbParseTask(task);
        } else {
            task = tasks.get(0);
        }
        uploadToDify(document, space, task, username);
        document = kbDocumentMapper.selectKbDocumentById(documentId);
        if ("failed".equals(document.getParseStatus())) {
            throw new DifyException(StringUtils.isNotEmpty(document.getFailReason())
                ? document.getFailReason() : "同步 AI 引擎失败");
        }
        log.info("Document resynced to Dify docId={} difyDocId={}", documentId, document.getDifyDocumentId());
        return document;
    }

    @Override
    public Map<String, Object> refreshParseStatus(Long documentId, String username) {
        KbDocument document = kbDocumentMapper.selectKbDocumentById(documentId);
        if (document == null) {
            throw new DifyException("文档不存在");
        }
        if (StringUtils.isEmpty(document.getDifyDocumentId())) {
            throw new DifyException("文档尚未同步到 AI 引擎");
        }
        KbSpace space = spaceMapper.selectKbSpaceById(document.getSpaceId());
        if (space == null || StringUtils.isEmpty(space.getDifyDatasetId())) {
            throw new DifyException("知识空间未绑定 AI 知识库");
        }
        KbParseTask task = findParseTask(documentId);
        String batch = task != null ? task.getDifyTaskId() : null;
        Map<String, Object> status = difyService.getIndexingStatus(space.getDifyDatasetId(), batch, document.getDifyDocumentId());
        return applyParseStatus(document, task, status, username);
    }

    @Override
    public void enrichParseProgress(KbDocument document) {
        if (document == null || !"parsing".equals(document.getParseStatus())) {
            return;
        }
        KbParseTask task = findParseTask(document.getId());
        if (task != null && task.getProgress() != null) {
            document.setParseProgress(task.getProgress());
            document.setParseStageLabel(estimateStageLabel(task.getProgress()));
        }
    }

    @Override
    public Map<String, Object> getDocumentView(Long documentId, Long userId) {
        KbDocument document = requireViewableDocument(documentId, userId);
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> docInfo = new HashMap<>();
        docInfo.put("id", document.getId());
        docInfo.put("docName", document.getDocName());
        docInfo.put("docType", document.getDocType());
        docInfo.put("parseStatus", document.getParseStatus());
        docInfo.put("publishStatus", document.getPublishStatus());
        docInfo.put("permissionMode", document.getPermissionMode());
        docInfo.put("visibleScopeLabel", documentPermissionService.visibleScopeLabel(document));
        docInfo.put("fileSize", document.getFileSize());
        docInfo.put("versionNo", document.getVersionNo());
        docInfo.put("aiIndexed", StringUtils.isNotEmpty(document.getDifyDocumentId()));
        docInfo.put("failReason", document.getFailReason());
        docInfo.put("updateTime", document.getUpdateTime());
        docInfo.put("createTime", document.getCreateTime());
        docInfo.put("canDownload", documentPermissionService.canDownload(userId, documentId));
        docInfo.put("canManage", documentPermissionService.canManage(userId, documentId));
        if (documentPermissionService.canView(userId, documentId) && StringUtils.isNotEmpty(document.getFileUrl())) {
            docInfo.put("fileUrl", fileStorageService.getAccessUrl(document.getFileUrl()));
        }
        result.put("document", docInfo);

        KbSpace space = spaceMapper.selectKbSpaceById(document.getSpaceId());
        if (space != null) {
            Map<String, Object> spaceInfo = new HashMap<>();
            spaceInfo.put("id", space.getId());
            spaceInfo.put("spaceName", space.getSpaceName());
            result.put("space", spaceInfo);
        }

        if (difyService.isConfigured() && space != null && StringUtils.isNotEmpty(space.getDifyDatasetId())
            && StringUtils.isNotEmpty(document.getDifyDocumentId())) {
            try {
                result.put("indexStats", difyService.getDocumentDetail(space.getDifyDatasetId(), document.getDifyDocumentId()));
            } catch (Exception e) {
                log.warn("Load AI document detail failed docId={} err={}", documentId, e.getMessage());
                result.put("engineError", e.getMessage());
            }
        }
        return result;
    }

    @Override
    public Map<String, Object> listDocumentSegments(Long documentId, Long userId, Integer page, Integer limit, String keyword) {
        KbDocument document = requireViewableDocument(documentId, userId);
        if (!difyService.isConfigured()) {
            throw new DifyException("AI 引擎未配置");
        }
        if (StringUtils.isEmpty(document.getDifyDocumentId())) {
            throw new DifyException("文档尚未同步到 AI 引擎，暂无分段数据");
        }
        KbSpace space = spaceMapper.selectKbSpaceById(document.getSpaceId());
        if (space == null || StringUtils.isEmpty(space.getDifyDatasetId())) {
            throw new DifyException("知识空间未绑定 AI 知识库");
        }
        int pageNum = page == null || page < 1 ? 1 : page;
        int pageSize = limit == null || limit < 1 ? 10 : Math.min(limit, 50);
        return difyService.listDocumentSegments(space.getDifyDatasetId(), document.getDifyDocumentId(),
            pageNum, pageSize, keyword);
    }

    @Override
    public Map<String, Object> updateDocumentSegment(Long documentId, Long userId, String segmentId, String content,
            String answer, Boolean enabled, List<String> keywords) {
        KbDocument document = requireManageableDocument(documentId, userId);
        if (!difyService.isConfigured()) {
            throw new DifyException("AI 引擎未配置");
        }
        if (StringUtils.isEmpty(document.getDifyDocumentId())) {
            throw new DifyException("文档尚未同步到 AI 引擎");
        }
        if (StringUtils.isEmpty(segmentId)) {
            throw new DifyException("分段 ID 不能为空");
        }
        if (content == null && answer == null && enabled == null && (keywords == null || keywords.isEmpty())) {
            throw new DifyException("请至少提供一项要更新的内容");
        }
        KbSpace space = spaceMapper.selectKbSpaceById(document.getSpaceId());
        if (space == null || StringUtils.isEmpty(space.getDifyDatasetId())) {
            throw new DifyException("知识空间未绑定 AI 知识库");
        }
        return difyService.updateDocumentSegment(space.getDifyDatasetId(), document.getDifyDocumentId(),
            segmentId, content, answer, enabled, keywords);
    }

    @Override
    public void publishDocument(Long documentId, String username) {
        KbDocument document = kbDocumentMapper.selectKbDocumentById(documentId);
        if (document == null) {
            throw new DifyException("文档不存在");
        }
        if (!"success".equals(document.getParseStatus())) {
            throw new DifyException("文档解析成功后才能发布");
        }
        syncDifyDocumentEnabled(document, true);
        document.setPublishStatus("published");
        document.setUpdateBy(username);
        kbDocumentMapper.updateKbDocument(document);

        KbPublishRecord record = new KbPublishRecord();
        record.setDocumentId(documentId);
        record.setSpaceId(document.getSpaceId());
        record.setPublishStatus("published");
        record.setCreateBy(username);
        publishRecordMapper.insertKbPublishRecord(record);
        log.info("Document published docId={} by={}", documentId, username);
    }

    @Override
    public void disableDocument(Long documentId, String username) {
        KbDocument document = kbDocumentMapper.selectKbDocumentById(documentId);
        if (document == null) {
            throw new DifyException("文档不存在");
        }
        syncDifyDocumentEnabled(document, false);
        document.setPublishStatus("disabled");
        document.setUpdateBy(username);
        kbDocumentMapper.updateKbDocument(document);

        KbPublishRecord record = new KbPublishRecord();
        record.setDocumentId(documentId);
        record.setSpaceId(document.getSpaceId());
        record.setPublishStatus("disabled");
        record.setCreateBy(username);
        publishRecordMapper.insertKbPublishRecord(record);
        log.info("Document disabled docId={} by={}", documentId, username);
    }

    private void uploadToDify(KbDocument document, KbSpace space, KbParseTask task, String username) {
        try {
            File localFile = fileStorageService.resolveAsLocalFile(document.getFileUrl());
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("doc_name", document.getDocName());
            Map<String, Object> result = difyService.uploadDocument(space.getDifyDatasetId(), localFile, metadata);
            document.setDifyDocumentId(String.valueOf(result.get("documentId")));
            document.setParseStatus("parsing");
            document.setPublishStatus("draft");
            document.setFailReason(null);
            document.setUpdateBy(username);
            kbDocumentMapper.updateKbDocument(document);

            task.setTaskStatus("parsing");
            task.setProgress(10);
            task.setDifyTaskId(result.get("batch") != null ? result.get("batch").toString() : null);
            task.setUpdateBy(username);
            parseTaskMapper.updateKbParseTask(task);
            syncDifyDocumentEnabledQuiet(document, false);
            log.info("Document uploaded to Dify docId={} difyDocId={}", document.getId(), document.getDifyDocumentId());
        } catch (Exception e) {
            document.setParseStatus("failed");
            document.setFailReason(StringUtils.substring(e.getMessage(), 0, 500));
            document.setUpdateBy(username);
            kbDocumentMapper.updateKbDocument(document);
            task.setTaskStatus("failed");
            task.setFailReason(document.getFailReason());
            task.setUpdateBy(username);
            parseTaskMapper.updateKbParseTask(task);
            log.error("Dify document upload failed docId={} err={}", document.getId(), e.getMessage());
        }
    }

    private String resolveDocType(String originalName) {
        if (originalName == null || !originalName.contains(".")) {
            return "";
        }
        return originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase();
    }

    private KbParseTask findParseTask(Long documentId) {
        KbParseTask query = new KbParseTask();
        query.setDocumentId(documentId);
        List<KbParseTask> tasks = parseTaskMapper.selectKbParseTaskList(query);
        return tasks.isEmpty() ? null : tasks.get(0);
    }

    private Map<String, Object> applyParseStatus(KbDocument document, KbParseTask task, Map<String, Object> status, String username) {
        String parseStatus = String.valueOf(status.get("status"));
        document.setParseStatus(parseStatus);
        if ("failed".equals(parseStatus) && status.get("error") != null) {
            document.setFailReason(String.valueOf(status.get("error")));
        } else if ("success".equals(parseStatus)) {
            document.setFailReason(null);
        }
        document.setUpdateBy(username);
        kbDocumentMapper.updateKbDocument(document);

        if (task != null) {
            task.setTaskStatus(parseStatus);
            task.setProgress(status.get("progress") != null ? Integer.valueOf(status.get("progress").toString()) : 0);
            if ("failed".equals(parseStatus)) {
                task.setFailReason(document.getFailReason());
            } else {
                task.setFailReason(null);
            }
            task.setUpdateBy(username);
            parseTaskMapper.updateKbParseTask(task);
        }

        if ("success".equals(parseStatus)) {
            syncDifyDocumentEnabledQuiet(document, "published".equals(document.getPublishStatus()));
        }

        log.info("Document parse status refreshed docId={} status={} progress={}",
            document.getId(), parseStatus, status.get("progress"));
        Map<String, Object> result = new HashMap<>();
        result.put("documentId", document.getId());
        result.put("parseStatus", parseStatus);
        result.put("publishStatus", document.getPublishStatus());
        result.put("failReason", document.getFailReason());
        result.put("progress", status.get("progress"));
        result.put("rawStatus", status.get("rawStatus"));
        result.put("stageLabel", status.get("stageLabel"));
        return result;
    }

    private void syncDifyDocumentEnabledQuiet(KbDocument document, boolean enabled) {
        try {
            syncDifyDocumentEnabled(document, enabled);
        } catch (Exception e) {
            log.warn("Quiet sync Dify document status failed docId={} enabled={} err={}",
                document != null ? document.getId() : null, enabled, e.getMessage());
        }
    }

    private String estimateStageLabel(int progress) {
        if (progress <= 5) {
            return "排队中";
        }
        if (progress <= 20) {
            return "解析中";
        }
        if (progress <= 35) {
            return "清洗中";
        }
        if (progress <= 50) {
            return "分块中";
        }
        if (progress < 100) {
            return "向量化中";
        }
        return "索引完成";
    }

    private void syncDifyDocumentEnabled(KbDocument document, boolean enabled) {
        if (document == null || StringUtils.isEmpty(document.getDifyDocumentId()) || !difyService.isConfigured()) {
            return;
        }
        KbSpace space = spaceMapper.selectKbSpaceById(document.getSpaceId());
        if (space == null || StringUtils.isEmpty(space.getDifyDatasetId())) {
            return;
        }
        try {
            difyService.updateDocumentStatus(space.getDifyDatasetId(), document.getDifyDocumentId(),
                enabled ? "enable" : "disable");
        } catch (Exception e) {
            log.warn("Sync Dify document status failed docId={} enabled={} err={}",
                document.getId(), enabled, e.getMessage());
            throw new DifyException("同步 AI 引擎文档状态失败：" + e.getMessage(), e);
        }
    }

    private KbDocument requireViewableDocument(Long documentId, Long userId) {
        KbDocument document = kbDocumentMapper.selectKbDocumentById(documentId);
        if (document == null) {
            throw new DifyException("文档不存在");
        }
        if (!documentPermissionService.canView(userId, documentId)) {
            throw new DifyException("您暂无该文档的查看权限");
        }
        return document;
    }

    private KbDocument requireManageableDocument(Long documentId, Long userId) {
        KbDocument document = kbDocumentMapper.selectKbDocumentById(documentId);
        if (document == null) {
            throw new DifyException("文档不存在");
        }
        if (!documentPermissionService.canManage(userId, documentId)) {
            throw new DifyException("您暂无该文档的管理权限");
        }
        return document;
    }

    private void deleteFromDifyIfNeeded(KbDocument document) {
        if (document == null || StringUtils.isEmpty(document.getDifyDocumentId()) || !difyService.isConfigured()) {
            return;
        }
        KbSpace space = spaceMapper.selectKbSpaceById(document.getSpaceId());
        if (space == null || StringUtils.isEmpty(space.getDifyDatasetId())) {
            return;
        }
        try {
            difyService.deleteDocument(space.getDifyDatasetId(), document.getDifyDocumentId());
            log.info("Document deleted from Dify docId={} difyDocId={}", document.getId(), document.getDifyDocumentId());
        } catch (Exception e) {
            log.warn("Delete Dify document failed docId={} difyDocId={} err={}",
                document.getId(), document.getDifyDocumentId(), e.getMessage());
        }
    }
}
