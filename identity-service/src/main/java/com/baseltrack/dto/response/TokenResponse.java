package com.baseltrack.dto.response;
/**
 * Models token data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record TokenResponse(String accessToken,String refreshToken) {}
