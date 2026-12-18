package com.baseltrack.filter;

import com.baseltrack.util.HeaderConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Enforces correlation id security or request-boundary behavior.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class CorrelationIdFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String supplied = request.getHeader(HeaderConstants.CORRELATION_ID);
        String traceId = valid(supplied) ? supplied : UUID.randomUUID().toString();
        String previous = MDC.get("traceId");
        long startedAt = System.nanoTime();
        MDC.put("traceId", traceId);
        response.setHeader(HeaderConstants.CORRELATION_ID, traceId);

        if (supplied != null && !valid(supplied)) {
            try {
                log.warn("REQUEST_REJECTED reason=INVALID_CORRELATION_ID method={} path={}",
                        request.getMethod(), safePath(request.getRequestURI()));
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid correlation id");
            } finally {
                restore(previous);
            }
            return;
        }

        boolean logRequest = shouldLogRequest(request);
        if (logRequest) {
            log.debug("REQUEST_STARTED method={} path={}", request.getMethod(), safePath(request.getRequestURI()));
        }
        try {
            chain.doFilter(request, response);
        } finally {
            try {
                if (logRequest) {
                    log.debug("REQUEST_COMPLETED method={} path={} status={} durationMs={}",
                            request.getMethod(), safePath(request.getRequestURI()), response.getStatus(),
                            TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
                }
            } finally {
                restore(previous);
            }
        }
    }

    private static boolean shouldLogRequest(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.equals("/actuator/health")
                && !path.startsWith("/actuator/health/")
                && !path.startsWith("/swagger-ui")
                && !path.startsWith("/v3/api-docs")
                && !path.equals("/favicon.ico");
    }

    private static String safePath(String rawPath) {
        String[] segments = rawPath.split("/");
        StringBuilder safePath = new StringBuilder();
        int visibleSegments = 0;
        for (String segment : segments) {
            if (segment.isEmpty()) {
                continue;
            }
            safePath.append('/').append(segment);
            if (++visibleSegments == 2) {
                safePath.append("/{route}");
                break;
            }
        }
        return safePath.length() == 0 ? "/" : safePath.toString();
    }

    private static boolean valid(String value) {
        return value != null && !value.isBlank() && value.matches("[A-Za-z0-9._:-]{1,128}");
    }

    private static void restore(String previous) {
        if (previous == null) {
            MDC.remove("traceId");
        } else {
            MDC.put("traceId", previous);
        }
    }
}
