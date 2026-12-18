package com.baseltrack.dto.request;import jakarta.validation.constraints.*;/**
 * Models create ingestion data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record CreateIngestionRequest(@NotBlank(message="name is required")@Size(max=120,message="name must not exceed 120 characters")String name){}
