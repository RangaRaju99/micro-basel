package com.baseltrack.dto.response;

public record FeedDashboardResponse(Values values) {
    public record Values(
            long totalFeeds,
            long activeFeeds,
            long successfulRuns,
            long failedRuns,
            long pendingSubmissions) {
    }
}
