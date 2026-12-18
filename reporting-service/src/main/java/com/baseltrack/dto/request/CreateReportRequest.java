package com.baseltrack.dto.request;import jakarta.validation.constraints.*;/**
 * Models create report data exchanged by the application.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record CreateReportRequest(@NotBlank(message="name is required")@Size(max=120,message="name must not exceed 120 characters")String name){}
