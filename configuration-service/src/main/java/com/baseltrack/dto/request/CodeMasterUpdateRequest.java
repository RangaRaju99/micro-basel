package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models code master update data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record CodeMasterUpdateRequest(@NotBlank @Size(max=100) String codeValue,
 @Size(max=500) String codeDescription,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status) {}
