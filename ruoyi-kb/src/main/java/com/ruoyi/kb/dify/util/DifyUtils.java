package com.ruoyi.kb.dify.util;

import com.ruoyi.common.utils.StringUtils;

public final class DifyUtils {
    private DifyUtils() {}

    public static String maskApiKey(String apiKey) {
        if (StringUtils.isEmpty(apiKey)) {
            return "";
        }
        if (apiKey.length() <= 8) {
            return "****";
        }
        return apiKey.substring(0, 4) + "****" + apiKey.substring(apiKey.length() - 4);
    }

    public static String summarize(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        String normalized = text.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= maxLen) {
            return normalized;
        }
        return normalized.substring(0, maxLen) + "...";
    }

    public static String normalizeBaseUrl(String baseUrl) {
        if (StringUtils.isEmpty(baseUrl)) {
            return "";
        }
        String url = baseUrl.trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        if (!url.endsWith("/v1")) {
            url = url + "/v1";
        }
        return url;
    }
}
