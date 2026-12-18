package com.baseltrack.security;

import com.baseltrack.client.SessionVerificationClient;
import com.baseltrack.dto.response.SessionValidationResponse;
import com.baseltrack.util.GatewayResponseUtil;
import com.baseltrack.util.HeaderConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Enforces JWT authentication security or request-boundary behavior.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
public class JwtAuthenticationFilter implements WebFilter {
    private final JwtService jwt;
    private final TargetedInternalRequestSigner signer;
    private final SessionVerificationClient sessionVerification;
    private final ObjectMapper objectMapper;
    private final RouteLocator routeLocator;

    public JwtAuthenticationFilter(
            JwtService jwt,
            TargetedInternalRequestSigner signer,
            SessionVerificationClient sessionVerification,
            ObjectMapper objectMapper,
            RouteLocator routeLocator) {
        this.jwt = jwt;
        this.signer = signer;
        this.sessionVerification = sessionVerification;
        this.objectMapper = objectMapper;
        this.routeLocator = routeLocator;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        if (isServiceDocumentation(exchange)) {
            return continueWithTrustedServiceRequest(
                    exchange, chain, "/v3/api-docs", "No documentation route is configured for this request");
        }
        if (isPublicAuthenticationRequest(exchange)) {
            return continueWithTrustedServiceRequest(
                    exchange, chain, exchange.getRequest().getURI().getRawPath(),
                    "No authentication route is configured for this request");
        }
        if (isPublic(exchange)) {
            return continueWithoutAuthentication(exchange, chain);
        }
        String authorization = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null) {
            return unauthorized(exchange, "Authentication is required");
        }
        if (!authorization.startsWith("Bearer ")) {
            return unauthorized(exchange, "Authentication is required");
        }

        Claims claims;
        try {
            claims = jwt.validate(authorization.substring(7));
        } catch (Exception exception) {
            return unauthorized(exchange, "Authentication is invalid or expired");
        }

        String correlationId = correlationId(exchange);
        if (correlationId == null) {
            return GatewayResponseUtil.error(exchange, objectMapper, HttpStatus.BAD_REQUEST,
                    "INVALID_REQUEST", "Invalid correlation identifier");
        }

        String userId = String.valueOf(claims.get("userId"));
        String username = claims.getSubject();
        String sessionId = String.valueOf(claims.get("sessionId"));
        String roles = String.join(",", normalizedList(claims, "roles"));
        String permissions = String.join(",", normalizedList(claims, "permissions"));
        String bankIds = String.join(",", normalizedList(claims, "bankIds"));

