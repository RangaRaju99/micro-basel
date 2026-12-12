package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.ProcessingStatisticsResponse;

import java.time.LocalDate;

public interface CalculationStatisticsService {
    ProcessingStatisticsResponse statistics(LocalDate from, LocalDate to);
}
