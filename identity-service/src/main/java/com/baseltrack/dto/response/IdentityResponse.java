package com.baseltrack.dto.response;import java.time.Instant;/**
 * Models identity data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record IdentityResponse(Long id,String name,String status,Instant createdAt){}
