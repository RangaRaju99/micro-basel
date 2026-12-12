package com.baseltrack.dto.response;

import java.util.List;

public record BulkUploadResponse(
        int acceptedCount,
        int failedCount,
        List<Long> submissionIds,
        List<Failure> failures) {
    public record Failure(int fileIndex, String fileName, String errorCode) {
    }
}
