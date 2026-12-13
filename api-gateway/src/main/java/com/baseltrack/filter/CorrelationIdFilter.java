package com.baseltrack.filter;

import com.baseltrack.util.HeaderConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter implements WebFilter {
    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String supplied = exchange.getRequest().getHeaders().getFirst(HeaderConstants.CORRELATION_ID);
        String traceId = valid(supplied) ? supplied : UUID.randomUUID().toString();
        long startedAt = System.nanoTime();
        exchange.getResponse().getHeaders().set(HeaderConstants.CORRELATION_ID, traceId);

        if (supplied != null && !valid(supplied)) {
            logWithTrace(traceId, () -> log.warn(
                    "REQUEST_REJECTED reason=INVALID_CORRELATION_ID method={} path={}",
                    exchange.getRequest().getMethod(), safePath(exchange.getRequest().getURI().getRawPath())));
            exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.BAD_REQUEST);
            return exchange.getResponse().setComplete();
        }

        ServerWebExchange mutated = exchange.mutate().request(request ->
                request.headers(headers -> headers.set(HeaderConstants.CORRELATION_ID, traceId))).build();
        logWithTrace(traceId, () -> log.debug("REQUEST_STARTED method={} path={}",
                exchange.getRequest().getMethod(), safePath(exchange.getRequest().getURI().getRawPath())));

        return chain.filter(mutated)
                .contextWrite(context -> context.put("traceId", traceId))
                .doFinally(signal -> logWithTrace(traceId, () -> log.info(
                        "REQUEST_COMPLETED method={} path={} status={} durationMs={}",
                        exchange.getRequest().getMethod(), safePath(exchange.getRequest().getURI().getRawPath()),
                        exchange.getResponse().getStatusCode(),
                        TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt))));
    }

    private static boolean valid(String value) {
        return value != null && !value.isBlank() && value.matches("[A-Za-z0-9._:-]{1,128}");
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

    private static void logWithTrace(String traceId, Runnable action) {
        String previous = MDC.get("traceId");
        try {
            MDC.put("traceId", traceId);
            action.run();
        } finally {
            if (previous == null) {
                MDC.remove("traceId");
            } else {
                MDC.put("traceId", previous);
            }
        }
    }
}
