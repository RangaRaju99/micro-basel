package com.baseltrack.dto.response;

/**
 * Models submission dashboard data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record SubmissionDashboardResponse(Values values) {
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
            long processedSubmissions,
            long failedSubmissions,
            long pendingSubmissions) {
    }
}
