package com.baseltrack.dto.request;

import jakarta.validation.constraints.NotBlank;

/** Employee-supplied identity and PASSWORD_RESET code.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record VerifyPasswordResetOtpRequest(
        @NotBlank(message = "Employee ID is required") String employeeId,
        @NotBlank(message = "OTP is required") String otp) {
}
