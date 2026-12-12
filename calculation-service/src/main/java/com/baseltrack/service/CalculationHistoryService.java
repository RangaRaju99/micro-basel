package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.CalculationAuditResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationHistoryResponse;

public interface CalculationHistoryService {
    CalculationAuditResponse audit(Long calculationId);
    CalculationHistoryResponse history();
}
