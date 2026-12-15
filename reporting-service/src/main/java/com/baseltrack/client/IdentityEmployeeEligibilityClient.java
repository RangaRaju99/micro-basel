package com.baseltrack.client;

import com.baseltrack.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "identity-service")
public interface IdentityEmployeeEligibilityClient {
    @PostMapping("/internal/employees/eligibility")
    ApiResponse<EmployeeEligibilityResponse> check(
            @RequestBody EmployeeEligibilityRequest request);

    record EmployeeEligibilityRequest(
            String employeeId,
            Long bankId,
            String requiredRole,
            String requiredPermission,
            String operation) {
    }

    record EmployeeEligibilityResponse(
            boolean eligible,
            String status,
            String employeeId,
            String role,
            String reason,
            Long userId) {
        public EmployeeEligibilityResponse(
                boolean eligible, String status, String employeeId, String role, String reason) {
            this(eligible, status, employeeId, role, reason, null);
        }
    }
}
