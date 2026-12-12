package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.CalculationDependencyResponse;

import java.time.LocalDate;

public interface CalculationDependencyService {
    CalculationDependencyResponse dependencies(LocalDate reportingPeriod);
}
