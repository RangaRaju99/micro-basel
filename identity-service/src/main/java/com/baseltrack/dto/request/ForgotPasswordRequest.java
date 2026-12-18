package com.baseltrack.dto.request;
import jakarta.validation.constraints.NotBlank;

/**
 * Models forgot password data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ForgotPasswordRequest(
        @NotBlank(message = "Employee ID is required") String employeeId) {
}
