package com.baseltrack.security;

import com.baseltrack.util.HeaderConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/** Builds authentication only after verifying a signed gateway or service request.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
@Component
@lombok.extern.slf4j.Slf4j
public class GatewayHeaderAuthenticationFilter extends OncePerRequestFilter {
    private final InternalRequestSigner signer;
    private final String serviceName;

    public GatewayHeaderAuthenticationFilter(
            InternalRequestSigner signer,
            @Value("${spring.application.name}") String serviceName) {
        this.signer = signer;
        this.serviceName = serviceName;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (isPublic(request.getRequestURI())) {
            chain.doFilter(request, response);
            return;
        }

        try {
            signer.verify(request, serviceName);
            String username = required(request, HeaderConstants.USERNAME);
            String userId = required(request, HeaderConstants.USER_ID);
            String sessionId = required(request, HeaderConstants.SESSION_ID);
            List<String> roles = values(request, HeaderConstants.ROLES);
            List<String> permissions = values(request, HeaderConstants.PERMISSIONS);
            List<String> bankIds = values(request, HeaderConstants.BANK_IDS);
            if (roles.isEmpty()) {
                throw new IllegalArgumentException("Required identity roles are missing");
            }

            GatewayPrincipal principal = new GatewayPrincipal(
                    userId, username, roles, permissions, bankIds, sessionId);
            List<SimpleGrantedAuthority> authorities = roles.stream()
                    .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                    .map(SimpleGrantedAuthority::new)
                    .toList();
            List<SimpleGrantedAuthority> permissionAuthorities = permissions.stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList();
            authorities = new java.util.ArrayList<>(authorities);
            authorities.addAll(permissionAuthorities);
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(principal, null, authorities));
            String previousEmployeeId = MDC.get("employeeId");
            try {
                setEmployeeContext(principal);
                chain.doFilter(request, response);
            } finally {
                if (previousEmployeeId == null) {
                    MDC.remove("employeeId");
                } else {
                    MDC.put("employeeId", previousEmployeeId);
                }
            }
        } catch (IllegalArgumentException exception) {
            log.warn("INTERNAL_REQUEST_REJECTED reason=INVALID_TRUSTED_IDENTITY");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid internal request");
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private static void setEmployeeContext(GatewayPrincipal principal) {
        if (principal.userId() != null
                && principal.userId().startsWith("service:")
                && principal.roles().contains("ROLE_SERVICE")) {
            MDC.remove("employeeId");
            return;
        }
        String userId = principal.userId();
        MDC.put("employeeId", userId != null && userId.matches("[A-Za-z0-9._:-]{1,128}")
                ? userId : "unknown");
    }

    private static boolean isPublic(String path) {
        return path.startsWith("/actuator/");
    }

    private static String required(HttpServletRequest request, String header) {
        String value = request.getHeader(header);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing trusted identity header");
        }
        return value;
    }

    private static List<String> values(HttpServletRequest request, String header) {
        String value = request.getHeader(header);
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(item -> !item.isBlank())
                .toList();
    }
}
