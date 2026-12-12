package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CalculationLockRequest;
import com.baseltrack.dto.request.CalculationRequests.CalculationUnlockRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationLockResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationUnlockResponse;

public interface CalculationLockService {
    CalculationLockResponse lock(Long calculationId, CalculationLockRequest request);
    CalculationUnlockResponse unlock(Long calculationId, CalculationUnlockRequest request);
}
