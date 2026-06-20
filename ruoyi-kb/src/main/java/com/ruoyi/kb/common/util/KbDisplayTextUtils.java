package com.ruoyi.kb.common.util;

import java.util.regex.Pattern;
import com.ruoyi.common.utils.StringUtils;

public final class KbDisplayTextUtils {

    private static final Pattern FILE_EXT = Pattern.compile("\\.(docx?|pdf|pptx?|xlsx?|txt|md|html?)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern DECOR_SYMBOLS = Pattern.compile("[\u300a\u300b\u300c\u300d\u300e\u300f\u3010\u3011\\[\\]<>{}|~`^]");
    private static final Pattern MULTI_SPACE = Pattern.compile("\\s+");
    private static final Pattern EDGE_PUNCT = Pattern.compile("^[\s\u003a\uff1a\u002c\uff0c\u003b\uff1b\u002e\u00b7]+|[\s\u003a\uff1a\u002c\uff0c\u003b\uff1b\u002e\u00b7]+$");

    private KbDisplayTextUtils() {
    }

    public static String cleanQuestion(String text) {
        if (StringUtils.isEmpty(text)) {
            return "";
        }
        String value = text.trim();
        value = DECOR_SYMBOLS.matcher(value).replaceAll("");
        value = value.replace('*', ' ').replace('#', ' ').replace('`', ' ');
        value = FILE_EXT.matcher(value).replaceAll("");
        value = MULTI_SPACE.matcher(value).replaceAll(" ").trim();
        return EDGE_PUNCT.matcher(value).replaceAll("").trim();
    }

    public static String cleanAnswer(String text) {
        if (StringUtils.isEmpty(text)) {
            return "";
        }
        String value = text.replace("\r\n", "\n").replace('\r', '\n');
        value = value.replaceAll("(?m)^#{1,6}\\s+", "");
        value = value.replaceAll("\\*\\*(.*?)\\*\\*", "$1");
        value = value.replaceAll("__(.*?)__", "$1");
        value = value.replaceAll("\\*(.*?)\\*", "$1");
        value = value.replaceAll("`([^`]+)`", "$1");
        value = value.replaceAll("\\[([^\\]]+)\\]\\([^\\)]+\\)", "$1");
        value = value.replaceAll("(?m)^[\\-*+]\\s+", "");
        value = value.replaceAll("(?m)^\\d+\\.\\s+", "");
        value = value.replaceAll("(?m)^[-*_]{3,}\\s*$", "");
        value = value.replaceAll("(?m)^>\\s?", "");
        value = DECOR_SYMBOLS.matcher(value).replaceAll("");
        value = value.replaceAll("\n{3,}", "\n\n");
        return value.trim();
    }

    public static String stripDocExtension(String docName) {
        if (StringUtils.isEmpty(docName)) {
            return "";
        }
        return FILE_EXT.matcher(docName.trim()).replaceAll("").trim();
    }

    public static String feedbackTypeLabel(String feedbackType) {
        if (StringUtils.isEmpty(feedbackType)) {
            return "用户反馈";
        }
        switch (feedbackType) {
            case "useful":
                return "有帮助";
            case "not-solved":
                return "没解决";
            case "wrong":
                return "不准确";
            case "outdated":
                return "资料过期";
            case "suggest":
                return "建议补充";
            default:
                return feedbackType;
        }
    }

    public static String issueTitleFromFeedback(String feedbackType) {
        return "AI 问答反馈：" + feedbackTypeLabel(feedbackType);
    }

    public static String displayIssueContent(String content) {
        if (StringUtils.isEmpty(content)) {
            return "";
        }
        String trimmed = content.trim();
        if (trimmed.startsWith("keyword=")) {
            return "搜索关键词：" + trimmed.substring("keyword=".length()).trim();
        }
        if (trimmed.startsWith("question=")) {
            return "问题：" + trimmed.substring("question=".length()).trim();
        }
        if (trimmed.startsWith("query=")) {
            return "搜索关键词：" + trimmed.substring("query=".length()).trim();
        }
        return trimmed;
    }

    public static String issueSourceLabel(String sourceType) {
        if (StringUtils.isEmpty(sourceType)) {
            return "其他来源";
        }
        switch (sourceType) {
            case "feedback":
            case "chat":
                return "AI 问答反馈";
            case "search_no_result":
            case "search":
                return "搜索无结果";
            case "document":
                return "文档反馈";
            case "user_submit":
            case "manual":
                return "用户提交";
            case "admin_create":
                return "管理员录入";
            case "expire":
                return "资料过期";
            default:
                return sourceType;
        }
    }

    public static String priorityLabel(String priority) {
        if (StringUtils.isEmpty(priority)) {
            return "普通";
        }
        switch (priority) {
            case "high":
                return "高";
            case "medium":
                return "中";
            case "low":
                return "低";
            case "normal":
                return "普通";
            default:
                return priority;
        }
    }
}
