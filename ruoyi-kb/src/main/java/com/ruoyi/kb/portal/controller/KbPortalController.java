package com.ruoyi.kb.portal.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.document.domain.KbDocument;
import com.ruoyi.kb.feedback.domain.KbIssue;
import com.ruoyi.kb.feedback.service.IKbIssueService;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;
import com.ruoyi.kb.portal.service.IKbPortalService;
import com.ruoyi.kb.qa.domain.KbChatMessage;
import com.ruoyi.kb.qa.domain.KbChatReference;
import com.ruoyi.kb.qa.domain.KbChatSession;
import com.ruoyi.kb.qa.service.IKbChatMessageService;
import com.ruoyi.kb.qa.service.IKbChatReferenceService;
import com.ruoyi.kb.space.service.IKbSpaceService;
import com.ruoyi.kb.system.domain.KbEnterprise;
import com.ruoyi.kb.system.service.IKbEnterpriseService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/kb/portal")
public class KbPortalController extends BaseController {
    @Autowired
    private IKbPortalService portalService;
    @Autowired
    private IKbSpaceService spaceService;
    @Autowired
    private IKbChatMessageService messageService;
    @Autowired
    private IKbChatReferenceService referenceService;
    @Autowired
    private IKbIssueService issueService;
    @Autowired
    private KbSpacePermissionService permissionService;
    @Autowired
    private IKbEnterpriseService enterpriseService;

    @Anonymous
    @GetMapping("/branding")
    public AjaxResult branding() {
        KbEnterprise enterprise = enterpriseService.selectKbEnterpriseFirst();
        Map<String, Object> data = new HashMap<>();
        if (enterprise != null) {
            data.put("systemName", StringUtils.defaultIfEmpty(enterprise.getSystemName(), "企业私有化 AI 知识库"));
            data.put("logoUrl", enterprise.getLogoUrl());
            data.put("loginTitle", enterprise.getLoginTitle());
            data.put("loginFooterTip", enterprise.getLoginFooterTip());
            data.put("copyrightInfo", enterprise.getCopyrightInfo());
            data.put("themeColor", enterprise.getThemeColor());
        }
        return success(data);
    }

    @GetMapping("/home")
    public AjaxResult home() {
        return success(portalService.getHomeData(getUserId()));
    }

    @GetMapping("/suggestions")
    public AjaxResult suggestions(@RequestParam(required = false, defaultValue = "8") int limit) {
        return success(portalService.listSuggestions(getUserId(), limit));
    }

    @GetMapping("/spaces")
    public AjaxResult spaces() {
        return success(spaceService.listAccessibleSpacesWithMeta(getUserId()));
    }

    @GetMapping("/search")
    public AjaxResult search(@RequestParam String keyword,
                             @RequestParam(required = false) Long spaceId,
                             @RequestParam(required = false, defaultValue = "all") String type) {
        return success(portalService.search(keyword, spaceId, type, getUserId()));
    }

    @PostMapping("/search/suggest")
    public AjaxResult searchSuggest(@RequestBody Map<String, Object> body) {
        String keyword = body.get("keyword") != null ? body.get("keyword").toString() : "";
        Long spaceId = body.get("spaceId") != null ? Long.valueOf(body.get("spaceId").toString()) : null;
        portalService.submitSearchSuggestion(getUserId(), getUsername(), keyword, spaceId);
        return success("已提交知识补充建议");
    }

    @GetMapping("/stats")
    public AjaxResult stats() {
        return success(portalService.getStats(getUserId()));
    }

    @PostMapping("/chat")
    public AjaxResult chat(@RequestBody Map<String, Object> body) {
        Long spaceId = body.get("spaceId") != null ? Long.valueOf(body.get("spaceId").toString()) : 1L;
        Long sessionId = body.get("sessionId") != null ? Long.valueOf(body.get("sessionId").toString()) : null;
        String question = body.get("question") != null ? body.get("question").toString() : "";
        return success(portalService.chat(getUserId(), getUsername(), spaceId, sessionId, question));
    }

    @GetMapping("/chat/sessions")
    public AjaxResult sessions() {
        return success(portalService.listMySessions(getUserId()));
    }

    @GetMapping("/chat/session/{sessionId}")
    public AjaxResult sessionDetail(@PathVariable Long sessionId) {
        KbChatSession session = portalService.getSessionDetail(sessionId, getUserId());
        if (session == null) {
            return error("会话不存在");
        }
        KbChatMessage query = new KbChatMessage();
        query.setSessionId(sessionId);
        List<KbChatMessage> messages = messageService.selectKbChatMessageList(query);
        List<Map<String, Object>> messageList = new ArrayList<>();
        for (KbChatMessage message : messages) {
            Map<String, Object> item = new HashMap<>();
            item.put("message", message);
            KbChatReference refQuery = new KbChatReference();
            refQuery.setMessageId(message.getId());
            item.put("references", referenceService.selectKbChatReferenceList(refQuery));
            messageList.add(item);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("session", session);
        data.put("messages", messageList);
        return success(data);
    }

    @GetMapping("/chat/myQuestions")
    public TableDataInfo myQuestions() {
        startPage();
        KbChatMessage query = new KbChatMessage();
        query.setUserId(getUserId());
        return getDataTable(messageService.selectKbChatMessageList(query));
    }

    @GetMapping("/chat/references/{messageId}")
    public AjaxResult references(@PathVariable Long messageId) {
        KbChatReference query = new KbChatReference();
        query.setMessageId(messageId);
        return success(referenceService.selectKbChatReferenceList(query));
    }

    @GetMapping("/document/{id}")
    public AjaxResult document(@PathVariable Long id, HttpServletRequest request) {
        try {
            return success(portalService.viewDocument(id, getUserId(), getUsername(), request));
        } catch (IllegalStateException e) {
            return error(e.getMessage());
        }
    }

    @GetMapping("/document/{id}/download")
    public AjaxResult downloadDocument(@PathVariable Long id, HttpServletRequest request) {
        try {
            return success(portalService.downloadDocument(id, getUserId(), getUsername(), request));
        } catch (IllegalStateException e) {
            return error(e.getMessage());
        }
    }

    @PostMapping("/feedback")
    public AjaxResult feedback(@RequestBody Map<String, Object> body) {
        Long messageId = Long.valueOf(body.get("messageId").toString());
        String feedbackType = body.get("feedbackType").toString();
        String content = body.get("content") != null ? body.get("content").toString() : "";
        Long spaceId = body.get("spaceId") != null ? Long.valueOf(body.get("spaceId").toString()) : null;
        portalService.submitFeedback(getUserId(), getUsername(), messageId, feedbackType, content, spaceId);
        return success();
    }

    @PostMapping("/document/upload")
    public AjaxResult upload(@RequestParam("file") MultipartFile file,
                             @RequestParam Long spaceId,
                             @RequestParam(required = false) Long categoryId) {
        try {
            KbDocument document = portalService.uploadDocument(getUserId(), getUsername(), file, spaceId, categoryId);
            return success(document);
        } catch (IllegalStateException e) {
            return error(e.getMessage());
        }
    }

    @GetMapping("/issues")
    public TableDataInfo issues(KbIssue query) {
        startPage();
        if (!permissionService.isEnterpriseAdmin(getUserId())) {
            query.setOwnerUserId(getUserId());
        }
        return getDataTable(issueService.selectKbIssueList(query));
    }

    @GetMapping("/space/{spaceId}/permissions")
    public AjaxResult spacePermissions(@PathVariable Long spaceId) {
        return success(spaceService.getSpacePermissionsForUser(getUserId(), spaceId));
    }
}
