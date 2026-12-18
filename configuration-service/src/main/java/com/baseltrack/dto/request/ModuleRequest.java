package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models module data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ModuleRequest(@NotBlank @Size(max=100) String moduleCode,
 @NotBlank @Size(max=200) String moduleName,
 @Size(max=500) String moduleDescription,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status) {}
