package com.baseltrack.util;

import com.baseltrack.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;
import java.util.UUID;

/**
 * Provides reusable response utility behavior.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Keeps shared helper behavior isolated from business workflows.
 */
public final class ResponseUtil {
    private ResponseUtil() {}

    public static ResponseEntity<ApiResponse<?>> success(ApiResponse<?> response) {
        HttpServletRequest request = request();
        HttpStatus status = "POST".equals(request.getMethod()) ? HttpStatus.CREATED : HttpStatus.OK;
        return build(response, status, request);
    }

    public static ResponseEntity<ApiResponse<?>> ok(ApiResponse<?> response) {
        return build(response, HttpStatus.OK, request());
    }

    public static <T> ResponseEntity<ApiResponse<T>> error(String message, String code,
            HttpStatus status, Map<String, String> errors) {
        HttpServletRequest request = request();
        ApiResponse<T> response = new ApiResponse<>(false, message, code, null, errors,
                status.value(), request.getRequestURI(), request.getMethod(), traceId(request));
        return ResponseEntity.status(status).body(response);
    }

    private static ResponseEntity<ApiResponse<?>> build(ApiResponse<?> response,
            HttpStatus status, HttpServletRequest request) {
        response.setStatus(status.value());
        response.setPath(request.getRequestURI());
        response.setMethod(request.getMethod());
        if (response.getTraceId() == null || response.getTraceId().isBlank()) {
            response.setTraceId(traceId(request));
        }
        return ResponseEntity.status(status).body(response);
    }

    private static HttpServletRequest request() {
        var attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
            throw new IllegalStateException("HTTP request context is unavailable");
        }
        return servletAttributes.getRequest();
    }

    private static String traceId(HttpServletRequest request) {
        String traceId = MDC.get("traceId");
        if (traceId == null || traceId.isBlank()) {
            traceId = request.getHeader(HeaderConstants.CORRELATION_ID);
        }
        return traceId == null || traceId.isBlank() ? UUID.randomUUID().toString() : traceId;
    }
}
