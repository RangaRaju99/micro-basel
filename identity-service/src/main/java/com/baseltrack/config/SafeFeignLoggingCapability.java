package com.baseltrack.config;

import com.baseltrack.util.HeaderConstants;
import feign.Capability;
import feign.Client;
import feign.Request;
import feign.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.IOException;
import java.net.URI;
import java.util.Collection;

public final class SafeFeignLoggingCapability implements Capability {
    private static final Logger log = LoggerFactory.getLogger(SafeFeignLoggingCapability.class);
    private final String caller;

    public SafeFeignLoggingCapability(String caller) {
        this.caller = caller;
    }

    @Override
    public Client enrich(Client delegate) {
        return (request, options) -> execute(delegate, request, options);
    }

    private Response execute(Client delegate, Request request, Request.Options options) throws IOException {
        String target = request.requestTemplate() == null
                || request.requestTemplate().feignTarget() == null
                ? "unknown" : request.requestTemplate().feignTarget().name();
        String path = safePath(URI.create(request.url()).getRawPath());
        String traceId = traceId(request);
        long startedAt = System.nanoTime();
        try {
            Response response = delegate.execute(request, options);
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            if (response.status() >= 400) {
                log.warn("FEIGN_CALL_FAILED caller={} target={} method={} path={} status={} durationMs={} traceId={}",
                        caller, target, request.httpMethod(), path, response.status(), durationMs, traceId);
            } else {
                log.info("FEIGN_CALL_COMPLETED caller={} target={} method={} path={} status={} durationMs={} traceId={}",
                        caller, target, request.httpMethod(), path, response.status(), durationMs, traceId);
            }
            return response;
        } catch (IOException | RuntimeException failure) {
            log.warn("FEIGN_CALL_FAILED caller={} target={} method={} path={} errorType={} durationMs={} traceId={}",
                    caller, target, request.httpMethod(), path, failure.getClass().getSimpleName(),
                    (System.nanoTime() - startedAt) / 1_000_000, traceId);
            throw failure;
        }
    }

    private static String traceId(Request request) {
        for (var header : request.headers().entrySet()) {
            if (HeaderConstants.CORRELATION_ID.equalsIgnoreCase(header.getKey())) {
                Collection<String> values = header.getValue();
                if (values != null && !values.isEmpty()) {
                    String value = values.iterator().next();
                    return value != null && value.matches("[A-Za-z0-9._:-]{1,128}")
                            ? value : "invalid";
                }
            }
        }
        String traceId = MDC.get("traceId");
        return traceId != null && traceId.matches("[A-Za-z0-9._:-]{1,128}")
                ? traceId : "N/A";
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
}
