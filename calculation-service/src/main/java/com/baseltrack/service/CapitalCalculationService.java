package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CapitalCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CapitalCalculationResponse;

public interface CapitalCalculationService {
    CapitalCalculationResponse execute(CapitalCalculationRequest request);
}
