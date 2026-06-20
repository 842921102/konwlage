package com.ruoyi.kb.qa.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.common.util.KbDisplayTextUtils;
import com.ruoyi.kb.dify.exception.DifyException;
import com.ruoyi.kb.dify.service.DifyConfigService;
import com.ruoyi.kb.dify.service.DifyService;
import com.ruoyi.kb.document.domain.KbDocument;
import com.ruoyi.kb.document.mapper.KbDocumentMapper;
import com.ruoyi.kb.feedback.domain.KbFeedback;
import com.ruoyi.kb.feedback.domain.KbIssue;
import com.ruoyi.kb.feedback.mapper.KbFeedbackMapper;
import com.ruoyi.kb.feedback.mapper.KbIssueMapper;
import com.ruoyi.kb.model.domain.KbDifyConfig;
import com.ruoyi.kb.permission.service.DocumentPermissionService;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;
import com.ruoyi.kb.qa.domain.KbChatMessage;
import com.ruoyi.kb.qa.domain.KbChatReference;
import com.ruoyi.kb.qa.domain.KbChatSession;
import com.ruoyi.kb.qa.mapper.KbChatMessageMapper;
import com.ruoyi.kb.qa.mapper.KbChatReferenceMapper;
import com.ruoyi.kb.qa.mapper.KbChatSessionMapper;
import com.ruoyi.kb.qa.service.IKbChatService;
import com.ruoyi.kb.space.domain.KbSpace;
import com.ruoyi.kb.space.mapper.KbSpaceMapper;
import com.ruoyi.kb.system.storage.IKbFileStorageService;
import com.ruoyi.kb.portal.mapper.KbPortalMapper;

@Service
public class KbChatServiceImpl implements IKbChatService {
    private static final Logger log = LoggerFactory.getLogger(KbChatServiceImpl.class);
    public static final Long ALL_SPACES_ID = 0L;

    @Autowired private KbSpaceMapper spaceMapper;
    @Autowired private KbPortalMapper portalMapper;
    @Autowired private KbChatSessionMapper sessionMapper;
    @Autowired private KbChatMessageMapper messageMapper;
    @Autowired private KbChatReferenceMapper referenceMapper;
    @Autowired private KbDocumentMapper documentMapper;
    @Autowired private KbIssueMapper issueMapper;
    @Autowired private KbFeedbackMapper feedbackMapper;
    @Autowired private DifyService difyService;
    @Autowired private DifyConfigService difyConfigService;
    @Autowired private KbSpacePermissionService permissionService;
    @Autowired private DocumentPermissionService documentPermissionService;
    @Autowired private IKbFileStorageService fileStorageService;

    @Override
    public boolean isDifyReady() {
        return difyService.isConfigured();
    }

