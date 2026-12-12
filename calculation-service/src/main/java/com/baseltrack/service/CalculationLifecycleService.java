package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CancelCalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.RecalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.RetryCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationLifecycleResponse;

public interface CalculationLifecycleService {
    CalculationLifecycleResponse recalculate(Long calculationId, RecalculationRequest request);
    CalculationLifecycleResponse cancel(Long calculationId, CancelCalculationRequest request);
    CalculationLifecycleResponse retry(Long calculationId, RetryCalculationRequest request);
}
