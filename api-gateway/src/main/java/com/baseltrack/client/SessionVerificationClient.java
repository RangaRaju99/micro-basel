package com.baseltrack.client;

import com.baseltrack.dto.response.SessionValidationResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.TargetedInternalRequestSigner;
import com.baseltrack.util.HeaderConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Component
public class SessionVerificationClient {
    private final WebClient webClient;
    private final TargetedInternalRequestSigner signer;
    private final Duration timeout;

    public SessionVerificationClient(
            @Value("${gateway.session-verification-url:http://identity-service}") String baseUrl,
            TargetedInternalRequestSigner signer,
            WebClient.Builder webClientBuilder,
            @Value("${gateway.session-verification.timeout-ms:3000}") long timeoutMs) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.signer = signer;
        this.timeout = Duration.ofMillis(timeoutMs);
    }

    public Mono<SessionValidationResponse> verify(
            String userId,
            String username,
            String roles,
            String permissions,
            String bankIds,
            String sessionId,
            String correlationId) {
        String timestamp = Long.toString(Instant.now().toEpochMilli());
        String nonce = UUID.randomUUID().toString();
        String query = "sessionId=" + sessionId + "&userId=" + userId;
        String signature = signer.sign("identity-service",
                "POST", "/internal/auth/sessions/validate", query, "identity-service",
                "api-gateway", timestamp, nonce, userId, username, roles, permissions,
                bankIds, sessionId, correlationId);

        return webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/internal/auth/sessions/validate")
                        .queryParam("sessionId", sessionId)
                        .queryParam("userId", userId)
                        .build())
                .header(HeaderConstants.USER_ID, userId)
                .header(HeaderConstants.USERNAME, username)
                .header(HeaderConstants.ROLES, roles)
                .header(HeaderConstants.PERMISSIONS, permissions)
                .header(HeaderConstants.BANK_IDS, bankIds)
                .header(HeaderConstants.SESSION_ID, sessionId)
                .header(HeaderConstants.CORRELATION_ID, correlationId)
                .header(HeaderConstants.CALLER_SERVICE, "api-gateway")
                .header(HeaderConstants.INTERNAL_TARGET, "identity-service")
                .header(HeaderConstants.INTERNAL_TIMESTAMP, timestamp)
                .header(HeaderConstants.INTERNAL_NONCE, nonce)
                .header(HeaderConstants.INTERNAL_SIGNATURE, signature)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<ApiResponse<SessionValidationResponse>>() {})
                .map(ApiResponse::getData)
                .timeout(timeout);
    }
}
