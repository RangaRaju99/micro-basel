package com.baseltrack.client;

import com.baseltrack.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Integrates with calculation snapshot service operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates the outbound service contract and request behavior.
 */
@FeignClient(name = "calculation-service")
public interface CalculationSnapshotClient {
    @GetMapping("/internal/calculation-snapshots/{snapshotId}")
    ApiResponse<CalculationSnapshotResponse> getSnapshot(
            @PathVariable("snapshotId") Long snapshotId);

/**
 * Integrates with calculation snapshot service operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates the outbound service contract and request behavior.
 */
    record CalculationSnapshotResponse(
            Long snapshotId,
            Long calculationId,
            String snapshotReference,
            String contentHash,
            String status,
            String reason) {
    }
}
