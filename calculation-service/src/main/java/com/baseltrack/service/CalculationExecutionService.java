package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.FullCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationExecutionResponse;

/**
 * Defines or coordinates calculation execution business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationExecutionService {
    CalculationExecutionResponse executeFull(FullCalculationRequest request);
}
