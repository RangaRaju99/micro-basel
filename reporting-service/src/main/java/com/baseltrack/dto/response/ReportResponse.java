package com.baseltrack.dto.response;import java.time.Instant;/**
 * Models report data exchanged by the application.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ReportResponse(Long id,String name,String status,Instant createdAt){}
