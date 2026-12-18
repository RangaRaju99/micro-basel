package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.util.Map;
/**
 * Models audit trail data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record AuditTrailRequest(@NotBlank @Size(max=100) String moduleName,
 @NotBlank @Size(max=100) String action,
 @NotBlank @Size(max=150) String entityName,
 @NotBlank @Size(max=150) String entityId,
 Map<String,Object> oldValue,
 Map<String,Object> newValue) {}
