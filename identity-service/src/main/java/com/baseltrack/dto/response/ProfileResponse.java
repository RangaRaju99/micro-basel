package com.baseltrack.dto.response;
/**
 * Models profile data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ProfileResponse(Long userId,String username,String firstName,String lastName,String email,String mobileNumber) {}