    @Override
    public Map<String, Object> sendMessage(Long userId, String username, Long spaceId, Long sessionId, String question) {
        if (!difyService.isConfigured()) {
            throw new DifyException("请先配置 AI 引擎");
        }
        if (ALL_SPACES_ID.equals(spaceId)) {
            return sendMessageAcrossSpaces(userId, username, sessionId, question);
        }
        if (!permissionService.canAsk(userId, spaceId)) {
            throw new DifyException("您暂无该知识库的提问权限");
        }
        KbSpace space = spaceMapper.selectKbSpaceById(spaceId);
        if (space == null) {
            throw new DifyException("知识空间不存在");
        }
        if (!"success".equals(space.getSyncStatus()) || StringUtils.isEmpty(space.getDifyDatasetId())) {
            throw new DifyException("该知识库暂未完成同步");
        }
        Long publishedCount = portalMapper.countPublishedBySpaceId(spaceId);
        if (publishedCount == null || publishedCount == 0) {
            throw new DifyException("该知识库暂无可问答内容");
        }
        List<Long> askableDocIds = documentPermissionService.getUserAskableDocumentIds(userId, spaceId);
        if (askableDocIds.isEmpty()) {
            throw new DifyException("当前知识库暂无您可访问的问答内容。");
        }
        KbChatSession session = resolveSession(userId, username, spaceId, sessionId, question);
        KbDifyConfig config = difyConfigService.getActiveConfig();
        Map<String, Object> inputs = new HashMap<>();
        if (StringUtils.isNotEmpty(space.getDifyDatasetId())) {
            inputs.put("dataset_id", space.getDifyDatasetId());
        }
        Map<String, Object> difyResult;
        try {
            difyResult = difyService.chat(config.getAppId(), String.valueOf(userId), question,
                session.getDifyConversationId(), inputs);
        } catch (Exception e) {
            log.error("Dify chat failed spaceId={} userId={} err={}", spaceId, userId, e.getMessage());
            throw new DifyException("AI 服务调用失败：" + e.getMessage(), e);
        }
        String answer = KbDisplayTextUtils.cleanAnswer(String.valueOf(difyResult.get("answer")));
        KbChatMessage message = new KbChatMessage();
        message.setSessionId(session.getId());
        message.setSpaceId(spaceId);
        message.setUserId(userId);
        message.setQuestionContent(KbDisplayTextUtils.cleanQuestion(question));
        message.setAnswerContent(answer);
        message.setDifyMessageId(String.valueOf(difyResult.get("messageId")));
        message.setFeedbackStatus("none");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> refs = (List<Map<String, Object>>) difyResult.get("references");
        message.setHasReference(refs != null && !refs.isEmpty() ? "1" : "0");
        message.setHitKnowledge(message.getHasReference());
        messageMapper.insertKbChatMessage(message);
        List<Map<String, Object>> savedRefs = saveReferences(message.getId(), spaceId, refs, userId);
        session.setDifyConversationId(String.valueOf(difyResult.get("conversationId")));
        session.setMessageCount((session.getMessageCount() == null ? 0 : session.getMessageCount()) + 1);
        session.setUpdateBy(username);
        sessionMapper.updateKbChatSession(session);
        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", session.getId());
        result.put("messageId", message.getId());
        result.put("answer", answer);
        result.put("references", savedRefs);
        result.put("hasReference", message.getHasReference());
        return result;
    }

    @Override
    public List<KbChatSession> listAccessibleSessions(Long userId) {
        KbChatSession query = new KbChatSession();
        query.setUserId(userId);
        List<KbChatSession> sessions = sessionMapper.selectKbChatSessionList(query);
        List<KbChatSession> allowed = new ArrayList<>();
        for (KbChatSession session : sessions) {
            if (ALL_SPACES_ID.equals(session.getSpaceId())) {
                if (!permissionService.getUserAskableSpaceIds(userId).isEmpty()) {
                    allowed.add(session);
                }
            } else if (permissionService.canAsk(userId, session.getSpaceId())) {
                allowed.add(session);
            }
        }
        return allowed;
    }

    @Override
    public void deleteSession(Long userId, Long sessionId) {
        KbChatSession session = sessionMapper.selectKbChatSessionById(sessionId);
        if (session == null || !userId.equals(session.getUserId())) {
            throw new DifyException("会话不存在");
        }
        sessionMapper.deleteKbChatSessionById(sessionId);
    }

    @Override
    public KbChatSession createSession(Long userId, String username, Long spaceId, String title) {
        if (ALL_SPACES_ID.equals(spaceId)) {
            if (permissionService.getUserAskableSpaceIds(userId).isEmpty()) {
                throw new DifyException("您暂无可问答的知识库");
            }
        } else if (!permissionService.canAsk(userId, spaceId)) {
            throw new DifyException("您暂无该知识库的提问权限");
        }
        KbChatSession session = new KbChatSession();
        session.setSessionTitle(title);
        session.setSpaceId(spaceId);
        session.setUserId(userId);
        session.setMessageCount(0);
        session.setStatus("0");
        session.setCreateBy(username);
        sessionMapper.insertKbChatSession(session);
        return session;
    }

