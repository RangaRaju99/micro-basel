package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models module update data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ModuleUpdateRequest(@NotBlank @Size(max=200) String moduleName,
 @Size(max=500) String moduleDescription,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status) {}
