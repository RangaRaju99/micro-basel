package com.baseltrack.service;

import com.baseltrack.dto.response.CalculationResponses.FailedCalculationsResponse;

public interface CalculationFailedResultService {
    FailedCalculationsResponse failed(int page, int size, String sortBy, String sortDirection);
}
