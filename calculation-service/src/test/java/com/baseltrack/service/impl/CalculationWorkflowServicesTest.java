package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests;
import com.baseltrack.dto.response.CalculationResponses;
import com.baseltrack.entity.CalculationBatch;
import com.baseltrack.entity.CalculationBatchModule;
import com.baseltrack.entity.CalculationHistory;
import com.baseltrack.entity.CalculationRun;
import com.baseltrack.enums.CalculationStatus;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.CalculationDependencyException;
import com.baseltrack.exception.InvalidStateException;
import com.baseltrack.mapper.CalculationBatchMapper;
import com.baseltrack.mapper.CalculationHistoryMapper;
import com.baseltrack.mapper.CalculationResultMapper;
import com.baseltrack.mapper.CalculationRunMapper;
import com.baseltrack.mapper.RwaExposureMapper;
import com.baseltrack.repository.*;
import com.baseltrack.security.GatewayPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculationWorkflowServicesTest {
    @Mock private CalculationRunRepository runs;
    @Mock private CalculationHistoryRepository history;
    @Mock private CalculationResultRepository results;
    @Mock private RwaResultRepository rwa;
    @Mock private CalculationBatchRepository batches;
    @Mock private CalculationBatchModuleRepository batchModules;
    @Mock private CalculationBatchMapper batchMapper;
    @Mock private CalculationRunMapper runMapper;
    @Mock private CalculationResultMapper resultMapper;
    @Mock private RwaExposureMapper rwaMapper;

    @BeforeEach
    void authenticate() {
        GatewayPrincipal principal = new GatewayPrincipal(
                "42", "analyst", List.of("CALCULATION_ANALYST"),
                List.of("CALCULATION_READ", "CALCULATION_EXECUTE"), List.of("7", "8"), "session-1");
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("CALCULATION_READ"),
                        new SimpleGrantedAuthority("CALCULATION_EXECUTE"))));
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rwaRequestPersistsBlockedRunWithoutCreatingFinancialValues() {
        when(runs.save(any(CalculationRun.class))).thenAnswer(invocation -> {
            CalculationRun run = invocation.getArgument(0);
            run.setId(11L);
            return run;
        });
        RwaCalculationServiceImpl service =
                new RwaCalculationServiceImpl(new CalculationExecutionSupport(runs, history));

        var response = service.execute(new CalculationRequests.RwaCalculationRequest(
                LocalDate.parse("2026-03-31"), 7L, "RWA", "BATCH"));

        assertEquals(11L, response.calculationId());
        assertEquals(CalculationStatus.BLOCKED.name(), response.executionStatus());
        assertFalse(response.rwaSummary().available());
        assertNull(response.rwaSummary().riskWeightedAssets());
        ArgumentCaptor<CalculationRun> runCaptor = ArgumentCaptor.forClass(CalculationRun.class);
        verify(runs).save(runCaptor.capture());
        assertEquals(CalculationStatus.BLOCKED.name(), runCaptor.getValue().getStatus());
        assertNull(runCaptor.getValue().getStartedAt());
        verify(history, times(2)).save(any(CalculationHistory.class));
        verifyNoInteractions(rwa);
    }

    @Test
    void liquidityScenarioIsRetainedAsUnverifiedAuditContext() {
        when(runs.save(any(CalculationRun.class))).thenAnswer(invocation -> {
            CalculationRun run = invocation.getArgument(0);
            run.setId(12L);
            return run;
        });
        LiquidityCalculationServiceImpl service =
                new LiquidityCalculationServiceImpl(new CalculationExecutionSupport(runs, history));

        service.execute(new CalculationRequests.LiquidityCalculationRequest(
                LocalDate.parse("2026-03-31"), 7L, "STRESS"));

        verify(history).save(argThat(entry -> "CREATED".equals(entry.getAction())
                && entry.getDetails().contains("unverified scenarioType=STRESS")));
    }

    @Test
    void requestBankMustBelongToVerifiedGatewayScope() {
        RwaCalculationServiceImpl service =
                new RwaCalculationServiceImpl(new CalculationExecutionSupport(runs, history));

        assertThrows(BankAccessDeniedException.class, () -> service.execute(
                new CalculationRequests.RwaCalculationRequest(
                        LocalDate.parse("2026-03-31"), 9L, "RWA", "BATCH")));
        verifyNoInteractions(runs, history);
    }

    @Test
    void fullExecutionPersistsBlockedBatchAndEachModuleOutcome() {
        when(batches.save(any(CalculationBatch.class))).thenAnswer(invocation -> {
            CalculationBatch batch = invocation.getArgument(0);
            batch.setId(73L);
            return batch;
        });
        when(batchMapper.toExecutionResponse(any(CalculationBatch.class), anyList())).thenAnswer(invocation -> {
            CalculationBatch batch = invocation.getArgument(0);
            List<CalculationBatchModule> outcomes = invocation.getArgument(1);
            return new CalculationResponses.CalculationExecutionResponse(
                    new CalculationResponses.CalculationExecutionSummaryResponse(
                            batch.getStatus(),
                            batch.getFailureReason(),
                            outcomes.stream().map(module -> new CalculationResponses.ModuleExecutionResponse(
                                    module.getModuleType(), module.getStatus(), module.getBlockerReason())).toList()),
                    batch.getId());
        });
        CalculationExecutionServiceImpl service =
                new CalculationExecutionServiceImpl(batches, batchModules, batchMapper);

        var response = service.executeFull(new CalculationRequests.FullCalculationRequest(
                LocalDate.parse("2026-03-31"), 7L, List.of("RWA", "CAPITAL")));

        assertEquals(73L, response.calculationBatchId());
        assertEquals("BLOCKED", response.executionSummary().status());
        assertEquals(2, response.executionSummary().modules().size());
        assertTrue(response.executionSummary().modules().stream().allMatch(module -> "BLOCKED".equals(module.status())));
        ArgumentCaptor<CalculationBatch> batchCaptor = ArgumentCaptor.forClass(CalculationBatch.class);
        verify(batches).save(batchCaptor.capture());
        assertEquals(7L, batchCaptor.getValue().getBankId());
        assertEquals(42L, batchCaptor.getValue().getCreatedByUserId());
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CalculationBatchModule>> moduleCaptor = ArgumentCaptor.forClass(List.class);
        verify(batchModules).saveAll(moduleCaptor.capture());
        assertTrue(moduleCaptor.getValue().stream().allMatch(module -> "BLOCKED".equals(module.getStatus())));
    }

    @Test
    void recalculationDoesNotMutateBlockedRunWhenApprovedInputsAreUnavailable() {
        CalculationRun run = run(5L, CalculationStatus.BLOCKED.name());
        when(runs.findByIdForUpdate(5L)).thenReturn(Optional.of(run));
        CalculationLifecycleServiceImpl service =
                new CalculationLifecycleServiceImpl(new CalculationExecutionSupport(runs, history));

        var response = service.recalculate(5L, new CalculationRequests.RecalculationRequest("new inputs"));

        assertEquals("BLOCKED", response.status());
        assertEquals(CalculationStatus.BLOCKED.name(), run.getStatus());
        verify(runs, never()).save(any(CalculationRun.class));
        verify(history).save(argThat(entry -> "RECALCULATION_BLOCKED".equals(entry.getAction())));
    }

    @Test
    void cancellationDoesNotClaimSuccessWithoutAnAsynchronousExecutor() {
        CalculationRun run = run(6L, CalculationStatus.RUNNING.name());
        when(runs.findByIdForUpdate(6L)).thenReturn(Optional.of(run));
        CalculationLifecycleServiceImpl service =
                new CalculationLifecycleServiceImpl(new CalculationExecutionSupport(runs, history));

        var response = service.cancel(6L, new CalculationRequests.CancelCalculationRequest("stop"));

        assertEquals(CalculationStatus.RUNNING.name(), response.status());
        assertTrue(response.reason().contains("No asynchronous executor"));
        assertEquals(CalculationStatus.RUNNING.name(), run.getStatus());
        verify(runs, never()).save(any(CalculationRun.class));
    }

    @Test
    void makerCannotApproveTheirOwnCalculation() {
        CalculationRun run = run(7L, CalculationStatus.COMPLETED.name());
        when(runs.findByIdForUpdate(7L)).thenReturn(Optional.of(run));
        CalculationHistory created = history("CREATED", 42L);
        when(history.findByCalculationRunIdOrderByCreatedAtDesc(7L)).thenReturn(List.of(created));
        CalculationApprovalServiceImpl service = new CalculationApprovalServiceImpl(
                new CalculationExecutionSupport(runs, history),
                mock(CalculationApprovalRepository.class),
                history,
                mock(com.baseltrack.mapper.CalculationApprovalMapper.class));

        assertThrows(InvalidStateException.class, () -> service.approve(
                7L, new CalculationRequests.CalculationApprovalRequest("reviewed", null)));
    }

    @Test
    void approvalCannotPromoteCalculationWithoutApprovedInputEvidence() {
        CalculationRun run = run(8L, CalculationStatus.COMPLETED.name());
        when(runs.findByIdForUpdate(8L)).thenReturn(Optional.of(run));
        when(history.findByCalculationRunIdOrderByCreatedAtDesc(8L))
                .thenReturn(List.of(history("CREATED", 12L)));
        CalculationApprovalRepository approvals = mock(CalculationApprovalRepository.class);
        when(approvals.findByCalculationRunId(8L)).thenReturn(List.of());
        CalculationApprovalServiceImpl service = new CalculationApprovalServiceImpl(
                new CalculationExecutionSupport(runs, history),
                approvals,
                history,
                mock(com.baseltrack.mapper.CalculationApprovalMapper.class));

        assertThrows(CalculationDependencyException.class, () -> service.approve(
                8L, new CalculationRequests.CalculationApprovalRequest("reviewed", null)));
        verify(approvals, never()).save(any());
    }

    @Test
    void resultListQueriesOnlyAuthorizedBanksAndUsesPagination() {
        when(runs.search(eq(List.of(7L, 8L)), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(Page.empty());
        when(runMapper.toPage(any())).thenReturn(
                new com.baseltrack.dto.response.PageResponse<>(List.of(), 0, 10, 0, 0, true, true));
        CalculationResultServiceImpl service = new CalculationResultServiceImpl(
                new CalculationExecutionSupport(runs, history),
                runs,
                results,
                rwa,
                runMapper,
                resultMapper,
                rwaMapper);

        var response = service.list(null, null, null, 0, 10, "createdAt", "DESC");

        assertEquals(0, response.calculations().totalElements());
        verify(runs).search(eq(List.of(7L, 8L)), isNull(), isNull(), isNull(), any(Pageable.class));
        verify(runs, never()).findAll();
    }

    @Test
    void summaryDoesNotReadResultsWhenNoLockedRunExists() {
        when(runs.findByBankIdInAndStatus(List.of(7L, 8L), CalculationStatus.LOCKED.name()))
                .thenReturn(List.of());
        CalculationSummaryServiceImpl service = new CalculationSummaryServiceImpl(
                runs,
                mock(CalculationApprovalRepository.class),
                rwa,
                mock(CapitalResultRepository.class),
                mock(LiquidityResultRepository.class),
                mock(LeverageResultRepository.class),
                rwaMapper,
                mock(com.baseltrack.mapper.CalculationModuleResultMapper.class));

        var response = service.rwaSummary();

        assertEquals("BLOCKED", response.status());
        assertTrue(response.results().isEmpty());
        assertNotNull(response.reason());
        verifyNoInteractions(rwa);
    }

    @Test
    void lockedRunWithoutApprovedDecisionDoesNotExposeFinancialResults() {
        CalculationRun locked = run(10L, CalculationStatus.LOCKED.name());
        when(runs.findByBankIdInAndStatus(List.of(7L, 8L), CalculationStatus.LOCKED.name()))
                .thenReturn(List.of(locked));
        CalculationApprovalRepository approvals = mock(CalculationApprovalRepository.class);
        when(approvals.findByCalculationRunIdInAndStatus(
                List.of(10L), com.baseltrack.enums.CalculationApprovalStatus.APPROVED.name()))
                .thenReturn(List.of());
        CalculationSummaryServiceImpl service = new CalculationSummaryServiceImpl(
                runs,
                approvals,
                rwa,
                mock(CapitalResultRepository.class),
                mock(LiquidityResultRepository.class),
                mock(LeverageResultRepository.class),
                rwaMapper,
                mock(com.baseltrack.mapper.CalculationModuleResultMapper.class));

        var response = service.rwaSummary();

        assertEquals("BLOCKED", response.status());
        assertTrue(response.results().isEmpty());
        verifyNoInteractions(rwa);
    }

    @Test
    void inputValidationSeparatesMissingEvidenceFromCurrentBlockers() {
        ReconciliationRiskInputProvider riskInputs = mock(ReconciliationRiskInputProvider.class);
        when(riskInputs.forBank(7L)).thenReturn(new CalculationResponses.DependencyStatusResponse(
                "Reconciliation validated risk inputs", "BLOCKED", "Approved risk evidence is unavailable"));
        var service = new CalculationInputValidationServiceImpl(riskInputs);

        var response = service.validate(new CalculationRequests.CalculationInputValidationRequest(
                LocalDate.parse("2026-03-31"), 7L, "RWA"));

        assertFalse(response.valid());
        assertFalse(response.eligible());
        assertTrue(response.missing().contains("Approved validated-risk-input evidence"));
        assertNotEquals(response.missing(), response.blockers());
        verify(riskInputs).forBank(7L);
    }

    @Test
    void completedResultCanBeRejectedWithTrustedActorAndReason() {
        CalculationRun run = run(9L, CalculationStatus.COMPLETED.name());
        when(runs.findByIdForUpdate(9L)).thenReturn(Optional.of(run));
        when(history.findByCalculationRunIdOrderByCreatedAtDesc(9L))
                .thenReturn(List.of(history("CREATED", 12L)));
        CalculationApprovalRepository approvals = mock(CalculationApprovalRepository.class);
        when(approvals.findByCalculationRunId(9L)).thenReturn(List.of());
        when(approvals.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var mapper = mock(com.baseltrack.mapper.CalculationApprovalMapper.class);
        when(mapper.toRejectionResponse(any())).thenAnswer(invocation -> {
            var decision = invocation.getArgument(0, com.baseltrack.entity.CalculationApproval.class);
            return new CalculationResponses.CalculationRejectionResponse(
                    decision.getCalculationRunId(), decision.getStatus(), decision.getActorUserId(),
                    decision.getReason(), decision.getDecidedAt());
        });
        CalculationApprovalServiceImpl service = new CalculationApprovalServiceImpl(
                new CalculationExecutionSupport(runs, history), approvals, history, mapper);

        var response = service.reject(
                9L, new CalculationRequests.CalculationRejectionRequest("not eligible", null));

        assertEquals("REJECTED", response.approvalStatus());
        assertEquals(42L, response.actorUserId());
        assertEquals(CalculationStatus.REJECTED.name(), run.getStatus());
        verify(history).save(argThat(entry -> "REJECTED".equals(entry.getAction())
                && CalculationStatus.COMPLETED.name().equals(entry.getPreviousStatus())
                && CalculationStatus.REJECTED.name().equals(entry.getNewStatus())));
    }

    private static CalculationRun run(Long id, String status) {
        CalculationRun run = new CalculationRun();
        run.setId(id);
        run.setBankId(7L);
        run.setStatus(status);
        run.setReportingPeriod(LocalDate.parse("2026-03-31"));
        run.setCalculationType("RWA");
        return run;
    }

    private static CalculationHistory history(String action, Long actorId) {
        CalculationHistory history = new CalculationHistory();
        history.setAction(action);
        history.setActorUserId(actorId);
        return history;
    }
}
