package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.util.List;
/**
 * Models bank access data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record BankAccessRequest(@NotEmpty List<@NotNull @Positive Long> bankIds) {}
