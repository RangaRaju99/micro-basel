package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.FailedCalculationsResponse;

/**
 * Defines or coordinates calculation failed result business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationFailedResultService {
    FailedCalculationsResponse failed(int page, int size, String sortBy, String sortDirection);
}
