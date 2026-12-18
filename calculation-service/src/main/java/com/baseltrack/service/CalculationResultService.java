package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.CalculationDetailsResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationListResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationStatusResponse;

import java.time.LocalDate;

/**
 * Defines or coordinates calculation result business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationResultService {
    CalculationDetailsResponse get(Long calculationId);
    CalculationListResponse list(LocalDate reportingPeriod, String calculationType, String status, int page, int size, String sortBy, String sortDirection);
    CalculationStatusResponse status(Long calculationId);
}
