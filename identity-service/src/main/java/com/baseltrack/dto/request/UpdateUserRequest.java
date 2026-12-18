package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.util.List;
/**
 * Models update user data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record UpdateUserRequest(@Size(max=100) String firstName, @Size(max=100) String lastName,
 @Email String email, @Size(max=30) String mobileNumber, @Positive Long roleId,
 List<@NotNull @Positive Long> bankIds, @Size(max=30) String status) {}
