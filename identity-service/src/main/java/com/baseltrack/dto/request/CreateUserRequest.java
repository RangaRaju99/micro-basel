package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.util.List;
/**
 * Models create user data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record CreateUserRequest(@NotBlank @Size(max=100) String username,
 @NotBlank @Size(max=100) String firstName, @NotBlank @Size(max=100) String lastName,
 @NotBlank @Email String email, @Size(max=30) String mobileNumber,
 @NotNull @Positive Long roleId, @NotEmpty List<@NotNull @Positive Long> bankIds,
 @NotBlank String status) {}
