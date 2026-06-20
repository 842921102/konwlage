package com.ruoyi.kb.portal.service;



import java.util.List;

import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.kb.document.domain.KbDocument;

import com.ruoyi.kb.qa.domain.KbChatSession;

import jakarta.servlet.http.HttpServletRequest;



public interface IKbPortalService {

    Map<String, Object> getHomeData(Long userId);

    Map<String, Object> search(String keyword, Long spaceId, String type, Long userId);

    Map<String, Object> chat(Long userId, String username, Long spaceId, Long sessionId, String question);

    KbChatSession getSessionDetail(Long sessionId, Long userId);

    List<KbChatSession> listMySessions(Long userId);

    Map<String, Object> getStats(Long userId);

    void submitFeedback(Long userId, String username, Long messageId, String feedbackType, String content, Long spaceId);

    KbDocument uploadDocument(Long userId, String username, MultipartFile file, Long spaceId, Long categoryId);

    KbDocument viewDocument(Long id, Long userId, String username, HttpServletRequest request);

    KbDocument downloadDocument(Long id, Long userId, String username, HttpServletRequest request);

    void submitSearchSuggestion(Long userId, String username, String keyword, Long spaceId);

    List<Map<String, Object>> listSuggestions(Long userId, int limit);

}

