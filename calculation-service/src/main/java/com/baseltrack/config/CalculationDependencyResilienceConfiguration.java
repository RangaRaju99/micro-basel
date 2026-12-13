package com.baseltrack.config;

import com.baseltrack.exception.DownstreamServiceException;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class CalculationDependencyResilienceConfiguration {
    private static final Logger log = LoggerFactory.getLogger(CalculationDependencyResilienceConfiguration.class);

    @Bean
    CircuitBreaker reconciliationRiskInputsCircuitBreaker(
            @Value("${resilience4j.circuitbreaker.instances.reconciliationRiskInputs.sliding-window-size:10}")
            int slidingWindowSize,
            @Value("${resilience4j.circuitbreaker.instances.reconciliationRiskInputs.minimum-number-of-calls:5}")
            int minimumNumberOfCalls,
            @Value("${resilience4j.circuitbreaker.instances.reconciliationRiskInputs.failure-rate-threshold:50}")
            float failureRateThreshold,
            @Value("${resilience4j.circuitbreaker.instances.reconciliationRiskInputs.wait-duration-in-open-state:15s}")
            Duration waitDuration) {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(slidingWindowSize)
                .minimumNumberOfCalls(minimumNumberOfCalls)
                .failureRateThreshold(failureRateThreshold)
                .waitDurationInOpenState(waitDuration)
                .ignoreException(exception -> exception instanceof DownstreamServiceException downstream
                        && !downstream.retryable())
                .build();
        CircuitBreaker breaker = CircuitBreaker.of("reconciliationRiskInputs", config);
        breaker.getEventPublisher().onStateTransition(event -> log.warn(
                "RESILIENCE_CIRCUIT_BREAKER_STATE name={} transition={}",
                event.getCircuitBreakerName(), event.getStateTransition()));
        return breaker;
    }

    @Bean
    Retry reconciliationRiskInputsRetry(
            @Value("${resilience4j.retry.instances.reconciliationRiskInputs.max-attempts:3}")
            int maxAttempts,
            @Value("${resilience4j.retry.instances.reconciliationRiskInputs.wait-duration:300ms}")
            Duration waitDuration) {
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(maxAttempts)
                .waitDuration(waitDuration)
                .retryOnException(exception -> exception instanceof RetryableException
                        || exception instanceof DownstreamServiceException downstream && downstream.retryable())
                .build();
        Retry retry = Retry.of("reconciliationRiskInputs", config);
        retry.getEventPublisher().onRetry(event -> log.warn(
                "RESILIENCE_RETRY name={} attempt={} errorType={}",
                event.getName(), event.getNumberOfRetryAttempts(),
                event.getLastThrowable().getClass().getSimpleName()));
        return retry;
    }
}
