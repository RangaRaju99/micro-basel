package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.Map;
/**
 * Models audit export data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record AuditExportRequest(@NotBlank @Pattern(regexp="CSV|EXCEL|PDF") String exportFormat,
 Instant fromDate,Instant toDate,Map<String,String> filters) {}
