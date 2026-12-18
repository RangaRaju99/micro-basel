package com.baseltrack.client;

import com.baseltrack.dto.response.SessionValidationResponse;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.config.SessionVerificationResilienceConfiguration;
import com.baseltrack.security.TargetedInternalRequestSigner;
import com.baseltrack.util.HeaderConstants;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Integrates with session verification service operations.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Encapsulates the outbound service contract and request behavior.
 */
@Component
@Slf4j
public class SessionVerificationClient {
    private static final ParameterizedTypeReference<ApiResponse<SessionValidationResponse>> RESPONSE_TYPE =
            new ParameterizedTypeReference<>() {};

    private final WebClient webClient;
    private final TargetedInternalRequestSigner signer;
    private final CircuitBreaker circuitBreaker;
    private final Duration timeout;

    public SessionVerificationClient(
            @Value("${gateway.session-verification-url:http://identity-service}") String baseUrl,
            TargetedInternalRequestSigner signer,
            WebClient.Builder webClientBuilder,
            CircuitBreaker sessionVerificationCircuitBreaker,
            @Value("${gateway.session-verification.timeout-ms:3000}") long timeoutMs) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.signer = signer;
        this.circuitBreaker = sessionVerificationCircuitBreaker;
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
        return Mono.defer(() -> verifyOnce(
                        userId, username, roles, permissions, bankIds, sessionId, correlationId))
                .retryWhen(Retry.fixedDelay(1, Duration.ofMillis(200))
                        .filter(SessionVerificationResilienceConfiguration::isTransient)
                        .doBeforeRetry(retry -> log.warn(
                                "RESILIENCE_RETRY name=sessionVerification attempt={} errorType={} traceId={}",
                                retry.totalRetries() + 1,
                                retry.failure().getClass().getSimpleName(),
                                correlationId))
                        .onRetryExhaustedThrow((spec, signal) -> signal.failure()))
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker));
    }

    private Mono<SessionValidationResponse> verifyOnce(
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
        long startedAt = System.nanoTime();
        log.debug("DEPENDENCY_CALL_STARTED caller=api-gateway target=identity-service method=POST path=/internal/auth/sessions/validate traceId={}",
                correlationId);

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
                .toEntity(RESPONSE_TYPE)
                .map(response -> {
                    log.info("DEPENDENCY_CALL_COMPLETED caller=api-gateway target=identity-service method=POST path=/internal/auth/sessions/validate status={} outcome=RESPONSE durationMs={} traceId={}",
                            response.getStatusCode().value(),
                            (System.nanoTime() - startedAt) / 1_000_000, correlationId);
                    ApiResponse<SessionValidationResponse> body = response.getBody();
                    if (body == null || body.getData() == null) {
                        throw new IllegalStateException("Identity session verification returned an empty response");
                    }
                    return body.getData();
                })
                .timeout(timeout)
                .doOnError(failure -> log.warn(
                        "DEPENDENCY_CALL_FAILED caller=api-gateway target=identity-service method=POST path=/internal/auth/sessions/validate status={} errorType={} durationMs={} traceId={}",
                        status(failure), failure.getClass().getSimpleName(),
                        (System.nanoTime() - startedAt) / 1_000_000, correlationId));
    }

    private static int status(Throwable failure) {
        return failure instanceof org.springframework.web.reactive.function.client.WebClientResponseException responseFailure
                ? responseFailure.getStatusCode().value() : 0;
    }
}
