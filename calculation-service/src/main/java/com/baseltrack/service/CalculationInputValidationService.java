package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CalculationInputValidationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationInputValidationResponse;

public interface CalculationInputValidationService {
    CalculationInputValidationResponse validate(CalculationInputValidationRequest request);
}
