package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.LeverageCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.LeverageCalculationResponse;

/**
 * Defines or coordinates leverage calculation business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface LeverageCalculationService {
    LeverageCalculationResponse execute(LeverageCalculationRequest request);
}
