package com.baseltrack.dto.response;

import java.time.Instant;
import java.util.List;

/**
 * Models dq responses data exchanged by the application.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public final class DqResponses {
    private DqResponses() {
    }

        /**
     * Models file data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record FileResponse(Long id, Long bankId, String originalFileName, String checksum, String status, Instant createdAt) {
    }

        /**
     * Models rule data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RuleResponse(Long id, String code, String name, String ruleDefinition, int version, String status) {
    }

        /**
     * Models run data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RunResponse(Long id, Long dataQualityFileId, String ruleVersion, String status,
                              Instant startedAt, Instant endedAt, String failureDetails) {
    }

        /**
     * Models result data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ResultResponse(Long id, Long validationRunId, Long ruleId, String resultStatus,
                                 String message, String rowReference) {
    }

        /**
     * Models issue data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record IssueResponse(Long id, Long validationRunId, String issueCode, String description,
                                String status, Long assignedUserId, Instant resolvedAt,
                                String resolutionNote, Instant createdAt) {
    }

        /**
     * Models file envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record FileEnvelope(FileResponse file) {
    }

        /**
     * Models files envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record FilesEnvelope(List<FileResponse> files) {
    }

        /**
     * Models rule envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RuleEnvelope(RuleResponse rule) {
    }

        /**
     * Models rules envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RulesEnvelope(List<RuleResponse> rules) {
    }

        /**
     * Models run envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RunEnvelope(RunResponse run) {
    }

        /**
     * Models results envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ResultsEnvelope(List<ResultResponse> results) {
    }

        /**
     * Models failures envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record FailuresEnvelope(List<ResultResponse> failures) {
    }

        /**
     * Models issue envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record IssueEnvelope(IssueResponse issue) {
    }

        /**
     * Models issues envelope data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record IssuesEnvelope(List<IssueResponse> issues) {
    }

        /**
     * Models revalidation data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record RevalidationResponse(String revalidationStatus, IssueResponse issue) {
    }

        /**
     * Models readiness data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ReadinessResponse(boolean ready, String reason) {
    }

        /**
     * Models validated risk inputs data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record ValidatedRiskInputsResponse(boolean eligible, String status, String reason) {
    }

        /**
     * Models dashboard data exchanged by the application.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Defines the data shape and validation boundary for this contract.
     */
    public record DashboardResponse(long totalRules, long openIssues, long validationRuns) {
    }
}
