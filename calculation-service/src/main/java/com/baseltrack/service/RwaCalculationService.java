package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.RwaCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.RwaCalculationResponse;

public interface RwaCalculationService {
    RwaCalculationResponse execute(RwaCalculationRequest request);
}
