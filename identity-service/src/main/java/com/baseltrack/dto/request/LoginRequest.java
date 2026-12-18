package com.baseltrack.dto.request;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
/**
 * Models login data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record LoginRequest(@Schema(description="Employee ID used as the login username", example="EMP1001")
                           @NotBlank(message="Employee ID is required") String username,
                           @NotBlank(message="Password is required") String password) {}
