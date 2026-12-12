package com.baseltrack.dto.response;

import java.time.Instant;
import java.util.List;

public final class DqResponses {
    private DqResponses() {
    }

    public record FileResponse(Long id, Long bankId, String originalFileName, String checksum, String status, Instant createdAt) {
    }

    public record RuleResponse(Long id, String code, String name, String ruleDefinition, int version, String status) {
    }

    public record RunResponse(Long id, Long dataQualityFileId, String ruleVersion, String status,
                              Instant startedAt, Instant endedAt, String failureDetails) {
    }

    public record ResultResponse(Long id, Long validationRunId, Long ruleId, String resultStatus,
                                 String message, String rowReference) {
    }

    public record IssueResponse(Long id, Long validationRunId, String issueCode, String description,
                                String status, Long assignedUserId, Instant resolvedAt,
                                String resolutionNote, Instant createdAt) {
    }

    public record FileEnvelope(FileResponse file) {
    }

    public record FilesEnvelope(List<FileResponse> files) {
    }

    public record RuleEnvelope(RuleResponse rule) {
    }

    public record RulesEnvelope(List<RuleResponse> rules) {
    }

    public record RunEnvelope(RunResponse run) {
    }

    public record ResultsEnvelope(List<ResultResponse> results) {
    }

    public record FailuresEnvelope(List<ResultResponse> failures) {
    }

    public record IssueEnvelope(IssueResponse issue) {
    }

    public record IssuesEnvelope(List<IssueResponse> issues) {
    }

    public record RevalidationResponse(String revalidationStatus, IssueResponse issue) {
    }

    public record ReadinessResponse(boolean ready, String reason) {
    }

    public record ValidatedRiskInputsResponse(boolean eligible, String status, String reason) {
    }

    public record DashboardResponse(long totalRules, long openIssues, long validationRuns) {
    }
}
