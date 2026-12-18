package com.baseltrack.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;

/**
 * Configures session verification resilience runtime behavior and integrations.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Configuration
@Slf4j
public class SessionVerificationResilienceConfiguration {

    @Bean
    CircuitBreaker sessionVerificationCircuitBreaker(
            @Value("${resilience4j.circuitbreaker.instances.sessionVerification.sliding-window-size:10}")
            int slidingWindowSize,
            @Value("${resilience4j.circuitbreaker.instances.sessionVerification.minimum-number-of-calls:5}")
            int minimumNumberOfCalls,
            @Value("${resilience4j.circuitbreaker.instances.sessionVerification.failure-rate-threshold:50}")
            float failureRateThreshold,
            @Value("${resilience4j.circuitbreaker.instances.sessionVerification.wait-duration-in-open-state:15s}")
            Duration waitDuration) {
        CircuitBreaker breaker = CircuitBreaker.of("sessionVerification",
                CircuitBreakerConfig.custom()
                        .slidingWindowSize(slidingWindowSize)
                        .minimumNumberOfCalls(minimumNumberOfCalls)
                        .failureRateThreshold(failureRateThreshold)
                        .waitDurationInOpenState(waitDuration)
                        .recordException(SessionVerificationResilienceConfiguration::isTransient)
                        .build());
        breaker.getEventPublisher().onStateTransition(event -> log.warn(
                "RESILIENCE_CIRCUIT_BREAKER_STATE name={} transition={}",
                event.getCircuitBreakerName(), event.getStateTransition()));
        return breaker;
    }

    public static boolean isTransient(Throwable failure) {
        if (failure instanceof WebClientRequestException
                || failure instanceof java.util.concurrent.TimeoutException) {
            return true;
        }
        if (failure instanceof WebClientResponseException responseFailure) {
            int status = responseFailure.getStatusCode().value();
            return status == 408 || status == 429 || status >= 500;
        }
        return false;
    }
}