        return sessionVerification.verify(
                        userId, username, roles, permissions, bankIds, sessionId, correlationId)
                .flatMap(validation -> {
                    if (!validation.valid()
                            || !userId.equals(String.valueOf(validation.userId()))
                            || !sessionId.equals(String.valueOf(validation.sessionId()))) {
                        return unauthorized(exchange, "Session is expired or revoked");
                    }
                    return target(exchange).flatMap(target -> {
                        if (target.isBlank()) {
                            return GatewayResponseUtil.error(exchange, objectMapper,
                                    HttpStatus.NOT_FOUND, "ROUTE_NOT_FOUND",
                                    "No service route is configured for this request");
                        }
                        return continueWithAuthentication(
                                exchange, chain, correlationId, validation, target);
                    });
                })
                .onErrorResume(exception -> {
                    if (exception instanceof java.util.concurrent.TimeoutException) {
                        return GatewayResponseUtil.error(exchange, objectMapper,
                                HttpStatus.GATEWAY_TIMEOUT, "DOWNSTREAM_TIMEOUT",
                                "Authentication verification timed out");
                    }
                    return GatewayResponseUtil.error(exchange, objectMapper,
                            HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE",
                            "Authentication verification is temporarily unavailable");
                });
    }

    private Mono<Void> continueWithoutAuthentication(
            ServerWebExchange exchange, WebFilterChain chain) {
        String correlationId = correlationId(exchange);
        if (correlationId == null) {
            return GatewayResponseUtil.error(exchange, objectMapper, HttpStatus.BAD_REQUEST,
                    "INVALID_REQUEST", "Invalid correlation identifier");
        }
        ServerWebExchange publicExchange = exchange.mutate().request(request ->
                request.headers(headers -> {
                    removeUntrustedHeaders(headers);
                    headers.set(HeaderConstants.CORRELATION_ID, correlationId);
                })).build();
        return chain.filter(publicExchange);
    }

    private Mono<Void> continueWithTrustedServiceRequest(
            ServerWebExchange exchange,
            WebFilterChain chain,
            String signedPath,
            String missingRouteMessage) {
        String correlationId = correlationId(exchange);
        if (correlationId == null) {
            return GatewayResponseUtil.error(exchange, objectMapper, HttpStatus.BAD_REQUEST,
                    "INVALID_REQUEST", "Invalid correlation identifier");
        }
        return target(exchange).flatMap(target -> {
            if (target.isBlank()) {
                return GatewayResponseUtil.error(exchange, objectMapper, HttpStatus.NOT_FOUND,
                        "ROUTE_NOT_FOUND", missingRouteMessage);
            }

            String timestamp = Long.toString(Instant.now().toEpochMilli());
            String nonce = UUID.randomUUID().toString();
            String userId = "service:api-gateway";
            String username = "api-gateway";
            String roles = "ROLE_SERVICE";
            String permissions = "";
            String bankIds = "";
            String sessionId = "openapi";
            String signature = signer.sign(target,
                    exchange.getRequest().getMethod().name(),
                    signedPath,
                    exchange.getRequest().getURI().getRawQuery(),
                    target,
                    "api-gateway",
                    timestamp,
                    nonce,
                    userId,
                    username,
                    roles,
                    permissions,
                    bankIds,
                    sessionId,
                    correlationId);

            ServerWebExchange trustedExchange = exchange.mutate().request(request ->
                    request.headers(headers -> {
                        removeUntrustedHeaders(headers);
                        headers.set(HeaderConstants.CORRELATION_ID, correlationId);
                        headers.set(HeaderConstants.CALLER_SERVICE, "api-gateway");
                        headers.set(HeaderConstants.INTERNAL_TARGET, target);
                        headers.set(HeaderConstants.INTERNAL_TIMESTAMP, timestamp);
                        headers.set(HeaderConstants.INTERNAL_NONCE, nonce);
                        headers.set(HeaderConstants.INTERNAL_SIGNATURE, signature);
                        headers.set(HeaderConstants.USER_ID, userId);
                        headers.set(HeaderConstants.USERNAME, username);
                        headers.set(HeaderConstants.ROLES, roles);
                        headers.set(HeaderConstants.PERMISSIONS, permissions);
                        headers.set(HeaderConstants.BANK_IDS, bankIds);
                        headers.set(HeaderConstants.SESSION_ID, sessionId);
                    })).build();
            return chain.filter(trustedExchange);
        });
    }

    private Mono<Void> continueWithAuthentication(
            ServerWebExchange exchange,
            WebFilterChain chain,
            String correlationId,
            SessionValidationResponse validation,
            String target) {
        List<String> roles = validation.role() == null || validation.role().isBlank()
                ? List.of() : List.of(validation.role());
        List<String> permissions = validation.permissions() == null
                ? List.of() : validation.permissions();
        List<String> bankIds = validation.bankIds() == null
                ? List.of() : validation.bankIds();
        String userId = String.valueOf(validation.userId());
        String username = validation.username();
        String sessionId = String.valueOf(validation.sessionId());
        String roleValue = String.join(",", roles);
        String permissionValue = String.join(",", permissions);
        String bankValue = String.join(",", bankIds);

        ServerWebExchange mutated = sign(
                exchange, target, correlationId, userId, username, roleValue,
                permissionValue, bankValue, sessionId, validation.role());
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        roles.forEach(role -> authorities.add(new SimpleGrantedAuthority(
                role.startsWith("ROLE_") ? role : "ROLE_" + role)));
        permissions.forEach(permission -> authorities.add(
                new SimpleGrantedAuthority(permission)));
        var authentication = new UsernamePasswordAuthenticationToken(
                username, null, authorities);
        return chain.filter(mutated)
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
    }

    private ServerWebExchange sign(
            ServerWebExchange exchange,
            String target,
            String correlationId,
            String userId,
            String username,
            String roles,
            String permissions,
            String bankIds,
            String sessionId,
            String role) {
        String timestamp = Long.toString(Instant.now().toEpochMilli());
        String nonce = UUID.randomUUID().toString();
        String signature = signer.sign(target,
                exchange.getRequest().getMethod().name(),
                exchange.getRequest().getURI().getRawPath(),
                exchange.getRequest().getURI().getRawQuery(),
                target,
                "api-gateway",
                timestamp,
                nonce,
                userId,
                username,
                roles,
                permissions,
                bankIds,
                sessionId,
                correlationId);
        return exchange.mutate().request(request -> request.headers(headers -> {
            removeUntrustedHeaders(headers);
            headers.set(HeaderConstants.CORRELATION_ID, correlationId);
            headers.set(HeaderConstants.CALLER_SERVICE, "api-gateway");
            headers.set(HeaderConstants.INTERNAL_TARGET, target);
            headers.set(HeaderConstants.INTERNAL_TIMESTAMP, timestamp);
            headers.set(HeaderConstants.INTERNAL_NONCE, nonce);
            headers.set(HeaderConstants.INTERNAL_SIGNATURE, signature);
            if (!userId.isBlank()) {
                headers.set(HeaderConstants.USER_ID, userId);
                headers.set(HeaderConstants.USERNAME, username);
                headers.set(HeaderConstants.ROLES, roles);
                headers.set(HeaderConstants.PERMISSIONS, permissions);
                headers.set(HeaderConstants.BANK_IDS, bankIds);
                headers.set(HeaderConstants.SESSION_ID, sessionId);
            }
        })).build();
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        return GatewayResponseUtil.error(exchange, objectMapper, HttpStatus.UNAUTHORIZED,
                "AUTHENTICATION_REQUIRED", message);
    }

    private String correlationId(ServerWebExchange exchange) {
        String value = exchange.getRequest().getHeaders()
                .getFirst(HeaderConstants.CORRELATION_ID);
        if (value == null || value.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return value.matches("[A-Za-z0-9._:-]{1,128}") ? value : null;
    }

    private static boolean isPublic(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getRawPath();
        return path.startsWith("/actuator/")
                || path.equals("/swagger-ui")
                || path.equals("/swagger-ui.html")
                || path.startsWith("/swagger-ui/")
                || path.equals("/v3/api-docs/swagger-config");
    }

    private static boolean isPublicAuthenticationRequest(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getRawPath();
        String method = exchange.getRequest().getMethod().name();
        return "POST".equals(method) && (
                path.equals("/api/auth/login")
                        || path.equals("/api/auth/login/password")
                        || path.equals("/api/auth/login/otp")
                        || path.equals("/api/auth/refresh-token")
                        || path.equals("/api/auth/forgot-password")
                        || path.equals("/api/auth/forgot-password/verify")
                        || path.equals("/api/auth/reset-password/validate")
                        || path.equals("/api/auth/reset-password"));
    }

    private static boolean isServiceDocumentation(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getRawPath();
        return path.matches("/(?:identity-service|configuration-service|ingestion-service"
                + "|calculation-service|reconciliation-service|reporting-service"
                + "|notification-service)/v3/api-docs");
    }

    private static List<String> normalizedList(Claims claims, String name) {
        Object value = claims.get(name);
        if (!(value instanceof List<?> values)) {
            return List.of();
        }
        return values.stream().map(Object::toString).toList();
    }

    private Mono<String> target(ServerWebExchange exchange) {
        return routeLocator.getRoutes()
                .filterWhen(route -> Mono.from(route.getPredicate().apply(exchange)))
                .next()
                .map(route -> route.getId().replace("-docs", ""))
                .defaultIfEmpty("");
    }

    private static void removeUntrustedHeaders(HttpHeaders headers) {
        headers.remove(HttpHeaders.AUTHORIZATION);
        headers.remove(HeaderConstants.USER_ID);
        headers.remove(HeaderConstants.USERNAME);
        headers.remove(HeaderConstants.ROLES);
        headers.remove(HeaderConstants.PERMISSIONS);
        headers.remove(HeaderConstants.BANK_IDS);
        headers.remove(HeaderConstants.SESSION_ID);
        headers.remove(HeaderConstants.CALLER_SERVICE);
        headers.remove(HeaderConstants.INTERNAL_TARGET);
        headers.remove(HeaderConstants.INTERNAL_TIMESTAMP);
        headers.remove(HeaderConstants.INTERNAL_NONCE);
        headers.remove(HeaderConstants.INTERNAL_SIGNATURE);
    }
}
