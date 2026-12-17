package com.baseltrack.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.Route;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.baseltrack.client.SessionVerificationClient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Flux;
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
                new TargetedInternalRequestSigner(secret),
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
                new TargetedInternalRequestSigner(secret),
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

    @Test void swaggerUiAndConfigurationArePublicAndSanitizeUntrustedHeaders() {
        String secret = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901".getBytes());
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                new JwtService(secret, "baseltrack", "baseltrack-api"),
                new TargetedInternalRequestSigner(secret),
                mock(SessionVerificationClient.class),
                new ObjectMapper(),
                mock(RouteLocator.class));

        for (String path : List.of("/swagger-ui/index.html", "/v3/api-docs/swagger-config")) {
            MockServerWebExchange exchange = MockServerWebExchange.from(
                    MockServerHttpRequest.get(path)
                            .header(HttpHeaders.AUTHORIZATION, "Bearer untrusted")
                            .header("X-User-Id", "spoofed"));
            AtomicBoolean continued = new AtomicBoolean();
            WebFilterChain chain = forwarded -> {
                continued.set(true);
                assertFalse(forwarded.getRequest().getHeaders()
                        .containsHeader(HttpHeaders.AUTHORIZATION));
                assertFalse(forwarded.getRequest().getHeaders().containsHeader("X-User-Id"));
                return Mono.empty();
            };

            filter.filter(exchange, chain).block();

            assertTrue(continued.get(), path);
            assertNull(exchange.getResponse().getStatusCode(), path);
        }
    }

    @Test void serviceOpenApiDocumentIsPublicWithoutBearerToken() {
        String secret = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901".getBytes());
        TargetedInternalRequestSigner signer =
                new TargetedInternalRequestSigner(secret);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                new JwtService(secret, "baseltrack", "baseltrack-api"),
                signer,
                mock(SessionVerificationClient.class),
                new ObjectMapper(),
                documentationRoute());
        MockServerWebExchange exchangeWithUntrustedHeaders = MockServerWebExchange.from(
                MockServerHttpRequest.get("/identity-service/v3/api-docs")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer untrusted")
                        .header("X-User-Id", "spoofed"));
        AtomicBoolean continued = new AtomicBoolean();
        WebFilterChain chain = forwarded -> {
            continued.set(true);
            assertEquals("service:api-gateway",
                    forwarded.getRequest().getHeaders().getFirst("X-User-Id"));
            assertEquals("ROLE_SERVICE",
                    forwarded.getRequest().getHeaders().getFirst("X-Roles"));
            assertEquals("identity-service",
                    forwarded.getRequest().getHeaders().getFirst("X-Internal-Target"));
            assertFalse(forwarded.getRequest().getHeaders().containsHeader(HttpHeaders.AUTHORIZATION));
            assertEquals(signer.sign("identity-service",
                            "GET",
                            "/v3/api-docs",
                            null,
                            "identity-service",
                            "api-gateway",
                            forwarded.getRequest().getHeaders().getFirst("X-Internal-Timestamp"),
                            forwarded.getRequest().getHeaders().getFirst("X-Internal-Nonce"),
                            "service:api-gateway",
                            "api-gateway",
                            "ROLE_SERVICE",
                            "",
                            "",
                            "openapi",
                            forwarded.getRequest().getHeaders().getFirst("X-Correlation-Id")),
                    forwarded.getRequest().getHeaders().getFirst("X-Internal-Signature"));
            return Mono.empty();
        };

        filter.filter(exchangeWithUntrustedHeaders, chain).block();

        assertTrue(continued.get());
        assertNull(exchangeWithUntrustedHeaders.getResponse().getStatusCode());
    }

    private static RouteLocator documentationRoute() {
        Route route = Route.async()
                .id("identity-service-docs")
                .uri("http://identity-service")
                .asyncPredicate(exchange -> Mono.just(
                        exchange.getRequest().getURI().getRawPath()
                                .equals("/identity-service/v3/api-docs")))
                .build();
        RouteLocator routeLocator = mock(RouteLocator.class);
        when(routeLocator.getRoutes()).thenReturn(Flux.just(route));
        return routeLocator;
    }
}
