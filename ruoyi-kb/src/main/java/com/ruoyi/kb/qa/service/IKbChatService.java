package com.ruoyi.kb.qa.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.kb.qa.domain.KbChatSession;

public interface IKbChatService {
    Map<String, Object> sendMessage(Long userId, String username, Long spaceId, Long sessionId, String question);
    List<KbChatSession> listAccessibleSessions(Long userId);
    void deleteSession(Long userId, Long sessionId);
    KbChatSession createSession(Long userId, String username, Long spaceId, String title);
    boolean isDifyReady();
    void submitFeedback(Long userId, String username, Long messageId, String feedbackType, String content, Long spaceId);
    KbChatSession getSessionDetail(Long sessionId, Long userId);
    Map<String, Object> getReferenceDetail(Long referenceId, Long userId);
}
