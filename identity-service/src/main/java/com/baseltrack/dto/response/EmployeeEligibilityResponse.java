package com.baseltrack.dto.response;

public record EmployeeEligibilityResponse(
        boolean eligible,
        String status,
        String employeeId,
        String role,
        String reason) {
}
