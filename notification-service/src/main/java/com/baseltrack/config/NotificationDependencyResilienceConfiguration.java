package com.baseltrack.config;

import com.baseltrack.exception.DownstreamServiceException;
import feign.FeignException;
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
import java.util.function.Predicate;

@Configuration
public class NotificationDependencyResilienceConfiguration {
    private static final Logger log = LoggerFactory.getLogger(NotificationDependencyResilienceConfiguration.class);
    private static final Predicate<Throwable> TRANSIENT_FAILURE = NotificationDependencyResilienceConfiguration::isTransient;

    @Bean
    CircuitBreaker notificationIdentityEligibilityCircuitBreaker(
            @Value("${resilience4j.circuitbreaker.instances.notificationIdentityEligibility.sliding-window-size:10}")
            int slidingWindowSize,
            @Value("${resilience4j.circuitbreaker.instances.notificationIdentityEligibility.minimum-number-of-calls:5}")
            int minimumNumberOfCalls,
            @Value("${resilience4j.circuitbreaker.instances.notificationIdentityEligibility.failure-rate-threshold:50}")
            float failureRateThreshold,
            @Value("${resilience4j.circuitbreaker.instances.notificationIdentityEligibility.wait-duration-in-open-state:15s}")
            Duration waitDuration) {
        CircuitBreaker breaker = CircuitBreaker.of("notificationIdentityEligibility",
                CircuitBreakerConfig.custom()
                        .slidingWindowSize(slidingWindowSize)
                        .minimumNumberOfCalls(minimumNumberOfCalls)
                        .failureRateThreshold(failureRateThreshold)
                        .waitDurationInOpenState(waitDuration)
                        .recordException(TRANSIENT_FAILURE)
                        .build());
        breaker.getEventPublisher().onStateTransition(event -> log.warn(
                "RESILIENCE_CIRCUIT_BREAKER_STATE name={} transition={}",
                event.getCircuitBreakerName(), event.getStateTransition()));
        return breaker;
    }

    @Bean
    Retry notificationIdentityEligibilityRetry(
            @Value("${resilience4j.retry.instances.notificationIdentityEligibility.max-attempts:2}")
            int maxAttempts,
            @Value("${resilience4j.retry.instances.notificationIdentityEligibility.wait-duration:250ms}")
            Duration waitDuration) {
        Retry retry = Retry.of("notificationIdentityEligibility", RetryConfig.custom()
                .maxAttempts(maxAttempts)
                .waitDuration(waitDuration)
                .retryOnException(TRANSIENT_FAILURE)
                .build());
        retry.getEventPublisher().onRetry(event -> log.warn(
                "RESILIENCE_RETRY name={} attempt={} errorType={}",
                event.getName(), event.getNumberOfRetryAttempts(),
                event.getLastThrowable().getClass().getSimpleName()));
        return retry;
    }

    private static boolean isTransient(Throwable failure) {
        if (failure instanceof RetryableException) {
            return true;
        }
        if (failure instanceof DownstreamServiceException downstream) {
            return downstream.retryable();
        }
        if (failure instanceof FeignException feignFailure) {
            int status = feignFailure.status();
            return status == 408 || status == 429 || status >= 500;
        }
        return false;
    }
}
