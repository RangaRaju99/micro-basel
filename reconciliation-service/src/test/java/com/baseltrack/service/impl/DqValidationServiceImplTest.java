package com.baseltrack.service.impl;

import com.baseltrack.dto.request.DqRequests;
import com.baseltrack.dto.response.DqResponses;
import com.baseltrack.entity.DataQualityFile;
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
}
