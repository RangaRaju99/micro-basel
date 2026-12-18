package com.baseltrack.dto.request;import jakarta.validation.constraints.*;/**
 * Models create notification data exchanged by the application.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record CreateNotificationRequest(@NotBlank(message="name is required")@Size(max=120,message="name must not exceed 120 characters")String name){}
