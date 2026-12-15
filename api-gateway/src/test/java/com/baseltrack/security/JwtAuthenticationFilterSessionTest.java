package com.baseltrack.security;

import com.baseltrack.client.SessionVerificationClient;
import com.baseltrack.dto.response.SessionValidationResponse;
import com.baseltrack.util.HeaderConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterSessionTest {
    private static final String SECRET = Base64.getEncoder().encodeToString(
            "01234567890123456789012345678901".getBytes());

    @Test
    void forwardsSignedTrustedHeadersWithoutOriginalJwt() {
        SessionVerificationClient verification = mock(SessionVerificationClient.class);
        UUID sessionId = UUID.randomUUID();
        when(verification.verify(anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString())).thenReturn(Mono.just(
                new SessionValidationResponse(true, 1L, "alice", sessionId,
                        "ADMIN", List.of("USER_READ"), List.of("1"))));
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                new JwtService(SECRET, "baseltrack", "baseltrack-api"),
                new TargetedInternalRequestSigner(SECRET, SECRET, SECRET, SECRET, SECRET, SECRET, SECRET),
                verification,
                new ObjectMapper(),
                matchingRoutes());
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(sessionId))
                        .header(HeaderConstants.USER_ID, "spoofed"));
        WebFilterChain chain = current -> {
            assertFalse(current.getRequest().getHeaders().containsHeader(HttpHeaders.AUTHORIZATION));
            assertEquals("1", current.getRequest().getHeaders().getFirst(HeaderConstants.USER_ID));
            assertEquals("alice",
                    current.getRequest().getHeaders().getFirst(HeaderConstants.USERNAME));
            assertEquals("api-gateway",
                    current.getRequest().getHeaders().getFirst(HeaderConstants.CALLER_SERVICE));
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
    }

    @Test
    void protectedRequestWithoutBearerTokenIsRejectedBeforeSessionLookup() {
        SessionVerificationClient verification = mock(SessionVerificationClient.class);
        JwtAuthenticationFilter filter = filter(verification, matchingRoutes());
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/users"));

        filter.filter(exchange, ignored -> Mono.empty()).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verify(verification, never()).verify(
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void rejectsMalformedCorrelationHeaderBeforeCallingIdentity() {
        UUID sessionId = UUID.randomUUID();
        SessionVerificationClient verification = mock(SessionVerificationClient.class);
        JwtAuthenticationFilter filter = filter(verification, matchingRoutes());
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(sessionId))
                        .header(HeaderConstants.CORRELATION_ID, "invalid header"));

        filter.filter(exchange, ignored -> Mono.empty()).block();

        assertEquals(HttpStatus.BAD_REQUEST, exchange.getResponse().getStatusCode());
        verify(verification, never()).verify(
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void expiredOrMismatchedSessionCannotAuthenticate() {
        UUID sessionId = UUID.randomUUID();
        SessionVerificationClient verification = mock(SessionVerificationClient.class);
        when(verification.verify(anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString())).thenReturn(Mono.just(
                new SessionValidationResponse(false, 1L, "alice", sessionId,
                        "ADMIN", List.of(), List.of())));
        JwtAuthenticationFilter filter = filter(verification, matchingRoutes());
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(sessionId)));

        filter.filter(exchange, ignored -> Mono.empty()).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void validSessionWithoutMatchingServiceRouteReturnsNotFound() {
        UUID sessionId = UUID.randomUUID();
        SessionVerificationClient verification = mock(SessionVerificationClient.class);
        when(verification.verify(anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString())).thenReturn(Mono.just(
                new SessionValidationResponse(true, 1L, "alice", sessionId,
                        "ADMIN", List.of("USER_READ"), List.of("1"))));
        RouteLocator noRoutes = mock(RouteLocator.class);
        when(noRoutes.getRoutes()).thenReturn(Flux.empty());
        JwtAuthenticationFilter filter = filter(verification, noRoutes);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/unrouted")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(sessionId)));

        filter.filter(exchange, ignored -> Mono.empty()).block();

        assertEquals(HttpStatus.NOT_FOUND, exchange.getResponse().getStatusCode());
    }

    @Test
    void identityTimeoutAndFailureAreReportedAsGatewayErrors() {
        UUID sessionId = UUID.randomUUID();
        SessionVerificationClient timeoutClient = mock(SessionVerificationClient.class);
        when(timeoutClient.verify(anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString())).thenReturn(Mono.error(new TimeoutException()));
        MockServerWebExchange timeoutExchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(sessionId)));
        filter(timeoutClient, matchingRoutes()).filter(timeoutExchange, ignored -> Mono.empty()).block();
        assertEquals(HttpStatus.GATEWAY_TIMEOUT, timeoutExchange.getResponse().getStatusCode());

        SessionVerificationClient unavailableClient = mock(SessionVerificationClient.class);
        when(unavailableClient.verify(anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString())).thenReturn(Mono.error(new IllegalStateException()));
        MockServerWebExchange unavailableExchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(sessionId)));
        filter(unavailableClient, matchingRoutes())
                .filter(unavailableExchange, ignored -> Mono.empty()).block();
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, unavailableExchange.getResponse().getStatusCode());
    }

    @Test
    void publicLoginIsSignedForIdentityAndRemovesUntrustedHeaders() {
        SessionVerificationClient verification = mock(SessionVerificationClient.class);
        JwtAuthenticationFilter filter = filter(verification, matchingRoutes());
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/auth/login")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer untrusted")
                        .header(HeaderConstants.USER_ID, "spoofed"));
        AtomicBoolean continued = new AtomicBoolean();

        filter.filter(exchange, current -> {
            continued.set(true);
            assertFalse(current.getRequest().getHeaders().containsHeader(HttpHeaders.AUTHORIZATION));
            assertEquals("service:api-gateway",
                    current.getRequest().getHeaders().getFirst(HeaderConstants.USER_ID));
            assertEquals("ROLE_SERVICE",
                    current.getRequest().getHeaders().getFirst(HeaderConstants.ROLES));
            assertEquals("identity-service",
                    current.getRequest().getHeaders().getFirst(HeaderConstants.INTERNAL_TARGET));
            return Mono.empty();
        }).block();

        assertTrue(continued.get());
        verify(verification, never()).verify(
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    private static JwtAuthenticationFilter filter(
            SessionVerificationClient verification, RouteLocator routes) {
        return new JwtAuthenticationFilter(
                new JwtService(SECRET, "baseltrack", "baseltrack-api"),
                new TargetedInternalRequestSigner(SECRET, SECRET, SECRET, SECRET, SECRET, SECRET, SECRET),
                verification,
                new ObjectMapper(),
                routes);
    }

    private static String token(UUID sessionId) {
        return Jwts.builder()
                .subject("alice")
                .issuer("baseltrack")
                .audience().add("baseltrack-api").and()
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(300)))
                .claim("type", "access")
                .claim("userId", "1")
                .claim("sessionId", sessionId.toString())
                .claim("roles", List.of("ADMIN"))
                .claim("permissions", List.of("USER_READ"))
                .claim("bankIds", List.of("1"))
                .signWith(Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET)), Jwts.SIG.HS256)
                .compact();
    }

    private static RouteLocator matchingRoutes() {
        Route route = Route.async()
                .id("identity-service")
                .uri("http://localhost")
                .asyncPredicate(exchange -> Mono.just(
                        exchange.getRequest().getURI().getRawPath().startsWith("/api/users")
                                || exchange.getRequest().getURI().getRawPath().startsWith("/api/auth")))
                .build();
        RouteLocator routeLocator = mock(RouteLocator.class);
        when(routeLocator.getRoutes()).thenReturn(Flux.just(route));
        return routeLocator;
    }
}
