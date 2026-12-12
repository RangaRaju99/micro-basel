package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.FullCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationExecutionResponse;

public interface CalculationExecutionService {
    CalculationExecutionResponse executeFull(FullCalculationRequest request);
}
