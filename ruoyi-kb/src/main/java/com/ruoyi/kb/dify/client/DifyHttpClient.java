package com.ruoyi.kb.dify.client;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.kb.dify.exception.DifyException;
import com.ruoyi.kb.dify.util.DifyErrorMessages;
import com.ruoyi.kb.dify.util.DifyUtils;

@Component
public class DifyHttpClient {
    private static final Logger log = LoggerFactory.getLogger(DifyHttpClient.class);
    private static final int TIMEOUT = 60000;
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofMillis(TIMEOUT))
        .build();

    public JSONObject get(String baseUrl, String apiKey, String path) {
        return request(baseUrl, apiKey, "GET", path, null, null);
    }

    public JSONObject postJson(String baseUrl, String apiKey, String path, JSONObject body) {
        return request(baseUrl, apiKey, "POST", path, body == null ? null : body.toJSONString(), "application/json");
    }

    public void requestDelete(String baseUrl, String apiKey, String path) {
        request(baseUrl, apiKey, "DELETE", path, null, null);
    }

    public JSONObject patchJson(String baseUrl, String apiKey, String path, JSONObject body) {
        return request(baseUrl, apiKey, "PATCH", path, body == null ? null : body.toJSONString(), "application/json");
    }

    public JSONObject uploadFile(String baseUrl, String apiKey, String path, File file, Map<String, String> formFields) {
        HttpURLConnection conn = null;
        String boundary = "----DifyBoundary" + System.currentTimeMillis();
        try {
            URL url = new URL(DifyUtils.normalizeBaseUrl(baseUrl) + path);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(TIMEOUT);
            conn.setReadTimeout(TIMEOUT);
            conn.setDoOutput(true);
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
            try (OutputStream out = conn.getOutputStream()) {
                if (formFields != null) {
                    for (Map.Entry<String, String> entry : formFields.entrySet()) {
                        writeFormField(out, boundary, entry.getKey(), entry.getValue());
                    }
                }
                String encodedName = URLEncoder.encode(file.getName(), StandardCharsets.UTF_8).replace("+", "%20");
                writeUtf8(out, "--" + boundary + "\r\n");
                writeUtf8(out, "Content-Disposition: form-data; name=\"file\"; filename=\"" + file.getName()
                    + "\"; filename*=UTF-8''" + encodedName + "\r\n");
                writeUtf8(out, "Content-Type: application/octet-stream\r\n\r\n");
                Files.copy(file.toPath(), out);
                writeUtf8(out, "\r\n--" + boundary + "--\r\n");
            }
            return parseHttpUrlConnectionResponse(conn, "POST", path);
        } catch (DifyException e) {
            throw e;
        } catch (Exception e) {
            throw new DifyException(DifyErrorMessages.fromException(e), e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private JSONObject request(String baseUrl, String apiKey, String method, String path, String body, String contentType) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(DifyUtils.normalizeBaseUrl(baseUrl) + path))
                .timeout(Duration.ofMillis(TIMEOUT))
                .header("Authorization", "Bearer " + apiKey);
            if (contentType != null) {
                builder.header("Content-Type", contentType);
            }
            applyHttpMethod(builder, method, body);
            HttpResponse<String> response = HTTP_CLIENT.send(builder.build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return parseResponseBody(method, path, response.statusCode(), response.body());
        } catch (DifyException e) {
            throw e;
        } catch (Exception e) {
            throw new DifyException(DifyErrorMessages.fromException(e), e);
        }
    }

    private static void applyHttpMethod(HttpRequest.Builder builder, String method, String body) {
        HttpRequest.BodyPublisher publisher = bodyPublisher(body);
        switch (method) {
            case "GET":
                builder.GET();
                break;
            case "DELETE":
                builder.DELETE();
                break;
            case "POST":
                builder.POST(publisher);
                break;
            case "PUT":
                builder.PUT(publisher);
                break;
            default:
                builder.method(method, publisher);
                break;
        }
    }

    private static HttpRequest.BodyPublisher bodyPublisher(String body) {
        if (body == null) {
            return HttpRequest.BodyPublishers.noBody();
        }
        return HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8);
    }

    private JSONObject parseHttpUrlConnectionResponse(HttpURLConnection conn, String method, String path) throws Exception {
        int code = conn.getResponseCode();
        InputStream stream = code >= 400 ? conn.getErrorStream() : conn.getInputStream();
        return parseResponseBody(method, path, code, readStream(stream));
    }

    private JSONObject parseResponseBody(String method, String path, int code, String responseBody) {
        if (code >= 400) {
            log.warn("Dify API error method={} path={} code={} body={}", method, path, code, DifyUtils.summarize(responseBody, 200));
            throw new DifyException(DifyErrorMessages.fromHttpStatus(code, path, responseBody));
        }
        if (responseBody == null || responseBody.isEmpty()) {
            return new JSONObject();
        }
        return JSON.parseObject(responseBody);
    }

    private static void writeFormField(OutputStream out, String boundary, String name, String value) throws Exception {
        writeUtf8(out, "--" + boundary + "\r\n");
        writeUtf8(out, "Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n");
        writeUtf8(out, value + "\r\n");
    }

    private static void writeUtf8(OutputStream out, String content) throws Exception {
        out.write(content.getBytes(StandardCharsets.UTF_8));
    }

    private static String readStream(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
