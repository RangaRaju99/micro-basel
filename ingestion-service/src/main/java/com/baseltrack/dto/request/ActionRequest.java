package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models action data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ActionRequest(@NotBlank @Size(max=1000) String remarks){}
