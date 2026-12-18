package com.baseltrack.dto.request;
import jakarta.validation.constraints.NotBlank;
/**
 * Models change password data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ChangePasswordRequest(@NotBlank(message="Old password is required") String oldPassword,
                                    @NotBlank(message="New password is required") String newPassword,
                                    @NotBlank(message="Password confirmation is required") String confirmPassword) {}
