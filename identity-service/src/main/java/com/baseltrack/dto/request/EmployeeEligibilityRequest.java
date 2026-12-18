package com.baseltrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/**
 * Models employee eligibility data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record EmployeeEligibilityRequest(
        @NotBlank(message = "Employee ID is required") String employeeId,
        @Positive(message = "Bank ID must be positive") Long bankId,
        @NotBlank(message = "Required role is required") String requiredRole,
        @NotBlank(message = "Required permission is required") String requiredPermission,
        @NotBlank(message = "Operation is required") String operation) {
}
