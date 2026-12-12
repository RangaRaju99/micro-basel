package com.baseltrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class DqRequests {
    private DqRequests() {
    }

    public record CreateFileRequest(
            @NotBlank @Size(max = 255) String originalFileName,
            @NotBlank @Size(max = 64) String checksum) {
    }

    public record CreateRuleRequest(
            @NotBlank @Size(max = 100) String ruleCode,
            @NotBlank @Size(max = 200) String ruleName,
            @NotBlank @Size(max = 2000) String ruleDefinition) {
    }

    public record UpdateRuleRequest(
            @NotBlank @Size(max = 2000) String ruleDefinition,
            @NotBlank @Pattern(regexp = "ACTIVE|INACTIVE") String status) {
    }

    public record CreateRunRequest(
            @NotNull @Positive Long dataQualityFileId,
            @Size(max = 100) String ruleVersion) {
    }

    public record CreateIssueRequest(
            @NotNull @Positive Long validationRunId,
            @NotBlank @Size(max = 100) String issueCode,
            @NotBlank @Size(max = 4000) String description,
            @Positive Long assignedUserId) {
    }

    public record ResolveIssueRequest(@Size(max = 4000) String resolutionNote) {
    }

    public record RevalidationRequest(@NotNull @Positive Long issueId) {
    }
}
