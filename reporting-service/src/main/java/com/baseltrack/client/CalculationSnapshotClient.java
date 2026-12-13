package com.baseltrack.client;

import com.baseltrack.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "calculation-service")
public interface CalculationSnapshotClient {
    @GetMapping("/internal/calculation-snapshots/{snapshotId}")
    ApiResponse<CalculationSnapshotResponse> getSnapshot(
            @PathVariable("snapshotId") Long snapshotId);

    record CalculationSnapshotResponse(
            Long snapshotId,
            Long calculationId,
            String snapshotReference,
            String contentHash,
            String status,
            String reason) {
    }
}
