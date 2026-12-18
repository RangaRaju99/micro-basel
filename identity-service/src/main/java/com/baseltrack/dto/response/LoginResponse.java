package com.baseltrack.dto.response;
import java.time.Instant; import java.util.List;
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
public record LoginResponse(String accessToken,String refreshToken,Long userId,String username,
 String role,List<String> bankAccess,Instant loginTime) {}
