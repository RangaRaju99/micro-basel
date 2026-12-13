package com.baseltrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record EmployeeEligibilityRequest(
        @NotBlank(message = "Employee ID is required") String employeeId,
        @Positive(message = "Bank ID must be positive") Long bankId,
        @NotBlank(message = "Required role is required") String requiredRole,
        @NotBlank(message = "Required permission is required") String requiredPermission,
        @NotBlank(message = "Operation is required") String operation) {
}
