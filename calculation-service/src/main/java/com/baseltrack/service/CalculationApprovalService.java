package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CalculationApprovalRequest;
import com.baseltrack.dto.request.CalculationRequests.CalculationRejectionRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationApprovalResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationRejectionResponse;

/**
 * Defines or coordinates calculation approval business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationApprovalService {
    CalculationApprovalResponse approve(Long calculationId, CalculationApprovalRequest request);
    CalculationRejectionResponse reject(Long calculationId, CalculationRejectionRequest request);
}
