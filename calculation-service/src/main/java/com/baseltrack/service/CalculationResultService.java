package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.CalculationDetailsResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationListResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationStatusResponse;

import java.time.LocalDate;

public interface CalculationResultService {
    CalculationDetailsResponse get(Long calculationId);
    CalculationListResponse list(LocalDate reportingPeriod, String calculationType, String status, int page, int size, String sortBy, String sortDirection);
    CalculationStatusResponse status(Long calculationId);
}