    @Override
    public KbChatSession getSessionDetail(Long sessionId, Long userId) {
        KbChatSession session = sessionMapper.selectKbChatSessionById(sessionId);
        if (session == null || !userId.equals(session.getUserId())) {
            return null;
        }
        if (ALL_SPACES_ID.equals(session.getSpaceId())) {
            if (permissionService.getUserAskableSpaceIds(userId).isEmpty()) {
                return null;
            }
            return session;
        }
        if (!permissionService.canAsk(userId, session.getSpaceId())) {
            return null;
        }
        return session;
    }

    @Override
    public Map<String, Object> getReferenceDetail(Long referenceId, Long userId) {
        KbChatReference ref = referenceMapper.selectKbChatReferenceById(referenceId);
        if (ref == null) {
            return null;
        }
        Map<String, Object> detail = new HashMap<>();
        detail.put("documentName", ref.getDocumentName());
        detail.put("quoteContent", ref.getQuoteContent());
        detail.put("score", ref.getScore());
        detail.put("pageNo", ref.getPageNo());
        detail.put("sectionTitle", ref.getSectionTitle());
        detail.put("spaceId", ref.getSpaceId());
        KbSpace space = spaceMapper.selectKbSpaceById(ref.getSpaceId());
        detail.put("spaceName", space != null ? space.getSpaceName() : "");
        KbDocument doc = ref.getDocumentId() != null ? documentMapper.selectKbDocumentById(ref.getDocumentId()) : null;
        if (doc != null) {
            detail.put("documentId", doc.getId());
            detail.put("ownerUserId", doc.getOwnerUserId());
            detail.put("updateTime", doc.getUpdateTime());
            detail.put("publishStatus", doc.getPublishStatus());
            boolean canView = documentPermissionService.canView(userId, doc.getId());
            detail.put("canView", canView);
            detail.put("fileUrl", canView && documentPermissionService.canDownload(userId, doc.getId())
                ? fileStorageService.getAccessUrl(doc.getFileUrl()) : null);
            if ("disabled".equals(doc.getPublishStatus()) || "expired".equals(doc.getPublishStatus())) {
                detail.put("statusWarning", "该文档已停用或过期");
            }
        }
        return detail;
    }

    @Override
    public void submitFeedback(Long userId, String username, Long messageId, String feedbackType, String content, Long spaceId) {
        KbChatMessage message = messageMapper.selectKbChatMessageById(messageId);
        if (message == null) {
            return;
        }
        message.setFeedbackStatus(feedbackType);
        messageMapper.updateKbChatMessage(message);
        if ("useful".equals(feedbackType)) {
            log.info("Chat feedback useful messageId={} userId={}", messageId, userId);
            return;
        }
        KbFeedback feedback = new KbFeedback();
        feedback.setMessageId(messageId);
        feedback.setSpaceId(spaceId != null ? spaceId : message.getSpaceId());
        feedback.setUserId(userId);
        feedback.setFeedbackType(feedbackType);
        feedback.setFeedbackContent(StringUtils.isEmpty(content) ? message.getQuestionContent() : content);
        feedback.setHandleStatus("pending");
        feedbackMapper.insertKbFeedback(feedback);
        KbIssue issue = new KbIssue();
        issue.setIssueTitle(KbDisplayTextUtils.issueTitleFromFeedback(feedbackType));
        issue.setIssueContent(feedback.getFeedbackContent());
        issue.setSourceType("feedback");
        issue.setSourceId(feedback.getId());
        issue.setSpaceId(feedback.getSpaceId());
        issue.setPriority("normal");
        issue.setOwnerUserId(userId);
        issue.setStatus("pending");
        issue.setCreateBy(username);
        issueMapper.insertKbIssue(issue);
        log.info("Issue created from feedback issueId={} messageId={}", issue.getId(), messageId);
    }

