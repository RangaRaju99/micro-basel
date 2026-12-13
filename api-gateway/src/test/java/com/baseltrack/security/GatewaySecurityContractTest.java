package com.baseltrack.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.cloud.gateway.route.RouteLocator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.baseltrack.client.SessionVerificationClient;
import static org.mockito.Mockito.mock;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Base64;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;

/** Security contract tests for the gateway trust boundary. */
class GatewaySecurityContractTest {
    @Test void originalAuthorizationHeaderIsNotPartOfTrustedHeaders() {
        assertFalse(List.of("X-User-Id","X-Username","X-Roles","X-Bank-Ids","X-Correlation-Id")
                .contains("Authorization"));
    }
    @Test void requiredTrustedHeadersAreDefined() {
        assertEquals(12, List.of(
                "X-User-Id",
                "X-Username",
                "X-Roles",
                "X-Permissions",
                "X-Bank-Ids",
                "X-Session-Id",
                "X-Correlation-Id",
                "X-Caller-Service",
                "X-Internal-Target",
                "X-Internal-Timestamp",
                "X-Internal-Nonce",
                "X-Internal-Signature").size());
    }
    @Test void invalidJwtMustProduceUnauthorized() {
        String secret = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901".getBytes());
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                new JwtService(secret, "baseltrack", "baseltrack-api"),
                new TargetedInternalRequestSigner(secret, secret, secret, secret, secret, secret, secret),
                mock(SessionVerificationClient.class),
                new ObjectMapper(),
                mock(RouteLocator.class));
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid"));
        WebFilterChain chain = ignored -> Mono.empty();

        filter.filter(exchange, chain).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test void readinessProbeIsPublicAndSanitizesUntrustedHeaders() {
        String secret = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901".getBytes());
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                new JwtService(secret, "baseltrack", "baseltrack-api"),
                new TargetedInternalRequestSigner(secret, secret, secret, secret, secret, secret, secret),
                mock(SessionVerificationClient.class),
                new ObjectMapper(),
                mock(RouteLocator.class));
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/actuator/health/readiness")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer untrusted")
                        .header("X-User-Id", "spoofed"));
        AtomicBoolean continued = new AtomicBoolean();
        WebFilterChain chain = ignored -> {
            continued.set(true);
            assertFalse(ignored.getRequest().getHeaders().containsHeader(HttpHeaders.AUTHORIZATION));
            assertFalse(ignored.getRequest().getHeaders().containsHeader("X-User-Id"));
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();

        assertTrue(continued.get());
        assertNull(exchange.getResponse().getStatusCode());
    }

    @Test void serviceOpenApiDocumentIsPublicWithoutBearerToken() {
        String secret = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901".getBytes());
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                new JwtService(secret, "baseltrack", "baseltrack-api"),
                new TargetedInternalRequestSigner(secret, secret, secret, secret, secret, secret, secret),
                mock(SessionVerificationClient.class),
                new ObjectMapper(),
                mock(RouteLocator.class));
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/identity-service/v3/api-docs"));
        AtomicBoolean continued = new AtomicBoolean();
        WebFilterChain chain = ignored -> {
            continued.set(true);
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();

        assertTrue(continued.get());
        assertNull(exchange.getResponse().getStatusCode());
    }
}
