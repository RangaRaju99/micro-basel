package com.baseltrack.dto.response;
import java.util.List;
/**
 * Models health check data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record HealthCheckResponse(String configurationHealthStatus,List<String> missingConfigurations,
 List<String> invalidConfigurations) {}
