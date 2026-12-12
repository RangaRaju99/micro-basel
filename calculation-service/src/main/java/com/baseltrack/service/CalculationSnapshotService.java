package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CalculationSnapshotRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationSnapshotFileResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationSnapshotResponse;

public interface CalculationSnapshotService {
    CalculationSnapshotResponse create(CalculationSnapshotRequest request);
    CalculationSnapshotFileResponse get(Long snapshotId);
}
