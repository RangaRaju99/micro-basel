package com.baseltrack.service.impl;

import com.baseltrack.entity.*;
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

    private ReportWorkflowService service() {
        return new ReportWorkflowService(
                reports, workflows, stages, assignments, approvalHistory,
                assignmentHistory, queries, queryHistory);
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
