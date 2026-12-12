package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.LeverageCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.LeverageCalculationResponse;

public interface LeverageCalculationService {
    LeverageCalculationResponse execute(LeverageCalculationRequest request);
}
