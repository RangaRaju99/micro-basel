package com.baseltrack.dto.response;

/**
 * Models ingestion statistics data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record IngestionStatisticsResponse(Values values) {
        /**
     * Models values data exchanged by the application.
     *
     * Module: Data Ingestion Service
     *
     * Module Owner(s): Bhavya, Yogapriya
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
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
