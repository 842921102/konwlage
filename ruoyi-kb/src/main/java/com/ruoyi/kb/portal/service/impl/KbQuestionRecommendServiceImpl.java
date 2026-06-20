package com.ruoyi.kb.portal.service.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.kb.common.util.KbDisplayTextUtils;
import com.ruoyi.kb.permission.service.KbSpacePermissionService;
import com.ruoyi.kb.portal.mapper.KbPortalMapper;
import com.ruoyi.kb.portal.service.IKbQuestionRecommendService;

@Service
public class KbQuestionRecommendServiceImpl implements IKbQuestionRecommendService {

    private static final int DEFAULT_LIMIT = 8;
    private static final String LABEL_FAQ = "\u5b98\u65b9 FAQ";
    private static final String LABEL_HOT = "\u70ed\u95e8\u63d0\u95ee";
    private static final String LABEL_PERSONAL = "\u60a8\u66fe\u63d0\u95ee";
    private static final String LABEL_QUALITY = "\u597d\u8bc4\u95ee\u7b54";
    private static final String LABEL_DOCUMENT = "\u70ed\u95e8\u6587\u6863";
    private static final String LABEL_DEFAULT = "\u7cfb\u7edf\u63a8\u8350";

    @Autowired
    private KbPortalMapper portalMapper;
    @Autowired
    private KbSpacePermissionService permissionService;

    @Override
    public List<Map<String, Object>> recommend(Long userId, int limit) {
        int target = limit > 0 ? limit : DEFAULT_LIMIT;
        List<Long> spaceIds = permissionService.getUserAskableSpaceIds(userId);
        if (spaceIds == null || spaceIds.isEmpty()) {
            return fallbackDefaults(target);
        }

        Map<String, ScoredQuestion> pool = new LinkedHashMap<>();

        for (Map<String, Object> row : portalMapper.selectFaqSuggestionsBySpaces(spaceIds, 20)) {
            String question = text(row.get("question"));
            if (StringUtils.isEmpty(question)) {
                continue;
            }
            int sortOrder = toInt(row.get("sortOrder"), 999);
            merge(pool, question, 980 - Math.min(sortOrder, 900), "faq", LABEL_FAQ,
                row.get("spaceId"), row.get("spaceName"), row.get("faqId"), null);
        }

        for (Map<String, Object> row : portalMapper.selectHotQuestionsBySpaces(spaceIds, 25)) {
            String question = text(row.get("question"));
            if (StringUtils.isEmpty(question)) {
                continue;
            }
            int askCount = toInt(row.get("askCount"), 1);
            long score = 420L + Math.min(askCount, 20) * 12L + recencyBonus(row.get("lastAskTime"));
            merge(pool, question, score, "hot", LABEL_HOT,
                row.get("spaceId"), row.get("spaceName"), null, askCount);
        }

        if (userId != null) {
            for (Map<String, Object> row : portalMapper.selectUserRecentQuestions(userId, spaceIds, 10)) {
                String question = text(row.get("question"));
                if (StringUtils.isEmpty(question)) {
                    continue;
                }
                long score = 640L + recencyBonus(row.get("lastAskTime"));
                merge(pool, question, score, "personal", LABEL_PERSONAL,
                    row.get("spaceId"), row.get("spaceName"), null, null);
            }
        }

        for (Map<String, Object> row : portalMapper.selectUsefulQuestionsBySpaces(spaceIds, 12)) {
            String question = text(row.get("question"));
            if (StringUtils.isEmpty(question)) {
                continue;
            }
            int usefulCount = toInt(row.get("usefulCount"), 1);
            long score = 520L + Math.min(usefulCount, 10) * 18L;
            merge(pool, question, score, "quality", LABEL_QUALITY,
                row.get("spaceId"), row.get("spaceName"), null, usefulCount);
        }

        for (Map<String, Object> row : portalMapper.selectHotDocumentQuestions(spaceIds, 6)) {
            String docName = KbDisplayTextUtils.stripDocExtension(text(row.get("docName")));
            if (StringUtils.isEmpty(docName)) {
                continue;
            }
            String question = "\u8bf7\u4ecb\u7ecd " + docName + " \u7684\u6838\u5fc3\u5185\u5bb9";
            int refCount = toInt(row.get("refCount"), 1);
            long score = 280L + Math.min(refCount, 15) * 8L;
            merge(pool, question, score, "document", LABEL_DOCUMENT,
                row.get("spaceId"), row.get("spaceName"), null, refCount);
        }

        List<Map<String, Object>> result = pool.values().stream()
            .sorted(Comparator.comparingLong(ScoredQuestion::getScore).reversed())
            .limit(target)
            .map(ScoredQuestion::toMap)
            .toList();

        if (result.isEmpty()) {
            return fallbackDefaults(target);
        }
        return result;
    }

