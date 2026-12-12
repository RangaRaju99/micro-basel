package com.baseltrack.dto.response;

public record SubmissionDashboardResponse(Values values) {
    public record Values(
            long totalSubmissions,
            long processedSubmissions,
            long failedSubmissions,
            long pendingSubmissions) {
    }
}
