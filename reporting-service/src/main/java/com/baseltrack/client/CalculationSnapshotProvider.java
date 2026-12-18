package com.baseltrack.client;

import com.baseltrack.response.ApiResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Integrates with calculation snapshot provider service operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates the outbound service contract and request behavior.
 */
@Component
@Slf4j
public class CalculationSnapshotProvider {
        /**
     * Integrates with snapshot eligibility service operations.
     *
     * Module: Regulatory Reporting & Workflow Service
     *
     * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
     *
     * Responsibilities:
     * - Encapsulates the outbound service contract and request behavior.
     */
    public record SnapshotEligibility(
            boolean eligible,
            String status,
            String reason,
            Long snapshotId,
            Long calculationId,
            String snapshotReference,
            String contentHash) {
    }

    private final CalculationSnapshotClient client;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public CalculationSnapshotProvider(
            CalculationSnapshotClient client,
            @Qualifier("reportingCalculationSnapshotCircuitBreaker") CircuitBreaker circuitBreaker,
            @Qualifier("reportingCalculationSnapshotRetry") Retry retry) {
        this.client = client;
        this.circuitBreaker = circuitBreaker;
        this.retry = retry;
    }

    public SnapshotEligibility get(Long snapshotId) {
        if (snapshotId == null || snapshotId <= 0) {
            return blocked(null, "A positive calculation snapshot ID is required");
        }
        try {
            ApiResponse<CalculationSnapshotClient.CalculationSnapshotResponse> response =
                    circuitBreaker.executeSupplier(() -> retry.executeSupplier(
                            () -> client.getSnapshot(snapshotId)));
            if (response == null || !response.isSuccess() || response.getData() == null) {
                return blocked(snapshotId, "Calculation snapshot provider returned an invalid response");
            }
            CalculationSnapshotClient.CalculationSnapshotResponse data = response.getData();
            if (data.snapshotId() == null
                    || data.calculationId() == null
                    || data.snapshotReference() == null || data.snapshotReference().isBlank()
                    || data.contentHash() == null || data.contentHash().isBlank()
                    || !"METADATA_ONLY".equalsIgnoreCase(data.status())) {
                return blocked(snapshotId, "Calculation snapshot evidence is incomplete");
            }
            return new SnapshotEligibility(
                    true, "AVAILABLE",
                    "Verified calculation snapshot metadata",
                    data.snapshotId(), data.calculationId(),
                    data.snapshotReference(), data.contentHash());
        } catch (RuntimeException exception) {
            log.warn("DEPENDENCY_RESULT caller=reporting-service target=calculation-service operation=snapshot-metadata outcome=BLOCKED reason={} traceId={}",
                    exception instanceof CallNotPermittedException
                            ? "CIRCUIT_OPEN" : "DEPENDENCY_UNAVAILABLE",
                    org.slf4j.MDC.get("traceId"));
            return blocked(snapshotId, "Calculation snapshot provider is unavailable");
        }
    }

    private SnapshotEligibility blocked(Long snapshotId, String reason) {
        return new SnapshotEligibility(false, "BLOCKED", reason,
                snapshotId, null, null, null);
    }
}
