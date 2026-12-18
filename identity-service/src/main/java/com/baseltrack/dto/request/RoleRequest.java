package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.util.List;
/**
 * Models role data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record RoleRequest(@NotBlank @Size(max=100) String roleName,
 @Size(max=500) String roleDescription,
 @NotEmpty List<@NotBlank String> permissions) {}
