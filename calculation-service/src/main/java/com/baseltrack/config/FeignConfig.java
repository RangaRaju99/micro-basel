package com.baseltrack.config;

import com.baseltrack.client.ReconciliationRiskInputClient;
import com.baseltrack.client.FeignErrorDecoder;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.security.InternalRequestSigner;
import com.baseltrack.util.HeaderConstants;
import feign.RequestInterceptor;
import feign.Capability;
import feign.codec.ErrorDecoder;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.util.Collection;
import java.util.UUID;

/**
 * Configures feign runtime behavior and integrations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Configuration
public class FeignConfig {
    private final InternalRequestSigner signer;
    private final String serviceName;

    public FeignConfig(InternalRequestSigner signer, @Value("${spring.application.name}") String serviceName) {
        this.signer = signer;
        this.serviceName = serviceName;
    }

    @Bean
    RequestInterceptor trustedHeaders() {
        return template -> {
            String correlationId = MDC.get("traceId");
            if (correlationId == null || correlationId.isBlank()) {
                correlationId = UUID.randomUUID().toString();
            }
            GatewayPrincipal principal = principal();
            String userId = principal == null ? "service:" + serviceName : principal.userId();
            String username = principal == null ? serviceName : principal.username();
            String roles = principal == null ? "ROLE_SERVICE" : String.join(",", principal.roles());
            String permissions = principal == null ? "" : String.join(",", principal.permissions());
            String bankIds = principal == null ? "" : String.join(",", principal.bankIds());
            Collection<String> requestedBankScope =
                    template.headers().get(ReconciliationRiskInputClient.BANK_SCOPE_HEADER);
            if (requestedBankScope != null) {
                if (requestedBankScope.size() != 1 || principal == null) {
                    throw new BankAccessDeniedException("A single authenticated bank scope is required");
                }
                long requestedBankId;
                try {
                    requestedBankId = Long.parseLong(requestedBankScope.iterator().next());
                } catch (NumberFormatException exception) {
                    throw new BankAccessDeniedException("Requested bank scope is invalid");
                }
                CalculationPrincipalAccess.requireBank(requestedBankId);
                bankIds = Long.toString(requestedBankId);
            }
            String sessionId = principal == null ? "service:" + serviceName : principal.sessionId();
            String target = template.feignTarget().name();
            String timestamp = Long.toString(Instant.now().toEpochMilli());
            String nonce = UUID.randomUUID().toString();
            String signature = signer.signForTarget(target, template.method(), template.url(), template.queryLine(), target, serviceName,
                    timestamp, nonce, userId, username, roles, permissions, bankIds, sessionId, correlationId);

            removeUntrustedHeaders(template);
            template.header(HeaderConstants.USER_ID, userId);
            template.header(HeaderConstants.USERNAME, username);
            template.header(HeaderConstants.ROLES, roles);
            template.header(HeaderConstants.PERMISSIONS, permissions);
            template.header(HeaderConstants.BANK_IDS, bankIds);
            template.header(HeaderConstants.SESSION_ID, sessionId);
            template.header(HeaderConstants.CORRELATION_ID, correlationId);
            template.header(HeaderConstants.CALLER_SERVICE, serviceName);
            template.header(HeaderConstants.INTERNAL_TARGET, target);
            template.header(HeaderConstants.INTERNAL_TIMESTAMP, timestamp);
            template.header(HeaderConstants.INTERNAL_NONCE, nonce);
            template.header(HeaderConstants.INTERNAL_SIGNATURE, signature);
        };
    }

    @Bean
    ErrorDecoder calculationFeignErrorDecoder() {
        return new FeignErrorDecoder();
    }

    @Bean
    Capability safeFeignLoggingCapability() {
        return new SafeFeignLoggingCapability(serviceName);
    }

    private static GatewayPrincipal principal() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof GatewayPrincipal principal
                ? principal
                : null;
    }

    private static void removeUntrustedHeaders(feign.RequestTemplate template) {
        template.removeHeader(ReconciliationRiskInputClient.BANK_SCOPE_HEADER);
        template.removeHeader(HeaderConstants.USER_ID);
        template.removeHeader(HeaderConstants.USERNAME);
        template.removeHeader(HeaderConstants.ROLES);
        template.removeHeader(HeaderConstants.PERMISSIONS);
        template.removeHeader(HeaderConstants.BANK_IDS);
        template.removeHeader(HeaderConstants.SESSION_ID);
        template.removeHeader(HeaderConstants.CORRELATION_ID);
        template.removeHeader(HeaderConstants.CALLER_SERVICE);
        template.removeHeader(HeaderConstants.INTERNAL_TARGET);
        template.removeHeader(HeaderConstants.INTERNAL_TIMESTAMP);
        template.removeHeader(HeaderConstants.INTERNAL_NONCE);
        template.removeHeader(HeaderConstants.INTERNAL_SIGNATURE);
    }
}
