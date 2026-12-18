package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.CalculationDependencyResponse;

import java.time.LocalDate;

/**
 * Defines or coordinates calculation dependency business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationDependencyService {
    CalculationDependencyResponse dependencies(LocalDate reportingPeriod);
}
