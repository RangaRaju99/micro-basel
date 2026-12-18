package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CalculationExportRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationExportResponse;

/**
 * Defines or coordinates calculation export business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationExportService {
    CalculationExportResponse export(CalculationExportRequest request);
}