    private List<Map<String, Object>> saveReferences(Long messageId, Long spaceId, List<Map<String, Object>> refs, Long userId) {
        List<Map<String, Object>> saved = new ArrayList<>();
        if (refs == null) {
            return saved;
        }
        for (Map<String, Object> ref : refs) {
            String difyDocId = ref.get("documentId") != null ? ref.get("documentId").toString() : null;
            KbDocument localDoc = findLocalDocument(spaceId, difyDocId, String.valueOf(ref.get("documentName")));
            if (localDoc != null && !documentPermissionService.canAsk(userId, localDoc.getId())) {
                continue;
            }
            if (localDoc == null && !permissionService.canView(userId, spaceId)) {
                continue;
            }
            KbChatReference entity = new KbChatReference();
            entity.setMessageId(messageId);
            entity.setSpaceId(spaceId);
            if (localDoc != null) {
                entity.setDocumentId(localDoc.getId());
                entity.setDocumentName(localDoc.getDocName());
            } else {
                entity.setDocumentName(String.valueOf(ref.get("documentName")));
            }
            entity.setQuoteContent(String.valueOf(ref.get("quoteContent")));
            if (ref.get("score") != null) {
                entity.setScore(new BigDecimal(ref.get("score").toString()));
            }
            entity.setSectionTitle(ref.get("sectionTitle") != null ? ref.get("sectionTitle").toString() : null);
            entity.setDifySegmentId(ref.get("difySegmentId") != null ? ref.get("difySegmentId").toString() : null);
            referenceMapper.insertKbChatReference(entity);
            Map<String, Object> item = new HashMap<>(ref);
            item.put("referenceId", entity.getId());
            item.put("documentId", entity.getDocumentId());
            item.put("documentName", entity.getDocumentName());
            if (localDoc != null) {
                boolean canView = documentPermissionService.canView(userId, localDoc.getId());
                item.put("canView", canView);
                item.put("fileUrl", canView && documentPermissionService.canDownload(userId, localDoc.getId())
                    ? fileStorageService.getAccessUrl(localDoc.getFileUrl()) : null);
                item.put("publishStatus", localDoc.getPublishStatus());
                item.put("expired", "expired".equals(localDoc.getPublishStatus()));
                item.put("disabled", "disabled".equals(localDoc.getPublishStatus()));
                if ("disabled".equals(localDoc.getPublishStatus()) || "expired".equals(localDoc.getPublishStatus())) {
                    item.put("statusWarning", "该文档已停用或过期");
                }
            } else {
                item.put("canView", true);
            }
            saved.add(item);
        }
        return saved;
    }

    private KbDocument findLocalDocument(Long spaceId, String difyDocId, String docName) {
        if (StringUtils.isNotEmpty(difyDocId)) {
            KbDocument query = new KbDocument();
            query.setSpaceId(spaceId);
            query.setDifyDocumentId(difyDocId);
            List<KbDocument> docs = documentMapper.selectKbDocumentList(query);
            if (!docs.isEmpty()) {
                return docs.get(0);
            }
        }
        if (StringUtils.isNotEmpty(docName) && !"null".equals(docName)) {
            KbDocument query = new KbDocument();
            query.setSpaceId(spaceId);
            query.setDocName(docName);
            List<KbDocument> docs = documentMapper.selectKbDocumentList(query);
            if (!docs.isEmpty()) {
                return docs.get(0);
            }
        }
        return null;
    }

    private KbChatSession resolveSession(Long userId, String username, Long spaceId, Long sessionId, String question) {
        if (sessionId != null) {
            KbChatSession existing = sessionMapper.selectKbChatSessionById(sessionId);
            if (existing != null && userId.equals(existing.getUserId())) {
                return existing;
            }
        }
        String title = question.length() > 20 ? question.substring(0, 20) + "..." : question;
        return createSession(userId, username, spaceId, title);
    }

