package com.baseltrack.dto.request;

import com.baseltrack.entity.AccessCodePurpose;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Parameters for an administrator-authorized OTP batch issuance.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record GenerateAccessCodeBatchRequest(
        @NotBlank(message = "Employee ID is required") String employeeId,
        @NotNull(message = "OTP purpose is required") AccessCodePurpose purpose,
        @Min(value = 1, message = "A batch must contain at least one OTP")
        @Max(value = 100, message = "A batch cannot contain more than one hundred OTPs") int count,
        boolean revokePreviousUnused) {
}
