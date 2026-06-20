package com.ruoyi.kb.portal.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.analysis.service.KbAnalysisService;
import com.ruoyi.kb.audit.service.KbAuditService;
import com.ruoyi.kb.document.domain.KbDocument;
import com.ruoyi.kb.document.service.IKbDocumentService;
import com.ruoyi.kb.feedback.service.IKbIssueHandleService;
import com.ruoyi.kb.permission.service.DocumentPermissionService;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;
import com.ruoyi.kb.portal.mapper.KbPortalMapper;
import com.ruoyi.kb.portal.service.IKbQuestionRecommendService;
import com.ruoyi.kb.portal.service.IKbPortalService;
import com.ruoyi.kb.system.storage.IKbFileStorageService;
import com.ruoyi.kb.qa.domain.KbChatSession;
import com.ruoyi.kb.qa.service.IKbChatService;
import com.ruoyi.kb.system.domain.KbEnterprise;
import com.ruoyi.kb.system.mapper.KbEnterpriseMapper;
import com.ruoyi.kb.system.storage.IKbFileStorageService;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class KbPortalServiceImpl implements IKbPortalService {
    @Autowired
    private KbPortalMapper portalMapper;
    @Autowired
    private KbEnterpriseMapper enterpriseMapper;
    @Autowired
    private IKbChatService chatService;
    @Autowired
    private IKbDocumentService documentService;
    @Autowired
    private KbSpacePermissionService permissionService;
    @Autowired
    private DocumentPermissionService documentPermissionService;
    @Autowired
    private KbAuditService auditService;
    @Autowired
    private IKbIssueHandleService issueHandleService;
    @Autowired
    private IKbQuestionRecommendService questionRecommendService;
    @Autowired
    private IKbFileStorageService fileStorageService;
    @Autowired
    private KbAnalysisService analysisService;

    @Override
    public Map<String, Object> getHomeData(Long userId) {
        Map<String, Object> data = new HashMap<>();
        KbEnterprise enterprise = enterpriseMapper.selectKbEnterpriseFirst();
        if (enterprise != null) {
            data.put("systemName", StringUtils.isNotEmpty(enterprise.getSystemName()) ? enterprise.getSystemName() : "企业私有化 AI 知识库");
            data.put("logoUrl", enterprise.getLogoUrl());
        } else {
            data.put("systemName", "企业私有化 AI 知识库");
        }
        List<Long> viewableIds = permissionService.getUserAccessibleSpaceIds(userId);
        data.put("spaces", portalMapper.selectSpacesWithDocCount(viewableIds));
        data.put("recentDocs", portalMapper.selectRecentDocumentsBySpaces(viewableIds, 5));
        data.put("suggestions", questionRecommendService.recommend(userId, 12));
        data.put("aiEngineReady", chatService.isDifyReady());
        data.put("difyReady", chatService.isDifyReady());
        data.put("isAdmin", permissionService.isEnterpriseAdmin(userId));
        return data;
    }

    @Override
    public Map<String, Object> search(String keyword, Long spaceId, String type, Long userId) {
        Map<String, Object> result = new HashMap<>();
        if (StringUtils.isEmpty(keyword)) {
            result.put("documents", new ArrayList<>());
            result.put("faqs", new ArrayList<>());
            result.put("chats", new ArrayList<>());
            result.put("total", 0);
            return result;
        }
        if ("ai".equals(type)) {
            result.put("redirect", "chat");
            result.put("keyword", keyword);
            return result;
        }
        List<Map<String, Object>> documents = new ArrayList<>();
        List<Map<String, Object>> faqs = new ArrayList<>();
        List<Map<String, Object>> chats = new ArrayList<>();
        boolean searchAll = StringUtils.isEmpty(type) || "all".equals(type);
        if (searchAll || "document".equals(type) || "file".equals(type)) {
            for (Map<String, Object> item : portalMapper.searchDocuments(keyword, spaceId, 20)) {
                Long docId = toLong(item.get("id"));
                if (docId != null && documentPermissionService.canView(userId, docId)) {
                    documents.add(item);
                }
            }
        }
        if (searchAll || "faq".equals(type)) {
            for (Map<String, Object> item : portalMapper.searchFaq(keyword, spaceId, 20)) {
                Long faqSpaceId = toLong(item.get("spaceId"));
                if (faqSpaceId == null || permissionService.canView(userId, faqSpaceId)) {
                    faqs.add(item);
                }
            }
        }
        if (searchAll || "chat".equals(type) || "qa".equals(type)) {
            if (permissionService.isEnterpriseAdmin(userId)) {
                for (Map<String, Object> item : portalMapper.searchChatHistory(keyword, null, spaceId, 20)) {
                    chats.add(item);
                }
            } else {
                for (Map<String, Object> item : portalMapper.searchChatHistory(keyword, userId, spaceId, 20)) {
                    chats.add(item);
                }
            }
        }
        result.put("documents", documents);
        result.put("faqs", faqs);
        result.put("chats", chats);
        result.put("total", documents.size() + faqs.size() + chats.size());
        return result;
    }

    @Override
    public Map<String, Object> chat(Long userId, String username, Long spaceId, Long sessionId, String question) {
        return chatService.sendMessage(userId, username, spaceId, sessionId, question);
    }

    @Override
    public KbChatSession getSessionDetail(Long sessionId, Long userId) {
        return chatService.getSessionDetail(sessionId, userId);
    }

    @Override
    public List<KbChatSession> listMySessions(Long userId) {
        return chatService.listAccessibleSessions(userId);
    }

    @Override
    public Map<String, Object> getStats(Long userId) {
        return analysisService.getBasicStats(userId);
    }

    @Override
    public void submitFeedback(Long userId, String username, Long messageId, String feedbackType, String content, Long spaceId) {
        chatService.submitFeedback(userId, username, messageId, feedbackType, content, spaceId);
    }

    @Override
    public KbDocument uploadDocument(Long userId, String username, MultipartFile file, Long spaceId, Long categoryId) {
        if (!permissionService.canUpload(userId, spaceId)) {
            throw new IllegalStateException("您暂无该知识库的上传权限");
        }
        return documentService.uploadDocument(userId, username, file, spaceId, categoryId);
    }

    @Override
    public KbDocument viewDocument(Long id, Long userId, String username, HttpServletRequest request) {
        KbDocument doc = documentService.selectKbDocumentById(id);
        if (doc == null) {
            throw new IllegalArgumentException("文档不存在");
        }
        if (!documentPermissionService.canView(userId, id)) {
            throw new IllegalStateException("您暂无该文档的查看权限");
        }
        Long deptId = null;
        try { deptId = SecurityUtils.getDeptId(); } catch (Exception ignored) {}
        auditService.logDocumentAccess("document_view", doc.getId(), doc.getDocName(), userId, username, deptId, request);
        doc.setFileUrl(fileStorageService.getAccessUrl(doc.getFileUrl()));
        return doc;
    }

    @Override
    public KbDocument downloadDocument(Long id, Long userId, String username, HttpServletRequest request) {
        KbDocument doc = documentService.selectKbDocumentById(id);
        if (doc == null) {
            throw new IllegalArgumentException("文档不存在");
        }
        if (!documentPermissionService.canDownload(userId, id)) {
            throw new IllegalStateException("您暂无该文档的下载权限");
        }
        Long deptId = null;
        try { deptId = SecurityUtils.getDeptId(); } catch (Exception ignored) {}
        auditService.logDocumentAccess("document_download", doc.getId(), doc.getDocName(), userId, username, deptId, request);
        doc.setFileUrl(fileStorageService.getAccessUrl(doc.getFileUrl()));
        return doc;
    }

    @Override
    public void submitSearchSuggestion(Long userId, String username, String keyword, Long spaceId) {
        issueHandleService.createFromSearchNoResult(userId, username, keyword, spaceId);
    }

    @Override
    public List<Map<String, Object>> listSuggestions(Long userId, int limit) {
        return questionRecommendService.recommend(userId, limit);
    }

    private Long toLong(Object value) {
        return value != null ? Long.valueOf(value.toString()) : null;
    }
}
