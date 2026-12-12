package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.CapitalSummaryResponse;
import com.baseltrack.dto.response.CalculationResponses.LeverageSummaryResponse;
import com.baseltrack.dto.response.CalculationResponses.LiquiditySummaryResponse;
import com.baseltrack.dto.response.CalculationResponses.RwaExposureListResponse;
import com.baseltrack.dto.response.CalculationResponses.RwaSummaryResponse;

public interface CalculationSummaryService {
    RwaSummaryResponse rwaSummary();
    RwaExposureListResponse rwaExposures();
    CapitalSummaryResponse capitalSummary();
    LiquiditySummaryResponse liquiditySummary();
    LeverageSummaryResponse leverageSummary();
}
