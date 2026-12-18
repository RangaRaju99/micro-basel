package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.CalculationAuditResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationHistoryResponse;

/**
 * Defines or coordinates calculation history business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationHistoryService {
    CalculationAuditResponse audit(Long calculationId);
    CalculationHistoryResponse history();
}
