package com.baseltrack.dto.request;

import jakarta.validation.constraints.NotBlank;

/** Employee-supplied identity and PASSWORD_RESET code. */
public record VerifyPasswordResetOtpRequest(
        @NotBlank(message = "Employee ID is required") String employeeId,
        @NotBlank(message = "OTP is required") String otp) {
}
