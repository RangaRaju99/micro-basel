package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CompareCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationComparisonResponse;

public interface CalculationComparisonService {
    CalculationComparisonResponse compare(CompareCalculationRequest request);
}
