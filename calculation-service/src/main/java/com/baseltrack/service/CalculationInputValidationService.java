package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CalculationInputValidationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationInputValidationResponse;

/**
 * Defines or coordinates calculation input validation business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationInputValidationService {
    CalculationInputValidationResponse validate(CalculationInputValidationRequest request);
}
