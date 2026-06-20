package com.ruoyi.kb.analysis.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;
import com.ruoyi.kb.portal.mapper.KbPortalMapper;

@Service
public class KbAnalysisService {
    @Autowired
    private KbPortalMapper portalMapper;
    @Autowired
    private KbSpacePermissionService permissionService;

    public Map<String, Object> getOverview(Long userId) {
        AnalysisScope scope = resolveScope(userId);
        Map<String, Object> data = new HashMap<>();
        long docTotal = countDocuments(scope);
        long published = countPublishedDocuments(scope);
        long questionTotal = countChatMessages(scope);
        long todayQuestions = countTodayChatMessages(scope);
        long pendingIssues = countIssuesByStatus(scope, userId, "pending");
        long resolvedIssues = countIssuesByStatus(scope, userId, "resolved");
        long hitCount = countHitKnowledgeMessages(scope);
        long usefulCount = countFeedbackUseful(scope);
        long feedbackTotal = countFeedbackTotal(scope);

        data.put("scoped", !scope.fullAccess);
        data.put("documentCount", docTotal);
        data.put("publishedDocumentCount", published);
        data.put("spaceCount", countSpaces(scope));
        data.put("questionCount", questionTotal);
        data.put("todayQuestionCount", todayQuestions);
        data.put("pendingIssueCount", pendingIssues);
        data.put("resolvedIssueCount", resolvedIssues);
        data.put("satisfactionRate", feedbackTotal > 0 ? Math.round(usefulCount * 1000.0 / feedbackTotal) / 10.0 : 0);
        data.put("knowledgeHitRate", questionTotal > 0 ? Math.round(hitCount * 1000.0 / questionTotal) / 10.0 : 0);
        data.put("hotQuestions", getHotQuestions(userId, 10));
        data.put("hotDocuments", getHotDocuments(userId, 10));
        data.put("knowledgeGaps", getKnowledgeGaps(userId, 10));
        data.put("usageStats", getSpaceUsage(userId, 10));
        return data;
    }

    public Map<String, Object> getBasicStats(Long userId) {
        AnalysisScope scope = resolveScope(userId);
        Map<String, Object> stats = new HashMap<>();
        stats.put("documentCount", countDocuments(scope));
        stats.put("spaceCount", countSpaces(scope));
        stats.put("questionCount", countChatMessages(scope));
        stats.put("pendingIssueCount", countIssuesByStatus(scope, userId, "pending"));
        stats.put("hotQuestions", getHotQuestions(userId, 10));
        stats.put("hotDocuments", getHotDocuments(userId, 10));
        stats.put("scoped", !scope.fullAccess);
        return stats;
    }

    public List<Map<String, Object>> getHotQuestions(Long userId, int limit) {
        AnalysisScope scope = resolveScope(userId);
        if (scope.fullAccess) {
            return portalMapper.selectHotQuestions(limit);
        }
        if (scope.spaceIds.isEmpty()) {
            return new ArrayList<>();
        }
        return portalMapper.selectHotQuestionsBySpaces(scope.spaceIds, limit);
    }

    public List<Map<String, Object>> getKnowledgeGaps(Long userId, int limit) {
        AnalysisScope scope = resolveScope(userId);
        if (scope.fullAccess) {
            return portalMapper.selectKnowledgeGaps(limit);
        }
        if (scope.spaceIds.isEmpty()) {
            return portalMapper.selectKnowledgeGapsBySpaces(new ArrayList<>(), userId, limit);
        }
        return portalMapper.selectKnowledgeGapsBySpaces(scope.spaceIds, userId, limit);
    }

    public List<Map<String, Object>> getHotDocuments(Long userId, int limit) {
        AnalysisScope scope = resolveScope(userId);
        if (scope.fullAccess) {
            return portalMapper.selectHotDocuments(limit);
        }
        if (scope.spaceIds.isEmpty()) {
            return new ArrayList<>();
        }
        return portalMapper.selectHotDocumentQuestions(scope.spaceIds, limit);
    }

    public List<Map<String, Object>> getSpaceUsage(Long userId, int limit) {
        AnalysisScope scope = resolveScope(userId);
        if (scope.fullAccess) {
            return portalMapper.selectSpaceUsage(limit);
        }
        if (scope.spaceIds.isEmpty()) {
            return new ArrayList<>();
        }
        return portalMapper.selectSpaceUsageBySpaces(scope.spaceIds, limit);
    }

    private AnalysisScope resolveScope(Long userId) {
        if (permissionService.isEnterpriseAdmin(userId) || permissionService.isKbLibraryAdmin(userId)) {
            return AnalysisScope.full();
        }
        return AnalysisScope.scoped(permissionService.getUserAccessibleSpaceIds(userId));
    }

    private long countDocuments(AnalysisScope scope) {
        if (scope.fullAccess) {
            return safeLong(portalMapper.countDocuments());
        }
        return safeLong(portalMapper.countDocumentsBySpaces(scope.spaceIds));
    }

    private long countPublishedDocuments(AnalysisScope scope) {
        if (scope.fullAccess) {
            return safeLong(portalMapper.countPublishedDocuments());
        }
        return safeLong(portalMapper.countPublishedDocumentsBySpaces(scope.spaceIds));
    }

    private long countSpaces(AnalysisScope scope) {
        if (scope.fullAccess) {
            return safeLong(portalMapper.countSpaces());
        }
        return scope.spaceIds.size();
    }

    private long countChatMessages(AnalysisScope scope) {
        if (scope.fullAccess) {
            return safeLong(portalMapper.countChatMessages());
        }
        return safeLong(portalMapper.countChatMessagesBySpaces(scope.spaceIds));
    }

    private long countTodayChatMessages(AnalysisScope scope) {
        if (scope.fullAccess) {
            return safeLong(portalMapper.countTodayChatMessages());
        }
        return safeLong(portalMapper.countTodayChatMessagesBySpaces(scope.spaceIds));
    }

    private long countIssuesByStatus(AnalysisScope scope, Long userId, String status) {
        if (scope.fullAccess) {
            return safeLong(portalMapper.countIssuesByStatus(status));
        }
        return safeLong(portalMapper.countIssuesByStatusAndSpaces(status, scope.spaceIds, userId));
    }

    private long countHitKnowledgeMessages(AnalysisScope scope) {
        if (scope.fullAccess) {
            return safeLong(portalMapper.countHitKnowledgeMessages());
        }
        return safeLong(portalMapper.countHitKnowledgeMessagesBySpaces(scope.spaceIds));
    }

    private long countFeedbackUseful(AnalysisScope scope) {
        if (scope.fullAccess) {
            return safeLong(portalMapper.countFeedbackUseful());
        }
        return safeLong(portalMapper.countFeedbackUsefulBySpaces(scope.spaceIds));
    }

    private long countFeedbackTotal(AnalysisScope scope) {
        if (scope.fullAccess) {
            return safeLong(portalMapper.countFeedbackTotal());
        }
        return safeLong(portalMapper.countFeedbackTotalBySpaces(scope.spaceIds));
    }

    private long safeLong(Long value) {
        return value != null ? value : 0L;
    }

    private static final class AnalysisScope {
        private final boolean fullAccess;
        private final List<Long> spaceIds;

        private AnalysisScope(boolean fullAccess, List<Long> spaceIds) {
            this.fullAccess = fullAccess;
            this.spaceIds = spaceIds;
        }

        static AnalysisScope full() {
            return new AnalysisScope(true, null);
        }

        static AnalysisScope scoped(List<Long> spaceIds) {
            return new AnalysisScope(false, spaceIds != null ? spaceIds : new ArrayList<>());
        }
    }
}
