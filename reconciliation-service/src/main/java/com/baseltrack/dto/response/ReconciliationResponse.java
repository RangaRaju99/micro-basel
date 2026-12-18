package com.baseltrack.dto.response;import java.time.Instant;/**
 * Models reconciliation data exchanged by the application.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ReconciliationResponse(Long id,String name,String status,Instant createdAt){}
