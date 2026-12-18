package com.baseltrack.repository;

/**
 * Provides persistence access for module wise count projection records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ModuleWiseCountProjection {
    String getModule();
    Long getTotalRuns();
    Long getCompletedRuns();
    Long getFailedRuns();
}
