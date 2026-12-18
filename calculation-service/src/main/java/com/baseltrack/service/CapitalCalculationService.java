package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CapitalCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CapitalCalculationResponse;

/**
 * Defines or coordinates capital calculation business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CapitalCalculationService {
    CapitalCalculationResponse execute(CapitalCalculationRequest request);
}
