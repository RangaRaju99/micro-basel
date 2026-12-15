package com.baseltrack.dto.request;

import jakarta.validation.constraints.NotBlank;

/** Employee-supplied identity and single-use LOGIN code. */
public record AccessCodeLoginRequest(
        @NotBlank(message = "Employee ID is required") String employeeId,
        @NotBlank(message = "OTP is required") String otp) {
}
