package com.baseltrack.dto.request;

import com.baseltrack.entity.AccessCodePurpose;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Selects an employee's unused codes for revocation by purpose. */
public record RevokeAccessCodesRequest(
        @NotBlank(message = "Employee ID is required") String employeeId,
        @NotNull(message = "OTP purpose is required") AccessCodePurpose purpose) {
}
