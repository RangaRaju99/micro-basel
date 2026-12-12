package com.baseltrack.config;

import com.baseltrack.exception.DownstreamServiceException;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class CalculationDependencyResilienceConfiguration {
    @Bean
    CircuitBreaker reconciliationRiskInputsCircuitBreaker() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(15))
                .ignoreException(exception -> exception instanceof DownstreamServiceException downstream
                        && !downstream.retryable())
                .build();
        return CircuitBreaker.of("reconciliationRiskInputs", config);
    }

    @Bean
    Retry reconciliationRiskInputsRetry() {
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(300))
                .retryOnException(exception -> exception instanceof RetryableException
                        || exception instanceof DownstreamServiceException downstream && downstream.retryable())
                .build();
        return Retry.of("reconciliationRiskInputs", config);
    }
}
