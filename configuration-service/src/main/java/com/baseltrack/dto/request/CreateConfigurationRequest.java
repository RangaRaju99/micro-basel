package com.baseltrack.dto.request;import jakarta.validation.constraints.*;/**
 * Models create configuration data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record CreateConfigurationRequest(@NotBlank(message="name is required")@Size(max=120,message="name must not exceed 120 characters")String name){}
