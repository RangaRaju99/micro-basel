package com.baseltrack.dto.response;

import java.util.List;

/**
 * Models bulk upload data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record BulkUploadResponse(
        int acceptedCount,
        int failedCount,
        List<Long> submissionIds,
        List<Failure> failures) {
        /**
     * Models failure data exchanged by the application.
     *
     * Module: Data Ingestion Service
     *
     * Module Owner(s): Bhavya, Yogapriya
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record Failure(int fileIndex, String fileName, String errorCode) {
    }
}
