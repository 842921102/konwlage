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
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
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
        return kbDocumentMapper.insertKbDocument(entity);
    }

    @Override
    public int updateKbDocument(KbDocument entity) {
        return kbDocumentMapper.updateKbDocument(entity);
    }

    @Override
    public int deleteKbDocumentByIds(Long[] ids) {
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
            String filePath = RuoYiConfig.getUploadPath();
            String fileName = FileUploadUtils.upload(filePath, file);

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
                document.setFailReason("知识空间未绑定 Dify 知识库");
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
            throw new DifyException("知识空间未绑定 Dify 知识库，请先在知识空间执行「同步 AI 引擎」");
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
            throw new DifyException("文档尚未上传到 Dify");
        }
        KbSpace space = spaceMapper.selectKbSpaceById(document.getSpaceId());
        if (space == null || StringUtils.isEmpty(space.getDifyDatasetId())) {
            throw new DifyException("知识空间未绑定 Dify 知识库");
        }
        Map<String, Object> status = difyService.getDocumentStatus(space.getDifyDatasetId(), document.getDifyDocumentId());
        String parseStatus = String.valueOf(status.get("status"));
        document.setParseStatus(parseStatus);
        if ("failed".equals(parseStatus) && status.get("error") != null) {
            document.setFailReason(String.valueOf(status.get("error")));
        }
        document.setUpdateBy(username);
        kbDocumentMapper.updateKbDocument(document);

        KbParseTask query = new KbParseTask();
        query.setDocumentId(documentId);
        List<KbParseTask> tasks = parseTaskMapper.selectKbParseTaskList(query);
        if (!tasks.isEmpty()) {
            KbParseTask task = tasks.get(0);
            task.setTaskStatus(parseStatus);
            task.setProgress(status.get("progress") != null ? Integer.valueOf(status.get("progress").toString()) : 0);
            if ("failed".equals(parseStatus)) {
                task.setFailReason(document.getFailReason());
            }
            task.setUpdateBy(username);
            parseTaskMapper.updateKbParseTask(task);
        }
        log.info("Document parse status refreshed docId={} status={}", documentId, parseStatus);
        Map<String, Object> result = new HashMap<>();
        result.put("documentId", documentId);
        result.put("parseStatus", parseStatus);
        result.put("publishStatus", document.getPublishStatus());
        result.put("failReason", document.getFailReason());
        result.put("progress", status.get("progress"));
        return result;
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
            File localFile = resolveLocalFile(document.getFileUrl());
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

    private File resolveLocalFile(String fileUrl) {
        String localPath = RuoYiConfig.getProfile() + StringUtils.substringAfter(fileUrl, Constants.RESOURCE_PREFIX);
        File file = new File(localPath);
        if (!file.exists()) {
            throw new DifyException("本地文件不存在，无法同步到 Dify");
        }
        return file;
    }

    private String resolveDocType(String originalName) {
        if (originalName == null || !originalName.contains(".")) {
            return "";
        }
        return originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase();
    }
}
