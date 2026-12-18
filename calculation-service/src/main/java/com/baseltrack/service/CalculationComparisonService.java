package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CompareCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationComparisonResponse;

/**
 * Defines or coordinates calculation comparison business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationComparisonService {
    CalculationComparisonResponse compare(CompareCalculationRequest request);
}
