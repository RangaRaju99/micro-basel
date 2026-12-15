package com.baseltrack.service.impl;

import com.baseltrack.entity.*;
import com.baseltrack.client.IdentityEmployeeEligibilityClient;
import com.baseltrack.client.IdentityEmployeeEligibilityProvider;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.exception.InvalidStateException;
import com.baseltrack.repository.*;
import com.baseltrack.security.GatewayPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportWorkflowServiceTest {
    @Mock RegulatoryReportRepository reports;
    @Mock WorkflowInstanceRepository workflows;
    @Mock WorkflowStageRepository stages;
    @Mock WorkflowAssignmentRepository assignments;
    @Mock WorkflowApprovalHistoryRepository approvalHistory;
    @Mock WorkflowAssignmentHistoryRepository assignmentHistory;
    @Mock WorkflowQueryRepository queries;
    @Mock WorkflowQueryHistoryRepository queryHistory;
    @Mock IdentityEmployeeEligibilityProvider employeeEligibility;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void ignoresClientActorIdAndRejectsTheVerifiedReportMaker() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "PENDING");
        assign(workflow, report, risk);
        authenticate(100L, "Risk Analyst", "REPORT_RISK_REVIEW");

        assertThrows(InvalidStateException.class, () -> service.execute(
                "POST",
                "/api/workflows/41/approve",
                Map.of("workflowId", "41"),
                Map.of("actorUserId", "200", "remarks", "Approved"),
                List.of(2L),
                "trace-1"));
    }

    @Test
    void startCreatesTheFixedVersionedWorkflowAndAssignments() {
        ReportWorkflowService service = service();
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        report.setFileReference("reports/7-v3.csv");
        authenticate(100L, "Regulatory Reporting Analyst", "REPORT_GENERATE");
        when(workflows.save(any())).thenAnswer(invocation -> {
            WorkflowInstance saved = invocation.getArgument(0);
            saved.setId(41L);
            return saved;
        });
        java.util.concurrent.atomic.AtomicLong stageIds = new java.util.concurrent.atomic.AtomicLong(80);
        when(stages.save(any())).thenAnswer(invocation -> {
            WorkflowStage saved = invocation.getArgument(0);
            saved.setId(stageIds.incrementAndGet());
            return saved;
        });
        when(assignments.save(any())).thenAnswer(invocation -> {
            WorkflowAssignment saved = invocation.getArgument(0);
            saved.setId(saved.getWorkflowStageId() + 100);
            return saved;
        });

        service.startForReportVersion(report, 100L, "trace-start");

        ArgumentCaptor<WorkflowStage> stageCaptor = ArgumentCaptor.forClass(WorkflowStage.class);
        verify(stages, org.mockito.Mockito.times(7)).save(stageCaptor.capture());
        assertEquals(
                List.of("RISK_REVIEW", "FINANCE_REVIEW",
                        ReportWorkflowStagePolicy.INTERNAL_REGULATORY_GATE,
                        "COMPLIANCE_CLEARANCE", "MANAGEMENT_APPROVAL",
                        ReportWorkflowStagePolicy.SUBMISSION_EXECUTION,
                        ReportWorkflowStagePolicy.POST_SUBMISSION_REVIEW),
                stageCaptor.getAllValues().stream().map(WorkflowStage::getStageCode).toList());
        assertTrue(stageCaptor.getAllValues().stream()
                .allMatch(stage -> stage.getWorkflowId().equals(41L)
                        && "PENDING".equals(stage.getStatus())));
        verify(assignments, org.mockito.Mockito.times(6)).save(any(WorkflowAssignment.class));
        verify(assignmentHistory, org.mockito.Mockito.times(6)).save(any(WorkflowAssignmentHistory.class));
        ArgumentCaptor<WorkflowApprovalHistory> approvalCaptor =
                ArgumentCaptor.forClass(WorkflowApprovalHistory.class);
        verify(approvalHistory).save(approvalCaptor.capture());
        assertEquals("REPORT_VERSION_CREATED", approvalCaptor.getValue().getAction());
        assertEquals("USER", approvalCaptor.getValue().getActorType());
        assertEquals(3, approvalCaptor.getValue().getReportVersion());
    }

    @Test
    void superAdminCannotStandInForTheRequiredStageRole() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "PENDING");
        assign(workflow, report, risk);
        authenticate(200L, "Super Admin", "REPORT_RISK_REVIEW");

        assertThrows(AccessDeniedException.class, () -> service.execute(
                "POST",
                "/api/workflows/41/approve",
                Map.of("workflowId", "41"),
                Map.of("remarks", "Approved"),
                List.of(2L),
                "trace-2"));
    }

    @Test
    void financeCannotSkipRiskReview() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "PENDING");
        assign(workflow, report, risk);
        authenticate(201L, "Finance Approver", "REPORT_FINANCE_REVIEW");

        assertThrows(AccessDeniedException.class, () -> service.execute(
                "POST",
                "/api/workflows/41/approve",
                Map.of("workflowId", "41"),
                Map.of("remarks", "Approved"),
                List.of(2L),
                "trace-3"));
    }

    @Test
    void deniesAReportFromAnotherAuthorizedBank() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        when(workflows.findById(41L)).thenReturn(Optional.of(workflow));
        when(reports.findById(7L)).thenReturn(Optional.of(report(7L, 9L, 3, 100L)));
        authenticate(200L, "Risk Analyst", "REPORT_RISK_REVIEW");

        assertThrows(BankAccessDeniedException.class, () -> service.execute(
                "GET",
                "/api/workflows/41",
                Map.of("workflowId", "41"),
                null,
                List.of(2L),
                "trace-4"));
    }

    @Test
    void financeApprovalSatisfiesTheInternalRegulatoryGateAndIsVersionAudited() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "APPROVED");
        WorkflowStage finance = stage(82L, 41L, "FINANCE_REVIEW", "PENDING");
        WorkflowStage gate = stage(83L, 41L, ReportWorkflowStagePolicy.INTERNAL_REGULATORY_GATE, "PENDING");
        WorkflowStage compliance = stage(84L, 41L, "COMPLIANCE_CLEARANCE", "PENDING");
        assign(workflow, report, risk, finance, gate, compliance);
        when(approvalHistory.findByWorkflowStageIdInAndReportVersion(List.of(81L, 82L, 83L, 84L), 3))
                .thenReturn(List.of(approval(81L, 200L, 3)));
        when(approvalHistory.findByWorkflowStageIdInAndReportVersion(List.of(81L), 3))
                .thenReturn(List.of(approval(81L, 200L, 3)));
        when(approvalHistory.findByWorkflowStageIdInAndReportVersion(List.of(82L), 3))
                .thenReturn(List.of(approval(82L, 201L, 3)));
        when(queries.existsByWorkflowIdAndReportVersionAndStatusIn(41L, 3,
                List.of("OPEN", "ASSIGNED", "RESPONSE_SUBMITTED", "RESOLVED", "REOPENED"))).thenReturn(false);
        authenticate(201L, "Finance Approver", "REPORT_FINANCE_REVIEW");

        service.execute(
                "POST",
                "/api/workflows/41/approve",
                Map.of("workflowId", "41"),
                Map.of("remarks", "Finance verified"),
                List.of(2L),
                "trace-5");

        assertEquals("APPROVED", finance.getStatus());
        assertEquals("SATISFIED", gate.getStatus());
        ArgumentCaptor<WorkflowApprovalHistory> saved =
                ArgumentCaptor.forClass(WorkflowApprovalHistory.class);
        verify(approvalHistory, org.mockito.Mockito.times(2)).save(saved.capture());
        assertTrue(saved.getAllValues().stream().anyMatch(event ->
                "SYSTEM".equals(event.getActorType())
                        && event.getActorUserId() == null
                        && event.getReportVersion() == 3
                        && "INTERNAL_REGULATORY_GATE_SATISFIED".equals(event.getAction())));
    }

    @Test
    void blocksSubmissionBeforeTheAuthorizedSubmissionStage() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "PENDING");
        when(reports.findByIdForUpdate(7L)).thenReturn(Optional.of(report));
        when(workflows.findFirstByReportIdAndReportVersionOrderByCreatedAtDesc(7L, 3))
                .thenReturn(Optional.of(workflow));
        when(workflows.findByIdForUpdate(41L)).thenReturn(Optional.of(workflow));
        when(stages.findByWorkflowIdForUpdate(41L)).thenReturn(List.of(risk));
        authenticate(205L, "Regulatory Reporting Analyst", "REPORT_SUBMIT");

        assertThrows(InvalidStateException.class, () ->
                service.submitInternally("7", List.of(2L), "trace-6"));
    }

    @Test
    void rejectedWorkflowCannotAdvanceToItsNextPendingStage() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        workflow.setStatus("REJECTED");
        when(workflows.findById(41L)).thenReturn(Optional.of(workflow));
        when(workflows.findByIdForUpdate(41L)).thenReturn(Optional.of(workflow));
        when(reports.findByIdForUpdate(7L)).thenReturn(Optional.of(report(7L, 2L, 3, 100L)));
        authenticate(201L, "Finance Approver", "REPORT_FINANCE_REVIEW");

        assertThrows(InvalidStateException.class, () -> service.execute(
                "POST",
                "/api/workflows/41/approve",
                Map.of("workflowId", "41"),
                Map.of("remarks", "Continue"),
                List.of(2L),
                "trace-rejected"));
    }

    @Test
    void creatorMayExecuteInternalSubmissionAfterDistinctCurrentVersionApprovals() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        report.setApprovalStatus("APPROVED");
        report.setSubmissionStatus("NOT_SUBMITTED");
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "APPROVED");
        WorkflowStage finance = stage(82L, 41L, "FINANCE_REVIEW", "APPROVED");
        WorkflowStage gate = stage(83L, 41L, ReportWorkflowStagePolicy.INTERNAL_REGULATORY_GATE, "SATISFIED");
        WorkflowStage compliance = stage(84L, 41L, "COMPLIANCE_CLEARANCE", "APPROVED");
        WorkflowStage management = stage(85L, 41L, "MANAGEMENT_APPROVAL", "APPROVED");
        WorkflowStage submission = stage(86L, 41L, ReportWorkflowStagePolicy.SUBMISSION_EXECUTION, "PENDING");
        WorkflowStage review = stage(87L, 41L, ReportWorkflowStagePolicy.POST_SUBMISSION_REVIEW, "PENDING");
        assign(workflow, report, risk, finance, gate, compliance, management, submission, review);
        when(reports.findByIdForUpdate(7L)).thenReturn(Optional.of(report));
        when(workflows.findFirstByReportIdAndReportVersionOrderByCreatedAtDesc(7L, 3))
                .thenReturn(Optional.of(workflow));
        when(workflows.findByIdForUpdate(41L)).thenReturn(Optional.of(workflow));
        when(stages.findByWorkflowIdForUpdate(41L))
                .thenReturn(List.of(risk, finance, gate, compliance, management, submission, review));
        when(approvalHistory.findByWorkflowStageIdInAndReportVersion(
                List.of(81L, 82L, 83L, 84L, 85L, 86L, 87L), 3))
                .thenReturn(List.of(approval(81L, 101L, 3), approval(82L, 102L, 3),
                        approval(84L, 103L, 3), approval(85L, 104L, 3)));
        when(approvalHistory.findByWorkflowStageIdInAndReportVersion(List.of(81L), 3))
                .thenReturn(List.of(approval(81L, 101L, 3)));
        when(approvalHistory.findByWorkflowStageIdInAndReportVersion(List.of(82L), 3))
                .thenReturn(List.of(approval(82L, 102L, 3)));
        when(approvalHistory.findByWorkflowStageIdInAndReportVersion(List.of(84L), 3))
                .thenReturn(List.of(approval(84L, 103L, 3)));
        when(approvalHistory.findByWorkflowStageIdInAndReportVersion(List.of(85L), 3))
                .thenReturn(List.of(approval(85L, 104L, 3)));
        when(approvalHistory.findByWorkflowStageIdInAndReportVersion(List.of(83L), 3))
                .thenReturn(List.of(systemGateEvent(83L, 3)));
        when(queries.existsByWorkflowIdAndReportVersionAndStatusIn(
                41L, 3, List.of("OPEN", "ASSIGNED", "RESPONSE_SUBMITTED", "RESOLVED", "REOPENED")))
                .thenReturn(false);
        authenticate(100L, "Regulatory Reporting Analyst", "REPORT_SUBMIT");

        Map<String, Object> result = service.submitInternally("7", List.of(2L), "trace-submit");

        assertEquals("INTERNALLY_SUBMITTED", result.get("submissionStatus"));
        assertEquals("APPROVED", management.getStatus());
        assertEquals("INTERNALLY_SUBMITTED", report.getSubmissionStatus());
    }

    @Test
    void resolvedQueriesRemainOpenUntilIndependentReviewerAcceptsThem() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        report.setApprovalStatus("APPROVED");
        report.setSubmissionStatus("INTERNALLY_SUBMITTED");
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "APPROVED");
        WorkflowStage finance = stage(82L, 41L, "FINANCE_REVIEW", "APPROVED");
        WorkflowStage gate = stage(83L, 41L, ReportWorkflowStagePolicy.INTERNAL_REGULATORY_GATE, "SATISFIED");
        WorkflowStage compliance = stage(84L, 41L, "COMPLIANCE_CLEARANCE", "APPROVED");
        WorkflowStage management = stage(85L, 41L, "MANAGEMENT_APPROVAL", "APPROVED");
        WorkflowStage submission = stage(86L, 41L, ReportWorkflowStagePolicy.SUBMISSION_EXECUTION, "APPROVED");
        WorkflowStage review = stage(87L, 41L, ReportWorkflowStagePolicy.POST_SUBMISSION_REVIEW, "PENDING");
        assign(workflow, report, risk, finance, gate, compliance, management, submission, review);
        when(queries.existsByWorkflowIdAndReportVersionAndStatusIn(
                41L, 3, List.of("OPEN", "ASSIGNED", "RESPONSE_SUBMITTED", "RESOLVED", "REOPENED")))
                .thenReturn(true);
        authenticate(300L, "Regulatory Reviewer", "REPORT_REGULATORY_REVIEW");

        assertThrows(InvalidStateException.class, () -> service.execute(
                "POST",
                "/api/workflows/41/approve",
                Map.of("workflowId", "41"),
                Map.of("remarks", "Complete review"),
                List.of(2L),
                "trace-query"));

        verify(queries).existsByWorkflowIdAndReportVersionAndStatusIn(
                41L, 3, List.of("OPEN", "ASSIGNED", "RESPONSE_SUBMITTED", "RESOLVED", "REOPENED"));
    }

    @Test
    void queryResolutionCannotSilentlyTreatAnInvalidModificationFlagAsFalse() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        WorkflowQuery query = new WorkflowQuery();
        query.setId(91L);
        query.setWorkflowId(41L);
        query.setReportVersion(3);
        query.setStatus("OPEN");
        when(workflows.findById(41L)).thenReturn(Optional.of(workflow));
        when(workflows.findByIdForUpdate(41L)).thenReturn(Optional.of(workflow));
        when(reports.findById(7L)).thenReturn(Optional.of(report));
        when(reports.findByIdForUpdate(7L)).thenReturn(Optional.of(report));
        when(queries.findByIdForUpdate(91L)).thenReturn(Optional.of(query));
        authenticate(205L, "Senior Manager", "QUERY_UPDATE");

        assertThrows(InvalidRequestException.class, () -> service.execute(
                "POST",
                "/api/workflows/41/queries/91/resolve",
                Map.of("workflowId", "41", "queryId", "91"),
                Map.of("reportModified", "not-a-boolean", "resolution", "Clarified"),
                List.of(2L),
                "trace-7"));
    }

    @Test
    void managerCanResolveAResponseWithoutClaimingAnUnverifiedReportChange() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = submittedReport();
        assign(workflow, report, postSubmissionStages().toArray(WorkflowStage[]::new));
        when(workflows.findById(41L)).thenReturn(Optional.of(workflow));
        when(reports.findById(7L)).thenReturn(Optional.of(report));
        WorkflowQuery query = workflowQuery(91L, 41L, 3, "RESPONSE_SUBMITTED");
        query.setResponseText("Correction details");
        when(queries.findByIdForUpdate(91L)).thenReturn(Optional.of(query));
        when(queries.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        authenticate(205L, "Senior Manager", "QUERY_UPDATE");

        Map<String, Object> result = service.execute(
                "POST",
                "/api/workflows/41/queries/91/resolve",
                Map.of("workflowId", "41", "queryId", "91"),
                Map.of("reportModified", false, "resolution", "Clarification accepted"),
                List.of(2L),
                "trace-query-resolve");

        assertEquals(query, result.get("query"));
        assertEquals("RESOLVED", query.getStatus());
        assertEquals(205L, query.getResolvedByUserId());
        assertEquals("Clarification accepted", query.getResponseText());
        assertEquals("QUERY_RAISED", workflow.getStatus());
        verify(queryHistory).save(any(WorkflowQueryHistory.class));
    }

    @Test
    void rejectionPersistsDecisionAndClosesTheCurrentReportWorkflow() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "PENDING");
        assign(workflow, report, risk);
        authenticate(202L, "Risk Analyst", "REPORT_RISK_REVIEW");

        Map<String, Object> result = service.execute(
                "POST",
                "/api/workflows/41/reject",
                Map.of("workflowId", "41"),
                Map.of("remarks", "Evidence is insufficient"),
                List.of(2L),
                "trace-reject");

        assertEquals("REJECTED", result.get("action"));
        assertEquals("REJECTED", risk.getStatus());
        assertEquals("REJECTED", workflow.getStatus());
        assertEquals("REJECTED", report.getApprovalStatus());
        verify(workflows).save(workflow);
        verify(reports).save(report);
        ArgumentCaptor<WorkflowApprovalHistory> saved =
                ArgumentCaptor.forClass(WorkflowApprovalHistory.class);
        verify(approvalHistory).save(saved.capture());
        assertEquals("Evidence is insufficient", saved.getValue().getRemarks());
        assertEquals(3, saved.getValue().getReportVersion());
    }

    @Test
    void rejectionWithoutAReasonDoesNotChangeWorkflowState() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "PENDING");
        assign(workflow, report, risk);
        authenticate(202L, "Risk Analyst", "REPORT_RISK_REVIEW");

        assertThrows(InvalidRequestException.class, () -> service.execute(
                "POST",
                "/api/workflows/41/reject",
                Map.of("workflowId", "41"),
                Map.of(),
                List.of(2L),
                "trace-reject-empty"));

        assertEquals("PENDING", workflow.getStatus());
        assertEquals("PENDING", risk.getStatus());
        verify(approvalHistory, org.mockito.Mockito.never()).save(any());
    }

    @Test
    void workflowStageAssignmentCannotChangeThePolicyDefinedRole() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "PENDING");
        assign(workflow, report, risk);
        authenticate(300L, "Senior Manager", "WORKFLOW_ASSIGN");

        assertThrows(InvalidRequestException.class, () -> service.execute(
                "POST",
                "/api/workflows/41/assign",
                Map.of("workflowId", "41"),
                Map.of("assignedRole", "Finance Approver"),
                List.of(2L),
                "trace-assign-role"));

        verify(assignmentHistory, org.mockito.Mockito.never()).save(any());
    }

    @Test
    void seniorManagerCanReassignTheCurrentStageWithoutChangingItsPolicyRole() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "PENDING");
        assign(workflow, report, risk);
        when(assignments.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        authenticate(300L, "Senior Manager", "WORKFLOW_ASSIGN");

        Map<String, Object> result = service.execute(
                "POST",
                "/api/workflows/41/assign",
                Map.of("workflowId", "41"),
                Map.of(),
                List.of(2L),
                "trace-assign");

        WorkflowAssignment saved = (WorkflowAssignment) result.get("assignment");
        assertEquals("Risk Analyst", saved.getAssignedRole());
        assertEquals("PENDING", saved.getStatus());
        ArgumentCaptor<WorkflowAssignmentHistory> history =
                ArgumentCaptor.forClass(WorkflowAssignmentHistory.class);
        verify(assignmentHistory).save(history.capture());
        assertEquals("ASSIGNED", history.getValue().getAction());
        assertEquals(300L, history.getValue().getActorUserId());
        assertEquals(3, history.getValue().getReportVersion());
    }

    @Test
    void seniorManagerCanAssignStageToIdentityVerifiedEmployee() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        WorkflowStage risk = stage(81L, 41L, "RISK_REVIEW", "PENDING");
        assign(workflow, report, risk);
        when(assignments.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(employeeEligibility.check("EMP1006", 2L, "Risk Analyst",
                "REPORT_RISK_REVIEW", "REPORT_WORKFLOW_STAGE_ASSIGNMENT"))
                .thenReturn(new IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse(
                        true, "ELIGIBLE", "EMP1006", "Risk Analyst", "Eligible", 206L));
        authenticate(300L, "Senior Manager", "WORKFLOW_ASSIGN");

        Map<String, Object> result = service.execute(
                "POST",
                "/api/workflows/41/assign",
                Map.of("workflowId", "41"),
                Map.of("assignedEmployeeId", "EMP1006"),
                List.of(2L),
                "trace-stage-assign");

        WorkflowAssignment saved = (WorkflowAssignment) result.get("assignment");
        assertEquals(206L, saved.getAssignedUserId());
        assertEquals("Risk Analyst", saved.getAssignedRole());
        verify(employeeEligibility).check("EMP1006", 2L, "Risk Analyst",
                "REPORT_RISK_REVIEW", "REPORT_WORKFLOW_STAGE_ASSIGNMENT");
    }

    @Test
    void regulatoryReviewerCanRaiseAQueryDuringPostSubmissionReview() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = submittedReport();
        List<WorkflowStage> workflowStages = postSubmissionStages();
        assign(workflow, report, workflowStages.toArray(WorkflowStage[]::new));
        when(reports.findById(7L)).thenReturn(Optional.of(report));
        when(queries.save(any())).thenAnswer(invocation -> {
            WorkflowQuery query = invocation.getArgument(0);
            query.setId(91L);
            return query;
        });
        authenticate(300L, "Regulatory Reviewer", "REPORT_REGULATORY_REVIEW");

        Map<String, Object> result = service.execute(
                "POST",
                "/api/workflows/41/queries",
                Map.of("workflowId", "41"),
                Map.of("queryText", "Explain the reported exposure"),
                List.of(2L),
                "trace-query-open");

        WorkflowQuery query = (WorkflowQuery) result.get("query");
        assertEquals(91L, query.getId());
        assertEquals(3, query.getReportVersion());
        assertEquals("OPEN", query.getStatus());
        assertEquals(300L, query.getRaisedByUserId());
        assertEquals("QUERY_RAISED", workflow.getStatus());
        ArgumentCaptor<WorkflowQueryHistory> saved =
                ArgumentCaptor.forClass(WorkflowQueryHistory.class);
        verify(queryHistory).save(saved.capture());
        assertEquals("QUERY_RAISED", saved.getValue().getAction());
    }

    @Test
    void seniorManagerCanAssignQueryOnlyToIdentityVerifiedDelegate() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = submittedReport();
        assign(workflow, report, postSubmissionStages().toArray(WorkflowStage[]::new));
        when(reports.findById(7L)).thenReturn(Optional.of(report));
        WorkflowQuery query = workflowQuery(91L, 41L, 3, "OPEN");
        query.setRaisedByUserId(300L);
        when(queries.findByIdForUpdate(91L)).thenReturn(Optional.of(query));
        when(queries.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(employeeEligibility.check("EMP1007", 2L, "Finance Approver",
                "CALCULATION_APPROVE", "REPORT_QUERY_DELEGATION"))
                .thenReturn(new IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse(
                        true, "ELIGIBLE", "EMP1007", "Finance Approver", "Eligible", 207L));
        authenticate(205L, "Senior Manager", "QUERY_UPDATE");

        Map<String, Object> result = service.execute(
                "POST",
                "/api/workflows/41/queries/91/assign",
                Map.of("workflowId", "41", "queryId", "91"),
                Map.of("assignedRole", "Finance Approver", "assignedEmployeeId", "EMP1007"),
                List.of(2L),
                "trace-query-assign");

        assertEquals(query, result.get("query"));
        assertEquals("ASSIGNED", query.getStatus());
        assertEquals("Finance Approver", query.getAssignedRole());
        assertEquals(207L, query.getAssignedUserId());
        verify(employeeEligibility).check("EMP1007", 2L, "Finance Approver",
                "CALCULATION_APPROVE", "REPORT_QUERY_DELEGATION");
        verify(queryHistory).save(any(WorkflowQueryHistory.class));
    }

    @Test
    void queryAssignmentFailsClosedWhenIdentityRejectsTheDelegate() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = submittedReport();
        assign(workflow, report, postSubmissionStages().toArray(WorkflowStage[]::new));
        when(reports.findById(7L)).thenReturn(Optional.of(report));
        WorkflowQuery query = workflowQuery(91L, 41L, 3, "OPEN");
        when(queries.findByIdForUpdate(91L)).thenReturn(Optional.of(query));
        when(employeeEligibility.check("EMP9999", 2L, "Risk Analyst",
                "CALCULATION_EXECUTE", "REPORT_QUERY_DELEGATION"))
                .thenReturn(new IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse(
                        false, "BLOCKED", "EMP9999", "Risk Analyst", "EMPLOYEE_NOT_FOUND", null));
        authenticate(205L, "Senior Manager", "QUERY_UPDATE");

        assertThrows(AccessDeniedException.class, () -> service.execute(
                "POST",
                "/api/workflows/41/queries/91/assign",
                Map.of("workflowId", "41", "queryId", "91"),
                Map.of("assignedRole", "Risk Analyst", "assignedEmployeeId", "EMP9999"),
                List.of(2L),
                "trace-query-assign-denied"));

        assertEquals("OPEN", query.getStatus());
        org.mockito.Mockito.verify(queries, org.mockito.Mockito.never()).save(any());
        org.mockito.Mockito.verify(queryHistory, org.mockito.Mockito.never()).save(any());
    }

    @Test
    void onlyAnIndependentReviewerCanAcceptAResolvedQuery() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = submittedReport();
        assign(workflow, report, postSubmissionStages().toArray(WorkflowStage[]::new));
        when(reports.findById(7L)).thenReturn(Optional.of(report));
        WorkflowQuery query = workflowQuery(91L, 41L, 3, "RESOLVED");
        query.setRaisedByUserId(301L);
        query.setResponseByUserId(201L);
        query.setResolvedByUserId(205L);
        when(queries.findByIdForUpdate(91L)).thenReturn(Optional.of(query));
        when(queries.existsByWorkflowIdAndReportVersionAndStatusIn(
                41L, 3, List.of("OPEN", "ASSIGNED", "RESPONSE_SUBMITTED", "RESOLVED", "REOPENED")))
                .thenReturn(false);
        when(reports.findById(7L)).thenReturn(Optional.of(report));
        authenticate(300L, "Regulatory Reviewer", "REPORT_REGULATORY_REVIEW");

        Map<String, Object> result = service.execute(
                "POST",
                "/api/workflows/41/queries/91/accept",
                Map.of("workflowId", "41", "queryId", "91"),
                Map.of("remarks", "Resolution verified"),
                List.of(2L),
                "trace-query-accept");

        assertEquals(query, result.get("query"));
        assertEquals("ACCEPTED", query.getStatus());
        assertEquals("PENDING", workflow.getStatus());
        ArgumentCaptor<WorkflowQueryHistory> saved =
                ArgumentCaptor.forClass(WorkflowQueryHistory.class);
        verify(queryHistory).save(saved.capture());
        assertEquals("REVIEWER_ACCEPTED", saved.getValue().getAction());
        assertEquals("Resolution verified", saved.getValue().getRemarks());
    }

    @Test
    void reopeningAcceptedQueryClearsDelegatedCorrectionState() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = submittedReport();
        assign(workflow, report, postSubmissionStages().toArray(WorkflowStage[]::new));
        when(reports.findById(7L)).thenReturn(Optional.of(report));
        WorkflowQuery query = workflowQuery(91L, 41L, 3, "ACCEPTED");
        query.setAssignedUserId(201L);
        query.setAssignedRole("Risk Analyst");
        query.setResponseText("Correction details");
        query.setResponseByUserId(201L);
        query.setResolvedByUserId(205L);
        when(queries.findByIdForUpdate(91L)).thenReturn(Optional.of(query));
        when(queries.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        authenticate(300L, "Regulatory Reviewer", "REPORT_REGULATORY_REVIEW");

        service.execute(
                "POST",
                "/api/workflows/41/queries/91/reopen",
                Map.of("workflowId", "41", "queryId", "91"),
                Map.of("remarks", "Additional evidence required"),
                List.of(2L),
                "trace-query-reopen");

        assertEquals("REOPENED", query.getStatus());
        assertNull(query.getAssignedUserId());
        assertNull(query.getAssignedRole());
        assertNull(query.getResponseText());
        assertNull(query.getResponseByUserId());
        assertNull(query.getResolvedByUserId());
        assertEquals("QUERY_RAISED", workflow.getStatus());
        verify(queryHistory).save(any(WorkflowQueryHistory.class));
    }

    @Test
    void delegatedCorrectionRoleCanSubmitResponseToItsAssignedQuery() {
        ReportWorkflowService service = service();
        WorkflowInstance workflow = workflow(41L, 7L, 3, 100L);
        RegulatoryReport report = submittedReport();
        assign(workflow, report, postSubmissionStages().toArray(WorkflowStage[]::new));
        when(reports.findById(7L)).thenReturn(Optional.of(report));
        WorkflowQuery query = workflowQuery(91L, 41L, 3, "ASSIGNED");
        query.setAssignedUserId(201L);
        query.setAssignedRole("Risk Analyst");
        when(queries.findByIdForUpdate(91L)).thenReturn(Optional.of(query));
        when(queries.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        authenticate(201L, "Risk Analyst", "CALCULATION_EXECUTE");

        service.execute(
                "POST",
                "/api/workflows/41/queries/91/responses",
                Map.of("workflowId", "41", "queryId", "91"),
                Map.of("responseText", "Exposure calculation is corrected"),
                List.of(2L),
                "trace-query-response");

        assertEquals("RESPONSE_SUBMITTED", query.getStatus());
        assertEquals(201L, query.getResponseByUserId());
        assertEquals("Exposure calculation is corrected", query.getResponseText());
        verify(queryHistory).save(any(WorkflowQueryHistory.class));
    }

    private ReportWorkflowService service() {
        return new ReportWorkflowService(
                reports, workflows, stages, assignments, approvalHistory,
                assignmentHistory, queries, queryHistory, employeeEligibility);
    }

    private void assign(
            WorkflowInstance workflow, RegulatoryReport report, WorkflowStage... workflowStages) {
        lenient().when(workflows.findById(workflow.getId())).thenReturn(Optional.of(workflow));
        when(workflows.findByIdForUpdate(workflow.getId())).thenReturn(Optional.of(workflow));
        when(reports.findByIdForUpdate(report.getId())).thenReturn(Optional.of(report));
        when(stages.findByWorkflowIdForUpdate(workflow.getId())).thenReturn(List.of(workflowStages));
        for (WorkflowStage stage : workflowStages) {
            ReportWorkflowStagePolicy.Stage definition = ReportWorkflowStagePolicy.find(stage.getStageCode());
            if (definition.isSystemGate()) {
                continue;
            }
            WorkflowAssignment assignment = new WorkflowAssignment();
            assignment.setId(stage.getId() + 10);
            assignment.setWorkflowStageId(stage.getId());
            assignment.setAssignedRole(definition.requiredRole());
            assignment.setStatus("PENDING");
            lenient().when(assignments.findFirstByWorkflowStageIdOrderByAssignedAtDesc(stage.getId()))
                    .thenReturn(Optional.of(assignment));
        }
    }

    private WorkflowInstance workflow(Long id, Long reportId, int version, Long creatorId) {
        WorkflowInstance workflow = new WorkflowInstance();
        workflow.setId(id);
        workflow.setReportId(reportId);
        workflow.setReportVersion(version);
        workflow.setCreatedByUserId(creatorId);
        workflow.setStatus("PENDING");
        return workflow;
    }

    private RegulatoryReport report(Long id, Long bankId, int version, Long creatorId) {
        RegulatoryReport report = new RegulatoryReport();
        report.setId(id);
        report.setBankId(bankId);
        report.setReportVersion(version);
        report.setCreatedByUserId(creatorId);
        report.setGenerationStatus("GENERATED");
        report.setApprovalStatus("PENDING");
        report.setSubmissionStatus("NOT_SUBMITTED");
        return report;
    }

    private WorkflowStage stage(Long id, Long workflowId, String code, String status) {
        WorkflowStage stage = new WorkflowStage();
        stage.setId(id);
        stage.setWorkflowId(workflowId);
        stage.setStageCode(code);
        stage.setSequenceNumber((int) (id - 80));
        stage.setStatus(status);
        return stage;
    }

    private RegulatoryReport submittedReport() {
        RegulatoryReport report = report(7L, 2L, 3, 100L);
        report.setApprovalStatus("APPROVED");
        report.setSubmissionStatus("INTERNALLY_SUBMITTED");
        return report;
    }

    private List<WorkflowStage> postSubmissionStages() {
        return List.of(
                stage(81L, 41L, "RISK_REVIEW", "APPROVED"),
                stage(82L, 41L, "FINANCE_REVIEW", "APPROVED"),
                stage(83L, 41L, ReportWorkflowStagePolicy.INTERNAL_REGULATORY_GATE, "SATISFIED"),
                stage(84L, 41L, "COMPLIANCE_CLEARANCE", "APPROVED"),
                stage(85L, 41L, "MANAGEMENT_APPROVAL", "APPROVED"),
                stage(86L, 41L, ReportWorkflowStagePolicy.SUBMISSION_EXECUTION, "APPROVED"),
                stage(87L, 41L, ReportWorkflowStagePolicy.POST_SUBMISSION_REVIEW, "PENDING"));
    }

    private WorkflowQuery workflowQuery(Long id, Long workflowId, int version, String status) {
        WorkflowQuery query = new WorkflowQuery();
        query.setId(id);
        query.setWorkflowId(workflowId);
        query.setReportVersion(version);
        query.setStatus(status);
        return query;
    }

    private WorkflowApprovalHistory approval(Long stageId, Long actorId, int version) {
        WorkflowApprovalHistory history = new WorkflowApprovalHistory();
        history.setWorkflowStageId(stageId);
        history.setActorUserId(actorId);
        history.setActorType("USER");
        history.setAction("APPROVED");
        history.setOutcome("APPROVED");
        history.setReportVersion(version);
        return history;
    }

    private WorkflowApprovalHistory systemGateEvent(Long stageId, int version) {
        WorkflowApprovalHistory history = new WorkflowApprovalHistory();
        history.setWorkflowStageId(stageId);
        history.setActorType("SYSTEM");
        history.setAction("INTERNAL_REGULATORY_GATE_SATISFIED");
        history.setOutcome("SATISFIED");
        history.setReportVersion(version);
        return history;
    }

    private void authenticate(long userId, String role, String permission) {
        GatewayPrincipal principal = new GatewayPrincipal(
                Long.toString(userId),
                "EMP" + userId,
                List.of(role),
                List.of(permission),
                List.of("2"),
                "session-" + userId);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, List.of()));
    }
}
