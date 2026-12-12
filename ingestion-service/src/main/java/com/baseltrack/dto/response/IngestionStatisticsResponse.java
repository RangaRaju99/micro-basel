package com.baseltrack.dto.response;

public record IngestionStatisticsResponse(Values values) {
    public record Values(
            long totalSubmissions,
            long successfulProcessingAttempts,
            long failedProcessingAttempts,
            long pendingSubmissions,
            long fileBytes,
            long retryCount,
            boolean countsProcessingAttempts) {
    }
}
