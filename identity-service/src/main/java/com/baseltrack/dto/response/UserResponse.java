package com.baseltrack.dto.response;
import java.time.Instant;
/**
 * Models user data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record UserResponse(Long userId,String username,String firstName,String lastName,String email,
 String mobileNumber,String status,Instant createdAt) {}
