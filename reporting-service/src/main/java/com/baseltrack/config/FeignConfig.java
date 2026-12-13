package com.baseltrack.config;

import com.baseltrack.client.FeignErrorDecoder;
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
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Configuration
public class FeignConfig {
    private final InternalRequestSigner signer;
    private final String serviceName;
    private final byte[] reportingCalculationKey;
    private final byte[] reportingIdentityKey;

    public FeignConfig(
            InternalRequestSigner signer,
            @Value("${spring.application.name}") String serviceName,
            @Value("${reporting.calculation-signing-secret:}") String reportingCalculationSecret,
            @Value("${reporting.identity-signing-secret:}") String reportingIdentitySecret) {
        this.signer = signer;
        this.serviceName = serviceName;
        this.reportingCalculationKey = reportingCalculationSecret == null || reportingCalculationSecret.isBlank()
                ? null : Base64.getDecoder().decode(reportingCalculationSecret);
        this.reportingIdentityKey = reportingIdentitySecret == null || reportingIdentitySecret.isBlank()
                ? null : Base64.getDecoder().decode(reportingIdentitySecret);
        if (this.reportingCalculationKey != null && this.reportingCalculationKey.length < 32) {
            throw new IllegalArgumentException("Reporting-to-Calculation signing secret must decode to at least 32 bytes");
        }
        if (this.reportingIdentityKey != null && this.reportingIdentityKey.length < 32) {
            throw new IllegalArgumentException("Reporting-to-Identity signing secret must decode to at least 32 bytes");
        }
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
            String sessionId = principal == null ? "service:" + serviceName : principal.sessionId();
            String target = template.feignTarget().name();
            String timestamp = Long.toString(Instant.now().toEpochMilli());
            String nonce = UUID.randomUUID().toString();
            String signature;
            if ("calculation-service".equals(target) && reportingCalculationKey != null) {
                signature = signWithKey(reportingCalculationKey, template.method(), template.url(),
                        template.queryLine(), target, serviceName, timestamp, nonce, userId, username,
                        roles, permissions, bankIds, sessionId, correlationId);
            } else if ("identity-service".equals(target) && reportingIdentityKey != null) {
                signature = signWithKey(reportingIdentityKey, template.method(), template.url(),
                        template.queryLine(), target, serviceName, timestamp, nonce, userId, username,
                        roles, permissions, bankIds, sessionId, correlationId);
            } else {
                signature = signer.sign(template.method(), template.url(), template.queryLine(),
                        target, serviceName, timestamp, nonce, userId, username, roles, permissions,
                        bankIds, sessionId, correlationId);
            }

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
    Capability safeFeignLoggingCapability() {
        return new SafeFeignLoggingCapability(serviceName);
    }

    @Bean
    ErrorDecoder reportingFeignErrorDecoder() {
        return new FeignErrorDecoder();
    }

    private String signWithKey(byte[] keyBytes, String... values) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keyBytes, "HmacSHA256"));
            for (String value : values) {
                byte[] bytes = value == null ? new byte[0] : value.getBytes(StandardCharsets.UTF_8);
                mac.update(intBytes(bytes.length));
                mac.update(bytes);
            }
            return Base64.getEncoder().encodeToString(mac.doFinal());
        } catch (Exception exception) {
            throw new IllegalStateException("Reporting-to-Calculation signature unavailable", exception);
        }
    }

    private static byte[] intBytes(int value) {
        return new byte[]{(byte)(value >>> 24),(byte)(value >>> 16),(byte)(value >>> 8),(byte)value};
    }

    private static GatewayPrincipal principal() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof GatewayPrincipal principal
                ? principal
                : null;
    }

    private static void removeUntrustedHeaders(feign.RequestTemplate template) {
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
