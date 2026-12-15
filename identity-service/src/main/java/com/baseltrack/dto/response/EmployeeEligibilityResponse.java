package com.baseltrack.dto.response;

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
