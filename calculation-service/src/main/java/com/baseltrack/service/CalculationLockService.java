package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CalculationLockRequest;
import com.baseltrack.dto.request.CalculationRequests.CalculationUnlockRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationLockResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationUnlockResponse;

/**
 * Defines or coordinates calculation lock business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationLockService {
    CalculationLockResponse lock(Long calculationId, CalculationLockRequest request);
    CalculationUnlockResponse unlock(Long calculationId, CalculationUnlockRequest request);
}
