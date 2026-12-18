package com.baseltrack.config;

import com.baseltrack.client.SessionVerificationClient;
import com.baseltrack.security.GatewayAuthorizationManager;
import com.baseltrack.security.JwtAuthenticationFilter;
import com.baseltrack.security.JwtService;
import com.baseltrack.security.TargetedInternalRequestSigner;
import com.baseltrack.util.GatewayResponseUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;

/**
 * Configures security runtime behavior and integrations.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
    @Bean
    SecurityWebFilterChain chain(ServerHttpSecurity http,
                                 JwtService jwt,
                                 TargetedInternalRequestSigner signer,
                                 SessionVerificationClient sessionVerification,
                                 ObjectMapper objectMapper,
                                 RouteLocator routeLocator,
                                 GatewayAuthorizationManager authorizationManager,
                                 ServerAuthenticationEntryPoint entryPoint,
                                 ServerAccessDeniedHandler accessDeniedHandler) {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                jwt, signer, sessionVerification, objectMapper, routeLocator);
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeExchange(authorize -> authorize
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers(HttpMethod.POST,
                                "/api/auth/login",
                                "/api/auth/login/password",
                                "/api/auth/login/otp",
                                "/api/auth/refresh-token",
                                "/api/auth/forgot-password",
                                "/api/auth/forgot-password/verify",
                                "/api/auth/reset-password/validate",
                                "/api/auth/reset-password").permitAll()
                        .pathMatchers("/actuator/health", "/actuator/health/**", "/swagger-ui.html",
                                "/swagger-ui/**", "/v3/api-docs/**", "/*/v3/api-docs").permitAll()
                        .anyExchange().access(authorizationManager))
                .addFilterAt(filter, SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

    @Bean
    ServerAuthenticationEntryPoint authenticationEntryPoint(ObjectMapper mapper) {
        return (exchange, exception) -> GatewayResponseUtil.error(exchange, mapper,
                org.springframework.http.HttpStatus.UNAUTHORIZED,
                "AUTHENTICATION_REQUIRED", "Authentication is required");
    }

    @Bean
    ServerAccessDeniedHandler accessDeniedHandler(ObjectMapper mapper) {
        return (exchange, exception) -> GatewayResponseUtil.error(exchange, mapper,
                org.springframework.http.HttpStatus.FORBIDDEN,
                "ACCESS_DENIED", "You do not have permission to access this resource");
    }
}
