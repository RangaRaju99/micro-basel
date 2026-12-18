package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
/**
 * Models bank data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record BankRequest(@NotBlank @Size(max=30) String bankCode,
 @NotBlank @Size(max=255) String bankName,
 @NotBlank @Size(max=100) String country,
 @NotBlank @Size(max=30) String status) {}
