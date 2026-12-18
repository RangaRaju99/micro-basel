package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models validate submission data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ValidateSubmissionRequest(@NotBlank @Pattern(regexp="STRUCTURAL|CSV_STRUCTURE") String validationType){}
