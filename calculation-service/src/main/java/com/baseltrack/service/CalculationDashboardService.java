package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.CalculationDashboardResponse;

/**
 * Defines or coordinates calculation dashboard business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationDashboardService {
    CalculationDashboardResponse dashboard();
}
