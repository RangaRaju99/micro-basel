package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models source system update data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record SourceSystemUpdateRequest(@NotBlank @Size(max=200) String sourceSystemName,
 @Size(max=100) String sourceType,@Size(max=1000) String description,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status){}
