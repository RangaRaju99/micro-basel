package com.baseltrack.exception;

import com.baseltrack.util.GatewayResponseUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.cloud.gateway.support.TimeoutException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Represents or handles gateway error web exception failures.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
@Component
@Order(-2)
public class GatewayErrorWebExceptionHandler implements ErrorWebExceptionHandler {
    private final ObjectMapper mapper;

    public GatewayErrorWebExceptionHandler(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable exception) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(exception);
        }
        if (exception instanceof NotFoundException) {
            return GatewayResponseUtil.error(exchange, mapper, HttpStatus.NOT_FOUND,
                    "ROUTE_NOT_FOUND", "Requested route was not found");
        }
        if (exception instanceof TimeoutException) {
            return GatewayResponseUtil.error(exchange, mapper, HttpStatus.GATEWAY_TIMEOUT,
                    "DOWNSTREAM_TIMEOUT", "Downstream service timed out");
        }
        return GatewayResponseUtil.error(exchange, mapper, HttpStatus.BAD_GATEWAY,
                "DOWNSTREAM_SERVICE_ERROR", "Downstream service is unavailable");
    }
}
