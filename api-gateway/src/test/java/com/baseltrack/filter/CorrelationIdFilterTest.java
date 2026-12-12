package com.baseltrack.filter;

import com.baseltrack.util.HeaderConstants;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CorrelationIdFilterTest {
    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @Test
    void preservesTraceInReactiveContextAndResponse() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/users")
                        .header(HeaderConstants.CORRELATION_ID, "gateway-trace"));
        WebFilterChain chain = current -> Mono.deferContextual(context -> {
            assertEquals("gateway-trace", context.get("traceId"));
            return Mono.empty();
        });

        filter.filter(exchange, chain).block();

        assertEquals("gateway-trace",
                exchange.getResponse().getHeaders().getFirst(HeaderConstants.CORRELATION_ID));
    }

    @Test
    void generatesTraceForMissingHeader() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/users"));

        filter.filter(exchange, ignored -> Mono.empty()).block();

        assertNotNull(exchange.getResponse().getHeaders().getFirst(HeaderConstants.CORRELATION_ID));
    }
}
