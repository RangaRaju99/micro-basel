package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CancelCalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.RecalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.RetryCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationLifecycleResponse;

/**
 * Defines or coordinates calculation lifecycle business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationLifecycleService {
    CalculationLifecycleResponse recalculate(Long calculationId, RecalculationRequest request);
    CalculationLifecycleResponse cancel(Long calculationId, CancelCalculationRequest request);
    CalculationLifecycleResponse retry(Long calculationId, RetryCalculationRequest request);
}
