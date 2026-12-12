package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.LiquidityCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.LiquidityCalculationResponse;

public interface LiquidityCalculationService {
    LiquidityCalculationResponse execute(LiquidityCalculationRequest request);
}
