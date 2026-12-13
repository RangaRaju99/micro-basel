package com.baseltrack.client;

import com.baseltrack.response.ApiResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalculationSnapshotProviderTest {
    @Mock CalculationSnapshotClient client;

    @Test
    void acceptsCompleteSnapshotMetadata() {
        CalculationSnapshotClient.CalculationSnapshotResponse snapshot =
                new CalculationSnapshotClient.CalculationSnapshotResponse(
                        12L, 44L, "snapshot-ref", "sha256-content", "METADATA_ONLY", null);
        when(client.getSnapshot(12L)).thenReturn(
                new ApiResponse<>(true, "ok", "OPERATION_COMPLETED", snapshot, null, 200, null, null, null));

        CalculationSnapshotProvider.SnapshotEligibility result =
                provider().get(12L);

        assertTrue(result.eligible());
        assertTrue(result.status().equals("AVAILABLE"));
    }

    @Test
    void rejectsIncompleteSnapshotMetadata() {
        CalculationSnapshotClient.CalculationSnapshotResponse snapshot =
                new CalculationSnapshotClient.CalculationSnapshotResponse(
                        12L, null, null, null, "METADATA_ONLY", null);
        when(client.getSnapshot(12L)).thenReturn(
                new ApiResponse<>(true, "ok", "OPERATION_COMPLETED", snapshot, null, 200, null, null, null));

        CalculationSnapshotProvider.SnapshotEligibility result =
                provider().get(12L);

        assertFalse(result.eligible());
        assertTrue(result.status().equals("BLOCKED"));
    }

    @Test
    void blocksUnavailableProvider() {
        when(client.getSnapshot(12L)).thenThrow(
                new RuntimeException("Calculation service unavailable"));

        CalculationSnapshotProvider.SnapshotEligibility result =
                provider().get(12L);

        assertFalse(result.eligible());
        assertTrue(result.reason().contains("unavailable"));
    }

    @Test
    void rejectsMissingSnapshotId() {
        CalculationSnapshotProvider.SnapshotEligibility result =
                provider().get(null);

        assertFalse(result.eligible());
        assertTrue(result.status().equals("BLOCKED"));
    }

    private CalculationSnapshotProvider provider() {
        return new CalculationSnapshotProvider(
                client, CircuitBreaker.ofDefaults("test"),
                Retry.of("test-no-retry", RetryConfig.custom().maxAttempts(1).build()));
    }
}
