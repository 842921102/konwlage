package com.ruoyi.kb.qa.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.kb.document.domain.KbDocument;
import com.ruoyi.kb.portal.service.IKbPortalService;
import com.ruoyi.kb.qa.domain.KbChatMessage;
import com.ruoyi.kb.qa.domain.KbChatReference;
import com.ruoyi.kb.qa.domain.KbChatSession;
import com.ruoyi.kb.qa.service.IKbChatMessageService;
import com.ruoyi.kb.qa.service.IKbChatReferenceService;
import com.ruoyi.kb.qa.service.IKbChatService;
import com.ruoyi.kb.space.service.IKbSpaceService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/kb/chat")
public class KbChatController extends BaseController {
    @Autowired
    private IKbChatService chatService;
    @Autowired
    private IKbSpaceService spaceService;
    @Autowired
    private IKbChatMessageService messageService;
    @Autowired
    private IKbChatReferenceService referenceService;
    @Autowired
    private IKbPortalService portalService;

    @GetMapping("/status")
    public AjaxResult status() {
        Map<String, Object> data = new HashMap<>();
        data.put("aiEngineReady", chatService.isDifyReady());
        data.put("difyReady", chatService.isDifyReady());
        return success(data);
    }

    @GetMapping("/suggestions")
    public AjaxResult suggestions(@RequestParam(required = false, defaultValue = "8") int limit) {
        return success(portalService.listSuggestions(getUserId(), limit));
    }

    @GetMapping("/spaces")
    public AjaxResult spaces() {
        return success(spaceService.listAskableSpacesWithMeta(getUserId()));
    }

    @PostMapping("/send")
    public AjaxResult send(@RequestBody Map<String, Object> body) {
        Long spaceId = body.get("spaceId") != null ? Long.valueOf(body.get("spaceId").toString()) : null;
        Long sessionId = body.get("sessionId") != null ? Long.valueOf(body.get("sessionId").toString()) : null;
        String question = body.get("question") != null ? body.get("question").toString() : "";
        if (spaceId == null) {
            return error("请选择知识空间");
        }
        return success(chatService.sendMessage(getUserId(), getUsername(), spaceId, sessionId, question));
    }

    @PostMapping("/session")
    public AjaxResult createSession(@RequestBody Map<String, Object> body) {
        Long spaceId = Long.valueOf(body.get("spaceId").toString());
        String title = body.get("title") != null ? body.get("title").toString() : "新会话";
        return success(chatService.createSession(getUserId(), getUsername(), spaceId, title));
    }

    @GetMapping("/sessions")
    public AjaxResult sessions() {
        return success(chatService.listAccessibleSessions(getUserId()));
    }

    @DeleteMapping("/session/{sessionId}")
    public AjaxResult deleteSession(@PathVariable Long sessionId) {
        chatService.deleteSession(getUserId(), sessionId);
        return success();
    }

    @GetMapping("/session/{sessionId}")
    public AjaxResult sessionDetail(@PathVariable Long sessionId) {
        KbChatSession session = chatService.getSessionDetail(sessionId, getUserId());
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

    @GetMapping("/myQuestions")
    public TableDataInfo myQuestions() {
        startPage();
        KbChatMessage query = new KbChatMessage();
        query.setUserId(getUserId());
        return getDataTable(messageService.selectKbChatMessageList(query));
    }

    @GetMapping("/references/{messageId}")
    public AjaxResult references(@PathVariable Long messageId) {
        KbChatReference query = new KbChatReference();
        query.setMessageId(messageId);
        return success(referenceService.selectKbChatReferenceList(query));
    }

    @GetMapping("/reference/{referenceId}")
    public AjaxResult referenceDetail(@PathVariable Long referenceId) {
        Map<String, Object> detail = chatService.getReferenceDetail(referenceId, getUserId());
        if (detail == null) {
            return error("引用来源不存在");
        }
        return success(detail);
    }

    @GetMapping("/document/{id}/view")
    public AjaxResult viewDocument(@PathVariable Long id, HttpServletRequest request) {
        try {
            KbDocument doc = portalService.viewDocument(id, getUserId(), getUsername(), request);
            return success(doc);
        } catch (IllegalStateException e) {
            return error(e.getMessage());
        }
    }
}