    private void merge(Map<String, ScoredQuestion> pool, String question, long score, String sourceType,
            String sourceLabel, Object spaceId, Object spaceName, Object faqId, Integer countMetric) {
        String cleaned = KbDisplayTextUtils.cleanQuestion(question);
        if (StringUtils.isEmpty(cleaned)) {
            return;
        }
        String key = normalizeKey(cleaned);
        ScoredQuestion existing = pool.get(key);
        if (existing == null) {
            pool.put(key, new ScoredQuestion(cleaned, score, sourceType, sourceLabel, spaceId, spaceName, faqId, countMetric));
            return;
        }
        if (score > existing.score) {
            existing.score = score;
            existing.sourceType = sourceType;
            existing.sourceLabel = sourceLabel;
            existing.spaceId = spaceId;
            existing.spaceName = spaceName;
            existing.faqId = faqId;
        }
        if (countMetric != null && (existing.countMetric == null || countMetric > existing.countMetric)) {
            existing.countMetric = countMetric;
        }
    }

    private long recencyBonus(Object lastTime) {
        if (!(lastTime instanceof Date date)) {
            return 0L;
        }
        LocalDateTime time = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        long days = ChronoUnit.DAYS.between(time, LocalDateTime.now());
        if (days <= 7) {
            return 80L;
        }
        if (days <= 30) {
            return 45L;
        }
        if (days <= 90) {
            return 15L;
        }
        return 0L;
    }

    private String normalizeKey(String question) {
        return question.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private String text(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    private int toInt(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private List<Map<String, Object>> fallbackDefaults(int limit) {
        String[] defaults = {
            "\u65b0\u5458\u5de5\u5165\u804c\u6d41\u7a0b\u9700\u8981\u51c6\u5907\u54ea\u4e9b\u8d44\u6599\uff1f",
            "\u8bf7\u603b\u7ed3\u516c\u53f8\u62a5\u9500\u5236\u5ea6\u4e2d\u7684\u5173\u952e\u8981\u6c42",
            "\u67e5\u8be2\u4ea7\u54c1\u8d44\u6599\u5e93\u4e2d\u5173\u4e8e\u5b89\u88c5\u8bf4\u660e\u7684\u5185\u5bb9",
            "\u6700\u8fd1\u66f4\u65b0\u4e86\u54ea\u4e9b\u77e5\u8bc6\u6587\u6863\uff1f"
        };
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < defaults.length && i < limit; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("question", KbDisplayTextUtils.cleanQuestion(defaults[i]));
            item.put("sourceType", "default");
            item.put("sourceLabel", LABEL_DEFAULT);
            list.add(item);
        }
        return list;
    }

    private static final class ScoredQuestion {
        private final String question;
        private long score;
        private String sourceType;
        private String sourceLabel;
        private Object spaceId;
        private Object spaceName;
        private Object faqId;
        private Integer countMetric;

        private ScoredQuestion(String question, long score, String sourceType, String sourceLabel,
                Object spaceId, Object spaceName, Object faqId, Integer countMetric) {
            this.question = question;
            this.score = score;
            this.sourceType = sourceType;
            this.sourceLabel = sourceLabel;
            this.spaceId = spaceId;
            this.spaceName = spaceName;
            this.faqId = faqId;
            this.countMetric = countMetric;
        }

        private long getScore() {
            return score;
        }

        private Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("question", question);
            map.put("sourceType", sourceType);
            map.put("sourceLabel", sourceLabel);
            if (spaceId != null) {
                map.put("spaceId", spaceId);
            }
            if (spaceName != null) {
                map.put("spaceName", spaceName);
            }
            if (faqId != null) {
                map.put("faqId", faqId);
            }
            if (countMetric != null) {
                if ("hot".equals(sourceType)) {
                    map.put("askCount", countMetric);
                } else if ("quality".equals(sourceType)) {
                    map.put("usefulCount", countMetric);
                } else if ("document".equals(sourceType)) {
                    map.put("refCount", countMetric);
                }
            }
            return map;
        }
    }
}
