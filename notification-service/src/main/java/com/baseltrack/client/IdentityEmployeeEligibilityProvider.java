package com.baseltrack.client;

import com.baseltrack.response.ApiResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Integrates with identity employee eligibility provider service operations.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Encapsulates the outbound service contract and request behavior.
 */
@Component
@Slf4j
public class IdentityEmployeeEligibilityProvider {
    private final IdentityEmployeeEligibilityClient client;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public IdentityEmployeeEligibilityProvider(
            IdentityEmployeeEligibilityClient client,
            @Qualifier("notificationIdentityEligibilityCircuitBreaker") CircuitBreaker circuitBreaker,
            @Qualifier("notificationIdentityEligibilityRetry") Retry retry) {
        this.client = client;
        this.circuitBreaker = circuitBreaker;
        this.retry = retry;
    }

    public IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse check(
            String employeeId, Long bankId, String requiredRole,
            String requiredPermission, String operation) {
        if (employeeId == null || employeeId.isBlank()
                || bankId == null || bankId <= 0
                || requiredRole == null || requiredRole.isBlank()
                || requiredPermission == null || requiredPermission.isBlank()) {
            return blocked(employeeId, "INCOMPLETE_ELIGIBILITY_REQUEST");
        }
        try {
            ApiResponse<IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse> response =
                    circuitBreaker.executeSupplier(() -> retry.executeSupplier(() ->
                            client.check(new IdentityEmployeeEligibilityClient.EmployeeEligibilityRequest(
                                    employeeId, bankId, requiredRole, requiredPermission, operation))));
            if (response == null || !response.isSuccess() || response.getData() == null) {
                return blocked(employeeId, "IDENTITY_PROVIDER_INVALID_RESPONSE");
            }
            if (!response.getData().eligible()
                    || !"ELIGIBLE".equalsIgnoreCase(response.getData().status())) {
                return response.getData();
            }
            return response.getData();
        } catch (RuntimeException exception) {
            log.warn("DEPENDENCY_RESULT caller=notification-service target=identity-service operation=employee-eligibility outcome=BLOCKED reason={} traceId={}",
                    exception instanceof CallNotPermittedException
                            ? "CIRCUIT_OPEN" : "DEPENDENCY_UNAVAILABLE",
                    org.slf4j.MDC.get("traceId"));
            return blocked(employeeId, "IDENTITY_PROVIDER_UNAVAILABLE");
        }
    }

    private IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse blocked(
            String employeeId, String reason) {
        return new IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse(
                false, "BLOCKED", employeeId, null, reason);
    }
}
