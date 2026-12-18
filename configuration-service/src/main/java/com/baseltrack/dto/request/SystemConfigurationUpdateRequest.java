package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models system configuration update data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record SystemConfigurationUpdateRequest(@NotBlank @Size(max=10000) String configValue,
 @Size(max=500) String description) {}
