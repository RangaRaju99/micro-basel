package com.baseltrack.util;

import com.baseltrack.response.ApiResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Provides reusable gateway response utility behavior.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Keeps shared helper behavior isolated from business workflows.
 */
public final class GatewayResponseUtil {
    private GatewayResponseUtil() {}

    public static Mono<Void> error(ServerWebExchange exchange, ObjectMapper mapper,
                                   HttpStatus status, String code, String message) {
        String traceId = exchange.getRequest().getHeaders().getFirst(HeaderConstants.CORRELATION_ID);
        ApiResponse<Void> response = new ApiResponse<>(false, message, code, null, null,
                status.value(), exchange.getRequest().getURI().getRawPath(),
                exchange.getRequest().getMethod().name(), traceId);
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        exchange.getResponse().getHeaders().set(HttpHeaders.CACHE_CONTROL, "no-store");
        try {
            byte[] bytes = mapper.writeValueAsBytes(response);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (JsonProcessingException exception) {
            return exchange.getResponse().setComplete();
        }
    }
}
