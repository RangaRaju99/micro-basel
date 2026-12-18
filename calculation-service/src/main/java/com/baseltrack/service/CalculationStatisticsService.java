package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.ProcessingStatisticsResponse;

import java.time.LocalDate;

/**
 * Defines or coordinates calculation statistics business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationStatisticsService {
    ProcessingStatisticsResponse statistics(LocalDate from, LocalDate to);
}
