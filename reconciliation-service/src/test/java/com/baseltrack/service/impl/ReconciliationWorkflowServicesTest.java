package com.baseltrack.service.impl;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.entity.*;
import com.baseltrack.exception.*;
import com.baseltrack.mapper.*;
import com.baseltrack.repository.*;
import com.baseltrack.service.WorkflowAuditService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReconciliationWorkflowServicesTest {
    @Mock private ReconciliationRunRepository runs;
    @Mock private ReconciliationResultRepository results;
    @Mock private VarianceAnalysisRepository analyses;
    @Mock private BusinessExceptionRecordRepository exceptions;
    @Mock private ExceptionCategoryRepository categories;
    @Mock private RootCauseCategoryRepository rootCauses;
    @Mock private InvestigationCaseRepository investigations;
    @Mock private InvestigationFindingRepository findings;
    @Mock private ApprovalCaseRepository approvals;
    @Mock private WorkflowAuditService audit;

    @Test
    void varianceUsesExactDecimalAndRequiresCompletedInScopeRun() {
        ReconciliationRun run = run(5L, 3L, "COMPLETED");
        when(runs.findById(5L)).thenReturn(Optional.of(run));
        when(analyses.save(any())).thenAnswer(invocation -> {
            VarianceAnalysis analysis = invocation.getArgument(0);
            analysis.setId(12L);
            return analysis;
        });
        VarianceAnalysisServiceImpl service =
                new VarianceAnalysisServiceImpl(runs, analyses, Mappers.getMapper(VarianceAnalysisMapper.class), audit);

        var response = service.create(
                new WorkflowRequests.CreateVarianceRequest(5L, "V-1", new BigDecimal("-0.01"), "Difference"),
                List.of(3L),
                40L);

        assertEquals(new BigDecimal("-0.01"), response.variance().varianceAmount());
        assertEquals("VARIANCE", response.variance().status());
        verify(audit).record(eq("VARIANCE_ANALYSIS"), eq("CREATE"), eq(40L), any());
    }

    @Test
    void varianceCannotBeCreatedForBlockedOrOutOfScopeRun() {
        VarianceAnalysisServiceImpl service =
                new VarianceAnalysisServiceImpl(runs, analyses, Mappers.getMapper(VarianceAnalysisMapper.class), audit);
        when(runs.findById(5L)).thenReturn(Optional.of(run(5L, 4L, "BLOCKED")));
        assertThrows(BankAccessDeniedException.class, () -> service.create(
                new WorkflowRequests.CreateVarianceRequest(5L, "V-1", BigDecimal.ONE, "Difference"),
                List.of(3L), 40L));

        when(runs.findById(5L)).thenReturn(Optional.of(run(5L, 3L, "BLOCKED")));
        assertThrows(InvalidStateException.class, () -> service.create(
                new WorkflowRequests.CreateVarianceRequest(5L, "V-1", BigDecimal.ONE, "Difference"),
                List.of(3L), 40L));
        verify(analyses, never()).save(any());
    }

    @Test
    void businessExceptionRequiresPersistedActiveMasters() {
        BusinessExceptionServiceImpl service =
                new BusinessExceptionServiceImpl(
                        exceptions, categories, rootCauses, Mappers.getMapper(BusinessExceptionMapper.class), audit);
        when(categories.findById(8L)).thenReturn(Optional.empty());

        assertThrows(ExceptionCategoryNotFoundException.class, () -> service.create(
                new WorkflowRequests.CreateBusinessExceptionRequest(8L, null, "Observed issue"), 3L, 40L));
        verify(exceptions, never()).save(any());
    }

    @Test
    void businessExceptionCreationMapsAndAuditsTheBankOwner() {
        ExceptionCategory category = new ExceptionCategory();
        category.setId(8L);
        category.setCode("DATA");
        category.setName("Data exception");
        when(categories.findById(8L)).thenReturn(Optional.of(category));
        when(exceptions.save(any())).thenAnswer(invocation -> {
            BusinessExceptionRecord exception = invocation.getArgument(0);
            exception.setId(13L);
            return exception;
        });
        BusinessExceptionServiceImpl service =
                new BusinessExceptionServiceImpl(
                        exceptions, categories, rootCauses, Mappers.getMapper(BusinessExceptionMapper.class), audit);

        var response = service.create(
                new WorkflowRequests.CreateBusinessExceptionRequest(8L, null, "Observed issue"), 3L, 40L);

        assertEquals(3L, response.exception().bankId());
        assertEquals("OPEN", response.exception().status());
        verify(audit).record(eq("BUSINESS_EXCEPTION"), eq("CREATE"), eq(40L), any());
    }

    @Test
    void businessExceptionReadRejectsCrossBankAccess() {
        BusinessExceptionRecord record = new BusinessExceptionRecord();
        record.setId(13L);
        record.setBankId(4L);
        when(exceptions.findById(13L)).thenReturn(Optional.of(record));
        BusinessExceptionServiceImpl service =
                new BusinessExceptionServiceImpl(
                        exceptions, categories, rootCauses, Mappers.getMapper(BusinessExceptionMapper.class), audit);

        assertThrows(BankAccessDeniedException.class, () -> service.get(13L, List.of(3L)));
    }

    @Test
    void investigationCreationIsAssignedToAuthenticatedActor() {
        BusinessExceptionRecord exception = new BusinessExceptionRecord();
        exception.setId(13L);
        exception.setBankId(3L);
        exception.setStatus("OPEN");
        when(exceptions.findById(13L)).thenReturn(Optional.of(exception));
        when(investigations.save(any())).thenAnswer(invocation -> {
            InvestigationCase investigation = invocation.getArgument(0);
            investigation.setId(15L);
            return investigation;
        });
        InvestigationServiceImpl service =
                new InvestigationServiceImpl(
                        exceptions, investigations, findings, Mappers.getMapper(InvestigationMapper.class), audit);

        var response = service.create(new WorkflowRequests.CreateInvestigationRequest(13L, 40L), List.of(3L), 40L);

        assertEquals(40L, response.investigation().assignedUserId());
        assertEquals("OPEN", response.investigation().status());
        verify(audit).record(eq("INVESTIGATION"), eq("CREATE"), eq(40L), any());
    }

    @Test
    void investigationCannotBeAssignedToUnverifiedUser() {
        InvestigationServiceImpl service =
                new InvestigationServiceImpl(
                        exceptions, investigations, findings, Mappers.getMapper(InvestigationMapper.class), audit);
        BusinessExceptionRecord exception = new BusinessExceptionRecord();
        exception.setId(13L);
        exception.setBankId(3L);
        exception.setStatus("OPEN");
        when(exceptions.findById(13L)).thenReturn(Optional.of(exception));

        assertThrows(InvalidInvestigatorException.class, () -> service.create(
                new WorkflowRequests.CreateInvestigationRequest(13L, 99L), List.of(3L), 40L));
        verify(investigations, never()).save(any());
    }

    @Test
    void findingsAppendTrustedActorAndSubmitOpenInvestigation() {
        InvestigationCase investigation = new InvestigationCase();
        investigation.setId(15L);
        investigation.setExceptionId(13L);
        investigation.setAssignedUserId(40L);
        investigation.setStatus("OPEN");
        BusinessExceptionRecord exception = new BusinessExceptionRecord();
        exception.setId(13L);
        exception.setBankId(3L);
        when(investigations.findForUpdateById(15L)).thenReturn(Optional.of(investigation));
        when(exceptions.findById(13L)).thenReturn(Optional.of(exception));
        when(findings.save(any())).thenAnswer(invocation -> {
            InvestigationFinding finding = invocation.getArgument(0);
            finding.setId(22L);
            return finding;
        });
        when(findings.findByInvestigationIdOrderByCreatedAtAsc(15L)).thenAnswer(invocation -> {
            InvestigationFinding finding = new InvestigationFinding();
            finding.setId(22L);
            finding.setInvestigationId(15L);
            finding.setActorUserId(40L);
            finding.setFinding("Reviewed evidence");
            return List.of(finding);
        });
        InvestigationServiceImpl service =
                new InvestigationServiceImpl(
                        exceptions, investigations, findings, Mappers.getMapper(InvestigationMapper.class), audit);

        var response = service.submitFindings(
                15L, new WorkflowRequests.InvestigationFindingsRequest("Reviewed evidence"), List.of(3L), 40L);

        assertEquals("SUBMITTED", response.status());
        assertEquals(40L, response.findings().get(0).actorUserId());
        assertEquals("SUBMITTED", investigation.getStatus());
        verify(audit).record(eq("INVESTIGATION"), eq("SUBMIT_FINDING"), eq(40L), any());
    }

    @Test
    void approvalCannotBeCreatedBeforeInvestigationSubmission() {
        ApprovalCaseServiceImpl service =
                new ApprovalCaseServiceImpl(
                        approvals, investigations, exceptions, Mappers.getMapper(ApprovalCaseMapper.class), audit);
        InvestigationCase investigation = new InvestigationCase();
        investigation.setId(15L);
        investigation.setExceptionId(13L);
        investigation.setStatus("OPEN");
        BusinessExceptionRecord exception = new BusinessExceptionRecord();
        exception.setId(13L);
        exception.setBankId(3L);
        when(investigations.findForUpdateById(15L)).thenReturn(Optional.of(investigation));
        when(exceptions.findById(13L)).thenReturn(Optional.of(exception));

        assertThrows(InvalidApprovalStateException.class, () -> service.create(
                new WorkflowRequests.CreateApprovalCaseRequest(15L, null), List.of(3L), 40L));
        verify(approvals, never()).saveAndFlush(any());
    }

    @Test
    void approvalDecisionRejectsMakerAndUpdatesOnlyOnce() {
        ApprovalCaseServiceImpl service =
                new ApprovalCaseServiceImpl(
                        approvals, investigations, exceptions, Mappers.getMapper(ApprovalCaseMapper.class), audit);
        ApprovalCase approval = new ApprovalCase();
        approval.setId(20L);
        approval.setInvestigationId(15L);
        approval.setStatus("PENDING");
        when(approvals.findScopedForUpdate(20L, List.of(3L))).thenReturn(Optional.of(approval));
        InvestigationCase investigation = new InvestigationCase();
        investigation.setId(15L);
        investigation.setExceptionId(13L);
        investigation.setAssignedUserId(40L);
        investigation.setStatus("SUBMITTED");
        when(investigations.findForUpdateById(15L)).thenReturn(Optional.of(investigation));
        BusinessExceptionRecord exception = new BusinessExceptionRecord();
        exception.setId(13L);
        exception.setBankId(3L);
        when(exceptions.findById(13L)).thenReturn(Optional.of(exception));

        assertThrows(MakerCheckerViolationException.class, () -> service.approve(
                20L, new WorkflowRequests.ApproveCaseRequest("Approved"), List.of(3L), 40L));
        verify(approvals, never()).saveAndFlush(any());
    }

    @Test
    void approvalDecisionUsesTrustedActorAndPersistsAudit() {
        ApprovalCaseServiceImpl service =
                new ApprovalCaseServiceImpl(
                        approvals, investigations, exceptions, Mappers.getMapper(ApprovalCaseMapper.class), audit);
        ApprovalCase approval = new ApprovalCase();
        approval.setId(20L);
        approval.setInvestigationId(15L);
        approval.setStatus("PENDING");
        when(approvals.findScopedForUpdate(20L, List.of(3L))).thenReturn(Optional.of(approval));
        InvestigationCase investigation = new InvestigationCase();
        investigation.setId(15L);
        investigation.setExceptionId(13L);
        investigation.setAssignedUserId(40L);
        investigation.setStatus("SUBMITTED");
        when(investigations.findForUpdateById(15L)).thenReturn(Optional.of(investigation));
        BusinessExceptionRecord exception = new BusinessExceptionRecord();
        exception.setId(13L);
        exception.setBankId(3L);
        when(exceptions.findById(13L)).thenReturn(Optional.of(exception));
        when(approvals.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.approve(
                20L, new WorkflowRequests.ApproveCaseRequest("Reviewed"), List.of(3L), 41L);

        assertEquals("APPROVED", response.approval().status());
        assertEquals(41L, response.approval().actorUserId());
        assertEquals("APPROVED", investigation.getStatus());
        verify(approvals, times(1)).saveAndFlush(any());
        verify(audit).record(eq("APPROVAL_CASE"), eq("APPROVED"), eq(41L), any());
    }

    @Test
    void rejectionRequiresAReason() {
        ApprovalCaseServiceImpl service =
                new ApprovalCaseServiceImpl(approvals, investigations, exceptions,
                        Mappers.getMapper(ApprovalCaseMapper.class), audit);

        assertThrows(InvalidApprovalStateException.class, () -> service.reject(
                20L, new WorkflowRequests.RejectCaseRequest(" "), List.of(3L), 41L));
        verify(approvals, never()).findScopedForUpdate(anyLong(), anyList());
    }

    @Test
    void dashboardsUseBankScopedRepositoryAggregates() {
        when(runs.countByBankIdIn(List.of(3L))).thenReturn(4L);
        when(runs.countOpenByBankIds(List.of(3L))).thenReturn(2L);
        when(analyses.countByBankIds(List.of(3L))).thenReturn(5L);
        var reconciliationDashboard =
                new ReconciliationDashboardServiceImpl(runs, analyses).get(List.of(3L));
        assertEquals(4L, reconciliationDashboard.reconciliationRuns());
        assertEquals(2L, reconciliationDashboard.openReconcilations());
        assertEquals(5L, reconciliationDashboard.variances());

        when(exceptions.countByBankIdInAndStatus(List.of(3L), "OPEN")).thenReturn(6L);
        when(investigations.countScopedByStatus(List.of(3L), "OPEN")).thenReturn(2L);
        when(approvals.countScopedByStatus(List.of(3L), "PENDING")).thenReturn(1L);
        var exceptionDashboard = new ExceptionDashboardServiceImpl(exceptions, investigations, approvals)
                .get(List.of(3L));
        assertEquals(6L, exceptionDashboard.openExceptions());
        assertEquals(2L, exceptionDashboard.openInvestigations());
        assertEquals(1L, exceptionDashboard.pendingApprovals());
    }

    @Test
    void dashboardsRejectMissingBankScopeBeforeQuerying() {
        var service = new ReconciliationDashboardServiceImpl(runs, analyses);

        assertThrows(BankAccessDeniedException.class, () -> service.get(List.of()));
        verify(runs, never()).countByBankIdIn(anyList());
    }

    private static ReconciliationRun run(Long id, Long bankId, String status) {
        ReconciliationRun run = new ReconciliationRun();
        run.setId(id);
        run.setBankId(bankId);
        run.setStatus(status);
        return run;
    }
}
