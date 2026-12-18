package com.baseltrack.dto.response;
import java.util.Map;
/**
 * Models configuration dashboard data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record ConfigurationDashboardResponse(long totalConfigurations,long activeConfigurations,
 Map<String,Long> moduleWiseConfigurations) {}
