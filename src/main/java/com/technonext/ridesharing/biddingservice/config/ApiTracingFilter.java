package com.technonext.ridesharing.biddingservice.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;

/**
 * General-purpose API tracing filter for any Spring Boot application
 * Provides structured logging with trace correlation for observability tools
 */
@Component
@Log4j2
@RequiredArgsConstructor
public class ApiTracingFilter extends OncePerRequestFilter {

    private static final String TRACE_ID = "traceId";
    private static final String SPAN_ID = "spanId";
    private static final String REQUEST_ID = "requestId";

    private static final Set<String> EXCLUDED_PATHS = Set.of(
        "/swagger-ui", "/v3/api-docs", "/actuator", "/favicon.ico", "/webjars", "/static", "/css", "/js", "/images"
    );

    private static final Set<String> RESPONSE_FIELDS_TO_HIDE = Set.of(
        "data"  // Hide data field in responses but keep status, message, etc.
    );

    private static final Set<String> SENSITIVE_FIELDS = Set.of(
        "password", "token", "secret", "key", "authorization", "credential",
        "otp", "pin", "ssn", "credit_card", "cvv", "access_token", "refresh_token",
        "id_token", "client_secret", "api_key"
    );

    private final ObjectMapper objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return EXCLUDED_PATHS.stream().anyMatch(path::startsWith);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        // Generate IDs for tracing
        String traceId = getOrCreateId(requestWrapper, TRACE_ID);
        String spanId = generateShortId();
        String requestId = generateShortId();

        // Set ThreadContext for log correlation (works with any observability stack)
        ThreadContext.put(TRACE_ID, traceId);
        ThreadContext.put(SPAN_ID, spanId);
        ThreadContext.put(REQUEST_ID, requestId);

