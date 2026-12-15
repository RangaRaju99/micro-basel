package com.baseltrack.config;

import com.baseltrack.security.GatewayPrincipal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JpaAuditingConfigurationTest {
    private final JpaAuditingConfiguration configuration = new JpaAuditingConfiguration();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void usesUsernameFromAuthenticatedGatewayPrincipal() {
        GatewayPrincipal principal = new GatewayPrincipal(
                "user-17", "analyst", List.of("ANALYST"), List.of(), List.of("bank-3"), "session-9");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, List.of()));

        assertEquals(Optional.of("analyst"), configuration.auditorAware().getCurrentAuditor());
    }

    @Test
    void usesSystemForMissingOrUntrustedAuthentication() {
        assertEquals(Optional.of("SYSTEM"), configuration.auditorAware().getCurrentAuditor());

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("untrusted-user", null, List.of()));

        assertEquals(Optional.of("SYSTEM"), configuration.auditorAware().getCurrentAuditor());
    }
}
