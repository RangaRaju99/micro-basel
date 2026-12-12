package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CalculationExportRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationExportResponse;

public interface CalculationExportService {
    CalculationExportResponse export(CalculationExportRequest request);
}
