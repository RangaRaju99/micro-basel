package com.baseltrack.client;

import com.baseltrack.response.ApiResponse;
import com.baseltrack.exception.DownstreamServiceException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import java.time.Duration;

@ExtendWith(MockitoExtension.class)
class IdentityEmployeeEligibilityProviderTest {
    @Mock IdentityEmployeeEligibilityClient client;

    @Test
    void acceptsEligibleEmployee() {
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse data =
                new IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse(
                        true, "ELIGIBLE", "EMP1006", "Risk Analyst", "Eligible", 106L);
        when(client.check(org.mockito.ArgumentMatchers.any())).thenReturn(
                new ApiResponse<>(true, "ok", "OPERATION_COMPLETED", data, null, 200, null, null, null));

        IdentityEmployeeEligibilityProvider provider = provider(noRetry());
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse result =
                provider.check("EMP1006", 1L, "Risk Analyst", "CALCULATION_READ", "Calculation review");

        assertTrue(result.eligible());
    }

    @Test
    void blocksUnavailableIdentityProvider() {
        when(client.check(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new RuntimeException("Identity unavailable"));

        IdentityEmployeeEligibilityProvider provider = provider(noRetry());
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse result =
                provider.check("EMP1006", 1L, "Risk Analyst", "CALCULATION_READ", "Calculation review");

        assertFalse(result.eligible());
        assertTrue(result.reason().contains("UNAVAILABLE"));
    }

    @Test
    void rejectsIncompleteRequest() {
        IdentityEmployeeEligibilityProvider provider = provider(noRetry());
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse result =
                provider.check(null, null, null, null, null);

        assertFalse(result.eligible());
        assertTrue(result.reason().contains("INCOMPLETE"));
    }

    @Test
    void retriesTransientIdentityFailureAndReturnsEligibility() {
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse data =
                new IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse(
                        true, "ELIGIBLE", "EMP1006", "Risk Analyst", "Eligible", 106L);
        when(client.check(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new DownstreamServiceException("unavailable", 503))
                .thenReturn(new ApiResponse<>(true, "ok", "OPERATION_COMPLETED", data,
                        null, 200, null, null, null));
        Retry retry = Retry.of("test", RetryConfig.custom()
                .maxAttempts(2)
                .waitDuration(Duration.ofMillis(1))
                .retryOnException(failure -> failure instanceof DownstreamServiceException downstream
                        && downstream.retryable())
                .build());

        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse result =
                provider(retry).check("EMP1006", 1L, "Risk Analyst", "CALCULATION_READ", "Calculation review");

        assertTrue(result.eligible());
    }

    @Test
    void rejectsEligibleIdentityResponseWithoutNumericUserId() {
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse data =
                new IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse(
                        true, "ELIGIBLE", "EMP1006", "Risk Analyst", "Eligible", null);
        when(client.check(org.mockito.ArgumentMatchers.any())).thenReturn(
                new ApiResponse<>(true, "ok", "OPERATION_COMPLETED", data, null, 200, null, null, null));

        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse result =
                provider(noRetry()).check(
                        "EMP1006", 1L, "Risk Analyst", "CALCULATION_READ", "Calculation review");

        assertFalse(result.eligible());
        assertTrue(result.reason().contains("MISSING_USER_ID"));
    }

    @Test
    void rejectsEligibleResponseForDifferentEmployeeOrRole() {
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse data =
                new IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse(
                        true, "ELIGIBLE", "EMP9999", "Risk Analyst", "Eligible", 999L);
        when(client.check(org.mockito.ArgumentMatchers.any())).thenReturn(
                new ApiResponse<>(true, "ok", "OPERATION_COMPLETED", data, null, 200, null, null, null));

        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse result =
                provider(noRetry()).check(
                        "EMP1006", 1L, "Risk Analyst", "CALCULATION_READ", "Calculation review");

        assertFalse(result.eligible());
        assertTrue(result.reason().contains("INCONSISTENT_IDENTITY"));
    }

    private IdentityEmployeeEligibilityProvider provider(Retry retry) {
        return new IdentityEmployeeEligibilityProvider(
                client, CircuitBreaker.ofDefaults("test"), retry);
    }

    private static Retry noRetry() {
        return Retry.of("test-no-retry", RetryConfig.custom().maxAttempts(1).build());
    }
}
