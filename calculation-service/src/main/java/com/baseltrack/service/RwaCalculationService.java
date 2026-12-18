package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.RwaCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.RwaCalculationResponse;

/**
 * Defines or coordinates rwa calculation business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface RwaCalculationService {
    RwaCalculationResponse execute(RwaCalculationRequest request);
}
