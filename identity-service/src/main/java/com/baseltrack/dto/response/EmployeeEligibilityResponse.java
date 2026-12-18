package com.baseltrack.dto.response;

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
public record EmployeeEligibilityResponse(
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