        try {
            // reuse your existing masking + filtering
            String maskedRequestBody = getRequestBody(requestWrapper);

            logApiStart(requestWrapper, traceId, spanId, maskedRequestBody);

            long startTime = System.currentTimeMillis();
            filterChain.doFilter(requestWrapper, responseWrapper);
            long duration = System.currentTimeMillis() - startTime;

            logApiEnd(requestWrapper, responseWrapper, traceId, spanId, duration);

        } finally {
            ThreadContext.clearAll();
            responseWrapper.copyBodyToResponse();
        }
    }


    private void logApiStart(ContentCachingRequestWrapper request,
                             String traceId,
                             String spanId,
                             String requestBody) {

        String params = getQueryParams(request);
        String safeBody = (requestBody == null || requestBody.isBlank())
                ? "[EMPTY]"
                : truncate(requestBody, 300);

        log.info("🚀 {} {}{} | trace={} span={} req={} | reqBody={}",
                request.getMethod(),
                request.getRequestURI(),
                params,
                traceId,
                spanId,
                ThreadContext.get(REQUEST_ID),
                safeBody
        );
    }



    private String getQueryParams(HttpServletRequest request) {
        String queryString = request.getQueryString();
        if (queryString == null || queryString.isEmpty()) {
            return "";
        }

        // Mask sensitive parameters
        String maskedQuery = queryString
            .replaceAll("(?i)(password|token|secret|key|otp|pin)=[^&]*", "$1=[HIDDEN]")
            .replaceAll("(?i)(phone|mobile)=([+]?\\d{7,})", "$1=****$2");

        return "?" + maskedQuery;
    }

    private void logApiEnd(ContentCachingRequestWrapper request,
                           ContentCachingResponseWrapper response,
                           String traceId, String spanId, long duration) {

        String requestBody = getRequestBody(request);
        String responseBody = getFilteredResponseBody(response);
        boolean isSuccess = response.getStatus() < 400;
        String icon = isSuccess ? "✅" : "❌";

        if (isSuccess) {
            log.info("{} {} {} | trace={} span={} req={} | {}ms | req={} | res={}",
                icon,
                request.getMethod(),
                request.getRequestURI(),
                traceId,
                spanId,
                    ThreadContext.get(REQUEST_ID),
                duration,
                requestBody.isEmpty() ? "[EMPTY]" : requestBody,
                responseBody.isEmpty() ? "[EMPTY]" : responseBody
            );
        } else {
            log.warn("{} {} {} | trace={} span={} req={} | {}ms | status={} | req={} | res={}",
                icon,
                request.getMethod(),
                request.getRequestURI(),
                traceId,
                spanId,
                    ThreadContext.get(REQUEST_ID),
                duration,
                response.getStatus(),
                requestBody.isEmpty() ? "[EMPTY]" : requestBody,
                responseBody
            );
        }
    }

    private String getRequestBody(ContentCachingRequestWrapper request) {
        String contentType = request.getContentType();

        // Skip binary content types
        if (contentType != null && (contentType.contains("multipart") ||
            contentType.contains("octet-stream") ||
            contentType.contains("image/") ||
            contentType.contains("video/") ||
            contentType.contains("audio/"))) {
            return "[BINARY-CONTENT]";
        }

        byte[] buf = request.getContentAsByteArray();
        if (buf.length == 0) return "";

        String body = new String(buf, StandardCharsets.UTF_8);

        try {
            JsonNode jsonNode = objectMapper.readTree(body);
            JsonNode masked = maskSensitiveFields(jsonNode);
            return objectMapper.writeValueAsString(masked);
        } catch (Exception e) {
            // Handle form data or other non-JSON content
            return maskNonJsonContent(body);
        }
    }

    private String getFilteredResponseBody(ContentCachingResponseWrapper response) {
        String contentType = response.getContentType();

        // Skip binary responses
        if (contentType != null && (contentType.contains("image/") ||
            contentType.contains("video/") ||
            contentType.contains("audio/") ||
            contentType.contains("application/pdf") ||
            contentType.contains("application/zip"))) {
            return "[BINARY-RESPONSE]";
        }

        byte[] buf = response.getContentAsByteArray();
        if (buf.length == 0) return "";

        String body = new String(buf, StandardCharsets.UTF_8);

        try {
            JsonNode jsonNode = objectMapper.readTree(body);
            JsonNode filtered = maskSensitiveFields(jsonNode);
            return objectMapper.writeValueAsString(filtered);
        } catch (Exception e) {
            return truncate(body, 300);
        }
    }

    private JsonNode maskSensitiveFields(JsonNode node) {
        if (node.isObject()) {
            var objectNode = objectMapper.createObjectNode();
            node.fieldNames().forEachRemaining(fieldName -> {
                if (isSensitiveField(fieldName)) {
                    objectNode.put(fieldName, maskFieldValue(fieldName, node.get(fieldName).asText()));
                } else {
                    objectNode.set(fieldName, maskSensitiveFields(node.get(fieldName)));
                }
            });
            return objectNode;
        } else if (node.isArray()) {
            var arrayNode = objectMapper.createArrayNode();
            node.elements().forEachRemaining(element ->
                arrayNode.add(maskSensitiveFields(element)));
            return arrayNode;
        }
        return node;
    }

    private boolean isSensitiveField(String fieldName) {
        String lowerFieldName = fieldName.toLowerCase();

        // Check exact matches for general sensitive fields
        if (SENSITIVE_FIELDS.contains(lowerFieldName)) {
            return true;
        }

        // Check response fields to hide
        if (RESPONSE_FIELDS_TO_HIDE.contains(lowerFieldName)) {
            return true;
        }

        // Check partial matches for common patterns
        return SENSITIVE_FIELDS.stream().anyMatch(lowerFieldName::contains) ||
            lowerFieldName.contains("phone") ||
            lowerFieldName.contains("mobile") ||
            lowerFieldName.contains("email") ||
            lowerFieldName.contains("card") ||
            lowerFieldName.contains("device");
    }

    private String maskFieldValue(String fieldName, String value) {
        if (value == null || value.isEmpty()) return value;

        String lowerFieldName = fieldName.toLowerCase();

        // Completely hide critical fields
        if (lowerFieldName.contains("password") ||
            lowerFieldName.contains("token") ||
            lowerFieldName.contains("secret") ||
            lowerFieldName.contains("key") ||
            lowerFieldName.contains("otp") ||
            lowerFieldName.contains("pin")) {
            return "[HIDDEN]";
        }

        // Partially mask others
        if (lowerFieldName.contains("phone") || lowerFieldName.contains("mobile")) {
            return maskIdentifier(value, 4);
        }

        if (lowerFieldName.contains("email")) {
            return maskEmail(value);
        }

        if (lowerFieldName.contains("card") || lowerFieldName.contains("account")) {
            return maskIdentifier(value, 4);
        }

        if (lowerFieldName.contains("device")) {
            return maskIdentifier(value, 6);
        }

        return "[MASKED]";
    }

    private String maskIdentifier(String value, int showLast) {
        if (value.length() <= showLast) return "[MASKED]";
        String lastChars = value.substring(value.length() - showLast);
        return "****" + lastChars;
    }

    private String maskEmail(String email) {
        if (!email.contains("@")) return "[MASKED]";
        String[] parts = email.split("@");
        String username = parts[0];
        String domain = parts[1];

        if (username.length() <= 2) return "[MASKED]@" + domain;
        return username.substring(0, 2) + "****@" + domain;
    }

    private String maskUserId(String userId) {
        if (userId.length() <= 8) return "[MASKED]";
        return userId.substring(0, 4) + "****";
    }

    private String maskNonJsonContent(String content) {
        // Mask common patterns in form data or other text content
        return content
            .replaceAll("(?i)(password|token|secret|key|otp|pin)=\\S+", "$1=[HIDDEN]")
            .replaceAll("(?i)(phone|mobile)=([+]?\\d{7,})", "$1=****$2")
            .replaceAll("(?i)(email)=([^@\\s]+@[^&\\s]+)", "$1=[MASKED]");
    }

    private String getOrCreateId(HttpServletRequest request, String headerName) {
        String value = request.getHeader(headerName);
        return (value != null && !value.isBlank()) ? value : UUID.randomUUID().toString();
    }

    private String generateShortId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private String truncate(String str, int maxLength) {
        if (str == null || str.length() <= maxLength) {
            return str != null ? str : "";
        }
        return str.substring(0, maxLength - 3) + "...";
    }
}