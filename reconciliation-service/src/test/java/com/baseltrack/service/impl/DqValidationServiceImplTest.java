package com.baseltrack.service.impl;

import com.baseltrack.dto.request.DqRequests;
import com.baseltrack.dto.response.DqResponses;
import com.baseltrack.entity.DataQualityFile;
import com.baseltrack.entity.ValidationIssue;
import com.baseltrack.entity.ValidationResult;
import com.baseltrack.entity.ValidationRule;
import com.baseltrack.entity.ValidationRun;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.InvalidRuleExpressionException;
import com.baseltrack.mapper.*;
import com.baseltrack.repository.*;
import com.baseltrack.util.SafeValidationRuleEngine;
import com.baseltrack.service.WorkflowAuditService;
import org.mapstruct.factory.Mappers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DqValidationServiceImplTest {
    @Mock private DataQualityFileRepository files;
    @Mock private ValidationRuleRepository rules;
    @Mock private ValidationRunRepository runs;
    @Mock private ValidationResultRepository results;
    @Mock private ValidationIssueRepository issues;
    @Mock private WorkflowAuditService audit;

    private DqValidationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DqValidationServiceImpl(
                files, rules, runs, results, issues, new SafeValidationRuleEngine(),
                Mappers.getMapper(DqFileMapper.class), Mappers.getMapper(ValidationRuleMapper.class),
                Mappers.getMapper(ValidationRunMapper.class), Mappers.getMapper(ValidationResultMapper.class),
                Mappers.getMapper(ValidationIssueMapper.class), audit);
    }

    @Test
    void dqFileResponseDoesNotExposeStorageReferenceAndRejectsCrossBankRead() {
        DataQualityFile file = new DataQualityFile();
        file.setId(8L);
        file.setBankId(3L);
        file.setOriginalFileName("evidence.csv");
        file.setStorageReference("private-internal-reference");
        file.setStatus("QUARANTINED");
        when(files.findById(8L)).thenReturn(Optional.of(file));

        assertThrows(BankAccessDeniedException.class, () -> service.getFile(8L, 4L));
        DqResponses.FileEnvelope result = service.getFile(8L, 3L);
        assertEquals("evidence.csv", result.file().originalFileName());
        assertEquals("QUARANTINED", result.file().status());
    }

    @Test
    void validationDoesNotClaimExecutionWithoutValidatedFileContent() {
        DataQualityFile file = new DataQualityFile();
        file.setId(5L);
        file.setBankId(2L);
        file.setStatus("CLEAN");
        when(files.findById(5L)).thenReturn(Optional.of(file));
        when(runs.save(any())).thenAnswer(invocation -> {
            ValidationRun run = invocation.getArgument(0);
            run.setId(12L);
            return run;
        });

        DqResponses.RunEnvelope response = service.executeValidation(
                new DqRequests.CreateRunRequest(5L, null), 2L, 42L);

        assertEquals("BLOCKED", response.run().status());
        assertEquals("VALIDATED_FILE_CONTENT_SOURCE_UNAVAILABLE", response.run().failureDetails());
        verify(results, never()).save(any());
        verify(audit).record(eq("VALIDATION_RUN"), eq("CREATE_BLOCKED_RUN"), eq(42L), any());
    }

    @Test
    void validationRuleRejectsUnsupportedExpressionsBeforePersistence() {
        when(rules.findByCode("RISK_RULE")).thenReturn(Optional.empty());

        assertThrows(InvalidRuleExpressionException.class, () -> service.createRule(
                new DqRequests.CreateRuleRequest("RISK_RULE", "Risk Rule", "java.lang.Runtime"), 42L));

        verify(rules, never()).save(any());
    }

    @Test
    void validationRuleRejectsDuplicateCode() {
        when(rules.findByCode("RISK_RULE")).thenReturn(Optional.of(new com.baseltrack.entity.ValidationRule()));

        assertThrows(com.baseltrack.exception.DuplicateResourceException.class, () -> service.createRule(
                new DqRequests.CreateRuleRequest("RISK_RULE", "Risk Rule", "AMOUNT GT 10"), 42L));

        verify(rules, never()).save(any());
    }

    @Test
    void createsQuarantinedFileAndAuditsTheCreation() {
        when(files.save(any())).thenAnswer(invocation -> {
            DataQualityFile file = invocation.getArgument(0);
            file.setId(17L);
            return file;
        });

        DqResponses.FileEnvelope result = service.createFile(
                new DqRequests.CreateFileRequest("evidence.csv", "checksum"), 3L, 42L);

        assertEquals(17L, result.file().id());
        assertEquals("QUARANTINED", result.file().status());
        verify(audit).record(eq("DQ_FILE"), eq("CREATE_QUARANTINED"), eq(42L), any());
    }

    @Test
    void rejectsFileCreationWithoutAuthenticatedActor() {
        assertThrows(BankAccessDeniedException.class, () -> service.createFile(
                new DqRequests.CreateFileRequest("evidence.csv", "checksum"), 3L, null));
        verify(files, never()).save(any());
    }

    @Test
    void createsOnlySupportedValidationRulesAndAuditsTheRule() {
        when(rules.findByCode("AMOUNT_MIN")).thenReturn(Optional.empty());
        when(rules.save(any())).thenAnswer(invocation -> {
            ValidationRule rule = invocation.getArgument(0);
            rule.setId(23L);
            return rule;
        });

        DqResponses.RuleEnvelope result = service.createRule(
                new DqRequests.CreateRuleRequest("AMOUNT_MIN", "Minimum amount", "AMOUNT GTE 10"), 42L);

        assertEquals("AMOUNT_MIN", result.rule().code());
        assertEquals(23L, result.rule().id());
        verify(audit).record(eq("VALIDATION_RULE"), eq("CREATE"), eq(42L), any());
    }

    @Test
    void updatesRuleDefinitionIncrementsVersionAndRejectsBadExpressions() {
        ValidationRule rule = new ValidationRule();
        rule.setId(24L);
        rule.setCode("AMOUNT_MIN");
        rule.setRuleDefinition("AMOUNT GT 1");
        when(rules.findById(24L)).thenReturn(Optional.of(rule));
        when(rules.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        DqResponses.RuleEnvelope updated = service.updateRule(
                24L, new DqRequests.UpdateRuleRequest("AMOUNT GTE 5", "INACTIVE"), 42L);

        assertEquals(2, rule.getVersion());
        assertEquals("INACTIVE", rule.getStatus());
        assertEquals("AMOUNT GTE 5", updated.rule().ruleDefinition());
        verify(audit).record(eq("VALIDATION_RULE"), eq("UPDATE"), eq(42L), any());

        assertThrows(InvalidRuleExpressionException.class, () -> service.updateRule(
                24L, new DqRequests.UpdateRuleRequest("AMOUNT EXECUTE 5", "ACTIVE"), 42L));
    }

    @Test
    void resolvesAndRevalidatesAnIssueOnlyWithinItsBankScope() {
        ValidationIssue issue = issue(31L, 41L, "OPEN");
        ValidationRun run = run(41L, 51L);
        DataQualityFile file = new DataQualityFile();
        file.setId(51L);
        file.setBankId(3L);
        when(issues.findById(31L)).thenReturn(Optional.of(issue));
        when(runs.findById(41L)).thenReturn(Optional.of(run));
        when(files.findById(51L)).thenReturn(Optional.of(file));
        when(issues.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        DqResponses.IssueEnvelope resolved = service.resolveIssue(
                31L, new DqRequests.ResolveIssueRequest("Corrected source data"), 3L, 42L);

        assertEquals("RESOLVED", resolved.issue().status());
        assertEquals("Corrected source data", resolved.issue().resolutionNote());
        assertNotNull(issue.getResolvedAt());
        verify(audit).record(eq("VALIDATION_ISSUE"), eq("RESOLVE"), eq(42L), any());

        DqResponses.RevalidationResponse revalidated = service.revalidate(
                new DqRequests.RevalidationRequest(31L), 3L, 42L);
        assertEquals("QUEUED", revalidated.revalidationStatus());
        assertEquals("OPEN", revalidated.issue().status());
        assertNull(revalidated.issue().resolutionNote());
        assertNull(issue.getResolvedAt());
        verify(audit).record(eq("VALIDATION_ISSUE"), eq("REVALIDATE"), eq(42L), any());
    }

    @Test
    void reportsReadinessFromCompletedRunsAndOpenIssues() {
        when(runs.countByBankIdAndStatus(3L, "COMPLETED")).thenReturn(1L);
        when(issues.countByBankIdAndStatus(3L, "OPEN")).thenReturn(0L);
        DqResponses.ReadinessResponse ready = service.reportingReadiness(3L);
        assertTrue(ready.ready());

        when(issues.countByBankIdAndStatus(3L, "OPEN")).thenReturn(1L);
        DqResponses.ReadinessResponse blocked = service.reportingReadiness(3L);
        assertFalse(blocked.ready());
        assertTrue(blocked.reason().contains("Open validation issues"));
        verify(runs, times(2)).countByBankIdAndStatus(3L, "COMPLETED");
    }

    @Test
    void failureListingFiltersPassingResultsAndValidatedInputsRemainBlocked() {
        ValidationResult pass = new ValidationResult();
        pass.setResultStatus("PASS");
        ValidationResult fail = new ValidationResult();
        fail.setResultStatus("FAIL");
        when(results.findByBankId(3L)).thenReturn(java.util.List.of(pass, fail));

        DqResponses.FailuresEnvelope failures = service.listFailures(3L);
        assertEquals(1, failures.failures().size());

        DqResponses.ValidatedRiskInputsResponse riskInputs = service.validatedRiskInputs(3L);
        assertFalse(riskInputs.eligible());
        assertEquals("BLOCKED", riskInputs.status());
    }

    private static ValidationIssue issue(Long id, Long runId, String status) {
        ValidationIssue issue = new ValidationIssue();
        issue.setId(id);
        issue.setValidationRunId(runId);
        issue.setStatus(status);
        issue.setIssueCode("DQ-001");
        issue.setDescription("Invalid amount");
        return issue;
    }

    private static ValidationRun run(Long id, Long fileId) {
        ValidationRun run = new ValidationRun();
        run.setId(id);
        run.setDataQualityFileId(fileId);
        return run;
    }
}
