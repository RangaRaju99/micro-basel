package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.CapitalSummaryResponse;
import com.baseltrack.dto.response.CalculationResponses.LeverageSummaryResponse;
import com.baseltrack.dto.response.CalculationResponses.LiquiditySummaryResponse;
import com.baseltrack.dto.response.CalculationResponses.RwaExposureListResponse;
import com.baseltrack.dto.response.CalculationResponses.RwaSummaryResponse;

/**
 * Defines or coordinates calculation summary business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationSummaryService {
    RwaSummaryResponse rwaSummary();
    RwaExposureListResponse rwaExposures();
    CapitalSummaryResponse capitalSummary();
    LiquiditySummaryResponse liquiditySummary();
    LeverageSummaryResponse leverageSummary();
}
