package com.baseltrack.config;

import com.baseltrack.security.GatewayPrincipal;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Uses only gateway-authenticated identity; anonymous and background work is attributed to SYSTEM.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class JpaAuditingConfiguration {
    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> Optional.of(resolveCurrentAuditor());
    }

    private String resolveCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "SYSTEM";
        }

        if (!(authentication.getPrincipal() instanceof GatewayPrincipal principal)) {
            return "SYSTEM";
        }

        String username = principal.username();
        return username == null || username.isBlank() ? "SYSTEM" : username;
    }
}
