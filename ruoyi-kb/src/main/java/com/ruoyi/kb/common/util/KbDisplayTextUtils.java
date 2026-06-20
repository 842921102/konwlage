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
}
