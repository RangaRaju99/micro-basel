package com.baseltrack.client;

import com.baseltrack.response.ApiResponse;
import feign.FeignException;
import org.springframework.stereotype.Component;

@Component
public class CalculationSnapshotProvider {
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

    public CalculationSnapshotProvider(CalculationSnapshotClient client) {
        this.client = client;
    }

    public SnapshotEligibility get(Long snapshotId) {
        if (snapshotId == null || snapshotId <= 0) {
            return blocked(null, "A positive calculation snapshot ID is required");
        }
        try {
            ApiResponse<CalculationSnapshotClient.CalculationSnapshotResponse> response =
                    client.getSnapshot(snapshotId);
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
        } catch (FeignException exception) {
            return blocked(snapshotId, "Calculation snapshot provider is unavailable");
        } catch (RuntimeException exception) {
            return blocked(snapshotId, "Calculation snapshot provider is unavailable");
        }
    }

    private SnapshotEligibility blocked(Long snapshotId, String reason) {
        return new SnapshotEligibility(false, "BLOCKED", reason,
                snapshotId, null, null, null);
    }
}
