package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.LiquidityCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.LiquidityCalculationResponse;

/**
 * Defines or coordinates liquidity calculation business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface LiquidityCalculationService {
    LiquidityCalculationResponse execute(LiquidityCalculationRequest request);
}