    private Map<String, Object> sendMessageAcrossSpaces(Long userId, String username, Long sessionId, String question) {
        List<KbSpace> spaces = listAskableSyncedSpaces(userId);
        if (spaces.isEmpty()) {
            throw new DifyException("暂无可问答的知识库内容");
        }
        if (spaces.size() == 1) {
            return sendMessage(userId, username, spaces.get(0).getId(), sessionId, question);
        }
        List<RetrievalCandidate> candidates = new ArrayList<>();
        for (KbSpace space : spaces) {
            List<Map<String, Object>> chunks = difyService.retrieveChunks(space.getDifyDatasetId(), question, 3);
            for (Map<String, Object> chunk : chunks) {
                candidates.add(new RetrievalCandidate(space, chunk));
            }
        }
        candidates.sort((a, b) -> Double.compare(b.score, a.score));
        List<RetrievalCandidate> allowed = new ArrayList<>();
        for (RetrievalCandidate candidate : candidates) {
            if (isRetrievalAllowed(userId, candidate)) {
                allowed.add(candidate);
            }
        }
        if (allowed.isEmpty()) {
            throw new DifyException("当前暂无您可访问的问答内容。");
        }
        int topN = Math.min(6, allowed.size());
        List<RetrievalCandidate> topHits = allowed.subList(0, topN);
        KbSpace primarySpace = topHits.get(0).space;
        String augmentedQuestion = buildAugmentedQuestion(question, topHits);
        KbChatSession session = resolveSession(userId, username, ALL_SPACES_ID, sessionId, question);
        KbDifyConfig config = difyConfigService.getActiveConfig();
        Map<String, Object> inputs = new HashMap<>();
        inputs.put("dataset_id", primarySpace.getDifyDatasetId());
        Map<String, Object> difyResult;
        try {
            difyResult = difyService.chat(config.getAppId(), String.valueOf(userId), augmentedQuestion,
                session.getDifyConversationId(), inputs);
        } catch (Exception e) {
            log.error("Dify cross-space chat failed userId={} err={}", userId, e.getMessage());
            throw new DifyException("AI 服务调用失败：" + e.getMessage(), e);
        }
        String answer = KbDisplayTextUtils.cleanAnswer(String.valueOf(difyResult.get("answer")));
        KbChatMessage message = new KbChatMessage();
        message.setSessionId(session.getId());
        message.setSpaceId(ALL_SPACES_ID);
        message.setUserId(userId);
        message.setQuestionContent(KbDisplayTextUtils.cleanQuestion(question));
        message.setAnswerContent(answer);
        message.setDifyMessageId(String.valueOf(difyResult.get("messageId")));
        message.setFeedbackStatus("none");
        message.setHasReference("1");
        message.setHitKnowledge("1");
        messageMapper.insertKbChatMessage(message);
        List<Map<String, Object>> savedRefs = saveRetrievalReferences(message.getId(), topHits, userId);
        session.setDifyConversationId(String.valueOf(difyResult.get("conversationId")));
        session.setMessageCount((session.getMessageCount() == null ? 0 : session.getMessageCount()) + 1);
        session.setUpdateBy(username);
        sessionMapper.updateKbChatSession(session);
        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", session.getId());
        result.put("messageId", message.getId());
        result.put("answer", answer);
        result.put("references", savedRefs);
        result.put("hasReference", "1");
        result.put("allSpaces", true);
        result.put("primarySpaceName", primarySpace.getSpaceName());
        return result;
    }

    private List<KbSpace> listAskableSyncedSpaces(Long userId) {
        List<KbSpace> spaces = new ArrayList<>();
        for (Long spaceId : permissionService.getUserAskableSpaceIds(userId)) {
            KbSpace space = spaceMapper.selectKbSpaceById(spaceId);
            if (space == null || !"success".equals(space.getSyncStatus()) || StringUtils.isEmpty(space.getDifyDatasetId())) {
                continue;
            }
            Long publishedCount = portalMapper.countPublishedBySpaceId(spaceId);
            if (publishedCount == null || publishedCount == 0) {
                continue;
            }
            if (documentPermissionService.getUserAskableDocumentIds(userId, spaceId).isEmpty()) {
                continue;
            }
            spaces.add(space);
        }
        return spaces;
    }

