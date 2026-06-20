package com.ruoyi.kb.dify.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.utils.StringUtils;

public final class DifyErrorMessages {
    private DifyErrorMessages() {}

    public static String fromHttpStatus(int code, String path) {
        return fromHttpStatus(code, path, null);
    }

    public static String fromHttpStatus(int code, String path, String responseBody) {
        String detail = extractMessage(responseBody);
        switch (code) {
            case 401:
                return path != null && path.contains("datasets")
                    ? "\u77e5\u8bc6\u5e93 Service API Key \u65e0\u6548\uff08401\uff09\uff0c\u8bf7\u68c0\u67e5\u5bc6\u94a5\u662f\u5426\u6b63\u786e"
                    : "Chat \u5e94\u7528 API Key \u65e0\u6548\uff08401\uff09\uff0c\u8bf7\u68c0\u67e5\u5bc6\u94a5\u662f\u5426\u6b63\u786e";
            case 403:
                return "\u6743\u9650\u4e0d\u8db3\uff08403\uff09\uff0c\u8bf7\u68c0\u67e5\u662f\u5426\u4f7f\u7528\u4e86\u6b63\u786e\u7684 Service API Key\uff08\u77e5\u8bc6\u5e93\u540c\u6b65\u9700 Dataset Service Key\uff09";
            case 404:
                return "AI \u670d\u52a1\u5730\u5740\u9519\u8bef\uff08404\uff09\uff0c\u8bf7\u68c0\u67e5\u5730\u5740\u3001\u7aef\u53e3\u662f\u5426\u6b63\u786e\uff0c\u53ef\u586b http://dify-api:5001 \u6216\u5e26 /v1 \u7684\u5730\u5740";
            default:
                if (StringUtils.isNotEmpty(detail)) {
                    return "AI \u5f15\u64ce\u8bf7\u6c42\u5931\u8d25\uff08" + code + "\uff09\uff1a" + detail;
                }
                return "AI \u5f15\u64ce\u8bf7\u6c42\u5931\u8d25\uff08" + code + "\uff09";
        }
    }

    private static String extractMessage(String responseBody) {
        if (StringUtils.isEmpty(responseBody)) {
            return null;
        }
        try {
            JSONObject json = JSON.parseObject(responseBody);
            if (json == null) {
                return StringUtils.substring(responseBody, 0, 200);
            }
            String message = json.getString("message");
            if (StringUtils.isNotEmpty(message)) {
                return message;
            }
            String code = json.getString("code");
            if (StringUtils.isNotEmpty(code)) {
                return code;
            }
        } catch (Exception ignored) {
            return StringUtils.substring(responseBody, 0, 200);
        }
        return null;
    }

    public static String fromException(Throwable e) {
        if (e == null) {
            return "AI \u5f15\u64ce\u8fde\u63a5\u5931\u8d25";
        }
        String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
        String lower = msg.toLowerCase();
        if (lower.contains("connection refused")) {
            return "\u5730\u5740\u4e0d\u53ef\u8bbf\u95ee\uff08Connection refused\uff09\uff0c\u8bf7\u786e\u8ba4 Dify \u5df2\u542f\u52a8\u4e14\u672c\u7cfb\u7edf\u540e\u7aef\u4e0e Dify \u5728\u540c\u4e00\u5185\u7f51\u6216 Docker \u7f51\u7edc";
        }
        if (lower.contains("timed out") || lower.contains("timeout")) {
            return "\u8fde\u63a5\u8d85\u65f6\uff0c\u8bf7\u68c0\u67e5 Dify \u662f\u5426\u542f\u52a8\u3001\u7aef\u53e3\u662f\u5426\u5f00\u653e\u3001Docker \u7f51\u7edc\u662f\u5426\u4e92\u901a";
        }
        if (lower.contains("unknownhost") || lower.contains("unknown host")) {
            return "AI \u670d\u52a1\u5730\u5740\u65e0\u6cd5\u89e3\u6790\uff0c\u8bf7\u68c0\u67e5\u4e3b\u673a\u540d\u6216 Docker \u670d\u52a1\u540d\u662f\u5426\u6b63\u786e";
        }
        return msg;
    }
}
