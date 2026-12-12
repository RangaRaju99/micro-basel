package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CalculationApprovalRequest;
import com.baseltrack.dto.request.CalculationRequests.CalculationRejectionRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationApprovalResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationRejectionResponse;

public interface CalculationApprovalService {
    CalculationApprovalResponse approve(Long calculationId, CalculationApprovalRequest request);
    CalculationRejectionResponse reject(Long calculationId, CalculationRejectionRequest request);
}