    private boolean isRetrievalAllowed(Long userId, RetrievalCandidate candidate) {
        String difyDocId = candidate.chunk.get("documentId") != null ? candidate.chunk.get("documentId").toString() : null;
        KbDocument localDoc = findLocalDocument(candidate.space.getId(), difyDocId,
            String.valueOf(candidate.chunk.get("documentName")));
        if (localDoc != null) {
            return documentPermissionService.canAsk(userId, localDoc.getId());
        }
        return permissionService.canView(userId, candidate.space.getId());
    }

    private String buildAugmentedQuestion(String question, List<RetrievalCandidate> topHits) {
        StringBuilder context = new StringBuilder("请仅根据以下知识库资料回答，并尽量标明信息来源。\n\n");
        int index = 1;
        for (RetrievalCandidate hit : topHits) {
            context.append("[").append(index++).append("] ")
                .append(hit.space.getSpaceName()).append("：")
                .append(String.valueOf(hit.chunk.get("quoteContent"))).append("\n\n");
        }
        context.append("用户问题：").append(question);
        return context.toString();
    }

    private List<Map<String, Object>> saveRetrievalReferences(Long messageId, List<RetrievalCandidate> hits, Long userId) {
        List<Map<String, Object>> saved = new ArrayList<>();
        for (RetrievalCandidate hit : hits) {
            Map<String, Object> ref = new HashMap<>(hit.chunk);
            ref.put("spaceId", hit.space.getId());
            ref.put("spaceName", hit.space.getSpaceName());
            String difyDocId = ref.get("documentId") != null ? ref.get("documentId").toString() : null;
            KbDocument localDoc = findLocalDocument(hit.space.getId(), difyDocId, String.valueOf(ref.get("documentName")));
            if (localDoc != null && !documentPermissionService.canAsk(userId, localDoc.getId())) {
                continue;
            }
            if (localDoc == null && !permissionService.canView(userId, hit.space.getId())) {
                continue;
            }
            KbChatReference entity = new KbChatReference();
            entity.setMessageId(messageId);
            entity.setSpaceId(hit.space.getId());
            if (localDoc != null) {
                entity.setDocumentId(localDoc.getId());
                entity.setDocumentName(localDoc.getDocName());
            } else {
                entity.setDocumentName(String.valueOf(ref.get("documentName")));
            }
            entity.setQuoteContent(String.valueOf(ref.get("quoteContent")));
            if (ref.get("score") != null) {
                entity.setScore(new BigDecimal(ref.get("score").toString()));
            }
            entity.setDifySegmentId(ref.get("difySegmentId") != null ? ref.get("difySegmentId").toString() : null);
            referenceMapper.insertKbChatReference(entity);
            Map<String, Object> item = new HashMap<>(ref);
            item.put("referenceId", entity.getId());
            item.put("documentId", entity.getDocumentId());
            item.put("documentName", entity.getDocumentName());
            if (localDoc != null) {
                boolean canView = documentPermissionService.canView(userId, localDoc.getId());
                item.put("canView", canView);
                item.put("fileUrl", canView && documentPermissionService.canDownload(userId, localDoc.getId())
                    ? fileStorageService.getAccessUrl(localDoc.getFileUrl()) : null);
                item.put("publishStatus", localDoc.getPublishStatus());
                if ("disabled".equals(localDoc.getPublishStatus()) || "expired".equals(localDoc.getPublishStatus())) {
                    item.put("statusWarning", "该文档已停用或过期");
                }
            } else {
                item.put("canView", true);
            }
            saved.add(item);
        }
        return saved;
    }

    private static final class RetrievalCandidate {
        private final KbSpace space;
        private final Map<String, Object> chunk;
        private final double score;

        private RetrievalCandidate(KbSpace space, Map<String, Object> chunk) {
            this.space = space;
            this.chunk = chunk;
            Object rawScore = chunk.get("score");
            this.score = rawScore instanceof Number ? ((Number) rawScore).doubleValue() : 0D;
        }
    }
}
