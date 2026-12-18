package com.baseltrack.config;

import feign.FeignException;
import feign.RetryableException;
import com.baseltrack.exception.DownstreamServiceException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.function.Predicate;

/**
 * Configures audit delivery resilience runtime behavior and integrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Configuration
@Slf4j
public class AuditDeliveryResilienceConfiguration {
    private static final Predicate<Throwable> TRANSIENT_REMOTE_FAILURE =
            failure -> failure instanceof RetryableException
                    || failure instanceof DownstreamServiceException downstream
                    && downstream.retryable()
                    || failure instanceof FeignException feignFailure
                    && (feignFailure.status() == 408
                    || feignFailure.status() == 429
                    || feignFailure.status() >= 500);

    @Bean
    CircuitBreaker identityConfigurationAuditCircuitBreaker(
            @Value("${resilience4j.circuitbreaker.instances.identityConfigurationAudit.sliding-window-size:10}")
            int slidingWindowSize,
            @Value("${resilience4j.circuitbreaker.instances.identityConfigurationAudit.minimum-number-of-calls:5}")
            int minimumNumberOfCalls,
            @Value("${resilience4j.circuitbreaker.instances.identityConfigurationAudit.failure-rate-threshold:50}")
            float failureRateThreshold,
            @Value("${resilience4j.circuitbreaker.instances.identityConfigurationAudit.wait-duration-in-open-state:10s}")
            Duration waitDuration,
            @Value("${resilience4j.circuitbreaker.instances.identityConfigurationAudit.permitted-number-of-calls-in-half-open-state:3}")
            int permittedCallsInHalfOpenState) {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(slidingWindowSize)
                .minimumNumberOfCalls(minimumNumberOfCalls)
                .failureRateThreshold(failureRateThreshold)
                .waitDurationInOpenState(waitDuration)
                .permittedNumberOfCallsInHalfOpenState(permittedCallsInHalfOpenState)
                .recordException(TRANSIENT_REMOTE_FAILURE)
                .build();
        CircuitBreaker breaker = CircuitBreaker.of("identityConfigurationAudit", config);
        breaker.getEventPublisher().onStateTransition(event -> log.warn(
                "RESILIENCE_CIRCUIT_BREAKER_STATE name={} transition={}",
                event.getCircuitBreakerName(), event.getStateTransition()));
        return breaker;
    }

    @Bean
    Retry identityConfigurationAuditRetry(
            @Value("${resilience4j.retry.instances.identityConfigurationAudit.max-attempts:3}")
            int maxAttempts,
            @Value("${resilience4j.retry.instances.identityConfigurationAudit.wait-duration:500ms}")
            Duration waitDuration) {
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(maxAttempts)
                .waitDuration(waitDuration)
                .retryOnException(TRANSIENT_REMOTE_FAILURE)
                .build();
        Retry retry = Retry.of("identityConfigurationAudit", config);
        retry.getEventPublisher().onRetry(event -> log.warn(
                "RESILIENCE_RETRY name={} attempt={} errorType={}",
                event.getName(), event.getNumberOfRetryAttempts(),
                event.getLastThrowable().getClass().getSimpleName()));
        return retry;
    }
}
