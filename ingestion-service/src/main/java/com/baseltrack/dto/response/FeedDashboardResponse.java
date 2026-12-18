package com.baseltrack.dto.response;

/**
 * Models feed dashboard data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record FeedDashboardResponse(Values values) {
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
            long totalFeeds,
            long activeFeeds,
            long successfulRuns,
            long failedRuns,
            long pendingSubmissions) {
    }
}
