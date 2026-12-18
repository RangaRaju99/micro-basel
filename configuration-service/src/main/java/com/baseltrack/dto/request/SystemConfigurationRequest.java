package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models system configuration data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record SystemConfigurationRequest(@NotBlank @Size(max=200) String configKey,
 @NotBlank @Size(max=10000) String configValue,
 @Positive Long moduleId,
 @Size(max=500) String description) {}
