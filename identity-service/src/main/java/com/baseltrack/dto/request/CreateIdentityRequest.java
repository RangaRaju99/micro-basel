package com.baseltrack.dto.request;import jakarta.validation.constraints.*;/**
 * Models create identity data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record CreateIdentityRequest(@NotBlank(message="name is required")@Size(max=120,message="name must not exceed 120 characters")String name){}
