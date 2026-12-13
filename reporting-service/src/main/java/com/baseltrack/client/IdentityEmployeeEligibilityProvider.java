package com.baseltrack.client;

import com.baseltrack.response.ApiResponse;
import feign.FeignException;
import org.springframework.stereotype.Component;

@Component
public class IdentityEmployeeEligibilityProvider {
    private final IdentityEmployeeEligibilityClient client;

    public IdentityEmployeeEligibilityProvider(IdentityEmployeeEligibilityClient client) {
        this.client = client;
    }

    public IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse check(
            String employeeId,
            Long bankId,
            String requiredRole,
            String requiredPermission,
            String operation) {
        if (employeeId == null || employeeId.isBlank()
                || bankId == null || bankId <= 0
                || requiredRole == null || requiredRole.isBlank()
                || requiredPermission == null || requiredPermission.isBlank()) {
            return blocked(employeeId, "INCOMPLETE_ELIGIBILITY_REQUEST");
        }
        try {
            ApiResponse<IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse> response =
                    client.check(new IdentityEmployeeEligibilityClient.EmployeeEligibilityRequest(
                            employeeId, bankId, requiredRole, requiredPermission, operation));
            if (response == null || !response.isSuccess() || response.getData() == null) {
                return blocked(employeeId, "IDENTITY_PROVIDER_INVALID_RESPONSE");
            }
            IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse data = response.getData();
            if (!data.eligible()) {
                return data;
            }
            if (!"ELIGIBLE".equalsIgnoreCase(data.status())) {
                return blocked(employeeId, "IDENTITY_PROVIDER_INCONSISTENT_STATUS");
            }
            return data;
        } catch (RuntimeException exception) {
            return blocked(employeeId, "IDENTITY_PROVIDER_UNAVAILABLE");
        }
    }

    private IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse blocked(
            String employeeId, String reason) {
        return new IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse(
                false, "BLOCKED", employeeId, null, reason);
    }
}
