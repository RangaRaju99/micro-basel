package com.baseltrack.dto.request;
import jakarta.validation.constraints.Size;
import java.util.Map;
/** Flexible validated command envelope used where the detailed regulatory DTO is operation-specific.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record RegulatoryCommandRequest(
        @Size(max=10000, message="Remarks must not exceed 10000 characters") String remarks,
        @Size(max=1000, message="Request data must not contain more than 1000 fields")
        Map<String,Object> data) {}
