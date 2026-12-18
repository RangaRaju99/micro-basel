package com.baseltrack.service;

import com.baseltrack.dto.request.CalculationRequests.CalculationSnapshotRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationSnapshotFileResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationSnapshotResponse;

/**
 * Defines or coordinates calculation snapshot business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface CalculationSnapshotService {
    CalculationSnapshotResponse create(CalculationSnapshotRequest request);
    CalculationSnapshotFileResponse get(Long snapshotId);
}
