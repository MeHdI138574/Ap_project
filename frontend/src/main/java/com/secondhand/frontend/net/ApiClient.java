package com.secondhand.frontend.net;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.secondhand.frontend.ApiConfig;
import com.secondhand.frontend.session.SessionManager;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * کلاس مسئول ارتباط واقعی Frontend (کلاینت) با Backend (سرور) از طریق درخواست‌های
 * HTTP/REST. طبق راهنمای پروژه، Frontend هرگز نباید مستقیماً به روش ذخیره‌سازی متصل
 * شود؛ تمام عملیات از همین کلاس و از طریق APIهای Backend انجام می‌شود.
 * اگر کاربر وارد شده باشد (SessionManager.isLoggedIn)، توکن JWT به صورت خودکار در
 * هدر Authorization قرار می‌گیرد.
 */
public final class ApiClient {

    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private ApiClient() {
    }

    public static <T> T get(String path, Class<T> type) {
        return send("GET", path, null, type);
    }

    public static <T> List<T> getList(String path, Class<T> elementType) {
        return sendList("GET", path, null, elementType);
    }

    public static <T> T post(String path, Object body, Class<T> type) {
        return send("POST", path, body, type);
    }

    public static void post(String path, Object body) {
        send("POST", path, body, Void.class);
    }

    public static <T> T put(String path, Object body, Class<T> type) {
        return send("PUT", path, body, type);
    }

    public static void put(String path, Object body) {
        send("PUT", path, body, Void.class);
    }

    public static void put(String path) {
        send("PUT", path, null, Void.class);
    }

    public static void delete(String path) {
        send("DELETE", path, null, Void.class);
    }

    // ------------------------------------------------------------

    private static <T> T send(String method, String path, Object body, Class<T> type) {
        try {
            HttpRequest.Builder builder = baseRequest(path);
            HttpRequest.BodyPublisher publisher = body == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body), StandardCharsets.UTF_8);
            builder.method(method, publisher);

            HttpResponse<String> response = HTTP.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return handleResponse(response, type);
        } catch (IOException | InterruptedException e) {
            throw new ApiException("امکان برقراری ارتباط با سرور وجود ندارد. Backend را اجرا کرده‌اید؟", 0);
        }
    }

    private static <T> List<T> sendList(String method, String path, Object body, Class<T> elementType) {
        try {
            HttpRequest.Builder builder = baseRequest(path);
            HttpRequest.BodyPublisher publisher = body == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body), StandardCharsets.UTF_8);
            builder.method(method, publisher);

            HttpResponse<String> response = HTTP.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            checkStatus(response);
            if (response.body() == null || response.body().isBlank()) {
                return List.of();
            }
            JavaType listType = MAPPER.getTypeFactory().constructCollectionType(List.class, elementType);
            return MAPPER.readValue(response.body(), listType);
        } catch (IOException | InterruptedException e) {
            throw new ApiException("امکان برقراری ارتباط با سرور وجود ندارد. Backend را اجرا کرده‌اید؟", 0);
        }
    }

    private static HttpRequest.Builder baseRequest(String path) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(ApiConfig.BASE_URL + path))
                .header("Content-Type", "application/json; charset=utf-8")
                .header("Accept", "application/json");
        if (SessionManager.getInstance().isLoggedIn()) {
            builder.header("Authorization", "Bearer " + SessionManager.getInstance().getToken());
        }
        return builder;
    }

    @SuppressWarnings("unchecked")
    private static <T> T handleResponse(HttpResponse<String> response, Class<T> type) throws IOException {
        checkStatus(response);
        if (type == Void.class || response.body() == null || response.body().isBlank()) {
            return null;
        }
        return MAPPER.readValue(response.body(), type);
    }

    private static void checkStatus(HttpResponse<String> response) throws IOException {
        int status = response.statusCode();
        if (status >= 200 && status < 300) {
            return;
        }
        String message = "خطای ناشناخته از سرور (" + status + ")";
        try {
            if (response.body() != null && !response.body().isBlank()) {
                Map<?, ?> errorBody = MAPPER.readValue(response.body(), Map.class);
                Object msg = errorBody.get("message");
                if (msg != null) {
                    message = msg.toString();
                }
            }
        } catch (Exception ignored) {
            // اگر بدنه پاسخ JSON معتبر نبود، از پیام پیش‌فرض بالا استفاده می‌کنیم
        }
        throw new ApiException(message, status);
    }
}
