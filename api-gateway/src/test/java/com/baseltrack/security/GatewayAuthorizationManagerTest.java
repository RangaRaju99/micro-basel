package com.baseltrack.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.server.authorization.AuthorizationContext;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GatewayAuthorizationManagerTest {
    private final GatewayAuthorizationManager manager = new GatewayAuthorizationManager();

    @Test
    void grantsRequiredPermission() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.method(HttpMethod.GET, "/api/users/1"));
        var authentication = new UsernamePasswordAuthenticationToken(
                "alice", null, List.of(new SimpleGrantedAuthority("USER_READ")));

        boolean granted = manager.authorize(Mono.just(authentication),
                new AuthorizationContext(exchange)).block().isGranted();

        assertTrue(granted);
    }

    @Test
    void deniesMissingPermission() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.method(HttpMethod.POST, "/api/users"));
        var authentication = new UsernamePasswordAuthenticationToken(
                "alice", null, List.of(new SimpleGrantedAuthority("USER_READ")));

        boolean granted = manager.authorize(Mono.just(authentication),
                new AuthorizationContext(exchange)).block().isGranted();

        assertFalse(granted);
    }

    @Test
    void deniesUnknownProtectedRoute() {
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.method(HttpMethod.GET, "/api/unmapped"));
        var authentication = new UsernamePasswordAuthenticationToken(
                "admin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        boolean granted = manager.authorize(Mono.just(authentication),
                new AuthorizationContext(exchange)).block().isGranted();

        assertFalse(granted);
    }
}
