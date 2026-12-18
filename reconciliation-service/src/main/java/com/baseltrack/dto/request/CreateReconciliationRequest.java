package com.baseltrack.dto.request;import jakarta.validation.constraints.*;/**
 * Models create reconciliation data exchanged by the application.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record CreateReconciliationRequest(@NotBlank(message="name is required")@Size(max=120,message="name must not exceed 120 characters")String name){}
