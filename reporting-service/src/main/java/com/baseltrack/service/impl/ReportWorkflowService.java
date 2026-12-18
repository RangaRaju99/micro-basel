package com.baseltrack.service.impl;

import com.baseltrack.entity.*;
import com.baseltrack.client.IdentityEmployeeEligibilityClient;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.exception.InvalidStateException;
import com.baseltrack.exception.ResourceNotFoundException;
import com.baseltrack.client.IdentityEmployeeEligibilityProvider;
import com.baseltrack.repository.*;
import com.baseltrack.security.GatewayPrincipal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Defines or coordinates report workflow business operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
@Service
@Transactional
@Slf4j
public class ReportWorkflowService {
    private static final List<String> ACTIVE_QUERY_STATUSES =
            List.of("OPEN", "ASSIGNED", "RESPONSE_SUBMITTED", "RESOLVED", "REOPENED");
    private final RegulatoryReportRepository reports;
    private final WorkflowInstanceRepository workflows;
    private final WorkflowStageRepository stages;
    private final WorkflowAssignmentRepository assignments;
    private final WorkflowApprovalHistoryRepository approvalHistory;
    private final WorkflowAssignmentHistoryRepository assignmentHistory;
    private final WorkflowQueryRepository queries;
    private final WorkflowQueryHistoryRepository queryHistory;
    private final IdentityEmployeeEligibilityProvider employeeEligibility;

    public ReportWorkflowService(
            RegulatoryReportRepository reports,
            WorkflowInstanceRepository workflows,
            WorkflowStageRepository stages,
            WorkflowAssignmentRepository assignments,
            WorkflowApprovalHistoryRepository approvalHistory,
            WorkflowAssignmentHistoryRepository assignmentHistory,
            WorkflowQueryRepository queries,
            WorkflowQueryHistoryRepository queryHistory,
            IdentityEmployeeEligibilityProvider employeeEligibility) {
        this.reports = reports;
        this.workflows = workflows;
        this.stages = stages;
        this.assignments = assignments;
        this.approvalHistory = approvalHistory;
        this.assignmentHistory = assignmentHistory;
        this.queries = queries;
        this.queryHistory = queryHistory;
        this.employeeEligibility = employeeEligibility;
    }

    public Long verifiedActorId(String role, String permission, Long bankId) {
        Actor verified = actor();
        requireRoleAndPermission(verified, role, permission);
        requireBankAccess(verified, bankId);
        return verified.userId();
    }

    public Long verifiedActorIdWithPermission(String permission, Long bankId) {
        Actor verified = actor();
        if (!verified.principal().permissions().contains(permission)) {
            throw new AccessDeniedException("The verified employee lacks the required permission");
        }
        requireBankAccess(verified, bankId);
        return verified.userId();
    }

    public void verifyBankAccess(Long bankId) {
        requireBankAccess(actor(), bankId);
    }

    @PreAuthorize("hasAuthority('AUDIT_READ')")
    @Transactional(readOnly = true)
    public Map<String, Object> audit(List<Long> bankIds) {
        Long bankId = authorizedBank(bankIds);
        return Map.of(
                "approvalHistory", approvalHistory.findAllByBankId(bankId),
                "assignmentHistory", assignmentHistory.findAllByBankId(bankId),
                "queries", queries.findAllByBankId(bankId),
                "queryHistory", queryHistory.findAllByBankId(bankId));
    }

    /**
     * Creates the fixed approval workflow and its stage assignments for a generated report version.
     *
     * @param report generated report whose version will be reviewed
     * @param creatorId authenticated report creator
     * @param traceId correlation identifier recorded with workflow history
     */
    @PreAuthorize("hasAuthority('REPORT_GENERATE')")
    public void startForReportVersion(RegulatoryReport report, Long creatorId, String traceId) {
        Actor actor = actor();
        requireRoleAndPermission(actor, "Regulatory Reporting Analyst", "REPORT_GENERATE");
        requireVerifiedActorId(actor, creatorId, "A report creator must be the authenticated employee");
        authorizedBank(List.of(report.getBankId()));
        requireGeneratedReport(report);
        WorkflowInstance workflow = new WorkflowInstance();
        workflow.setReportId(report.getId());
        workflow.setReportVersion(report.getReportVersion());
        workflow.setCreatedByUserId(creatorId);
        workflow.setStatus("PENDING");
        workflow = workflows.save(workflow);

        WorkflowStage firstStage = null;
        for (int index = 0; index < ReportWorkflowStagePolicy.stages().size(); index++) {
            ReportWorkflowStagePolicy.Stage definition = ReportWorkflowStagePolicy.stages().get(index);
            WorkflowStage stage = new WorkflowStage();
            stage.setWorkflowId(workflow.getId());
            stage.setStageCode(definition.code());
            stage.setSequenceNumber(index + 1);
            stage.setStatus("PENDING");
            stage = stages.save(stage);
            if (firstStage == null) {
                firstStage = stage;
            }
            if (!definition.isSystemGate()) {
                WorkflowAssignment assignment = new WorkflowAssignment();
                assignment.setWorkflowStageId(stage.getId());
                assignment.setAssignedRole(definition.requiredRole());
                assignment.setStatus("PENDING");
                assignment = assignments.save(assignment);
                WorkflowAssignmentHistory assignmentEvent = new WorkflowAssignmentHistory();
                assignmentEvent.setWorkflowAssignmentId(assignment.getId());
                assignmentEvent.setActorUserId(creatorId);
                assignmentEvent.setAssignedRole(definition.requiredRole());
                assignmentEvent.setAction("CREATED");
                assignmentEvent.setReportVersion(report.getReportVersion());
                assignmentEvent.setTraceId(traceId);
                assignmentHistory.save(assignmentEvent);
            }
        }
        recordApproval(firstStage, creatorId, "USER", "REPORT_VERSION_CREATED", "CREATED",
                report.getReportVersion(), traceId, "Fixed report workflow created for this report version");
        log.info("REPORT_WORKFLOW_STARTED reportId={} reportVersion={} workflowId={} actorId={}",
                report.getId(), report.getReportVersion(), workflow.getId(), creatorId);
    }

    /**
     * Supersedes any unfinished workflow for the preceding report version and
     * creates the workflow for the current version.
     *
     * @param report newly generated report version
     * @param versionCreatorId authenticated creator of the new version
     * @param traceId correlation identifier recorded with workflow history
     */
    public void supersedeAndStartNewVersion(
            RegulatoryReport report, Long versionCreatorId, String traceId) {
        Actor actor = actor();
        requireRoleAndPermission(actor, "Regulatory Reporting Analyst", "REPORT_GENERATE");
        requireVerifiedActorId(actor, versionCreatorId,
                "A report version creator must be the authenticated employee");
        authorizedBank(List.of(report.getBankId()));
        requireGeneratedReport(report);
        for (WorkflowInstance workflow : workflows.findByReportIdOrderByCreatedAtDesc(report.getId())) {
            if (workflow.getReportVersion() == report.getReportVersion() - 1
                    && !Set.of("COMPLETED", "REJECTED", "SUPERSEDED").contains(workflow.getStatus())) {
                workflow.setStatus("SUPERSEDED");
                workflow.setCompletedAt(Instant.now());
                workflows.save(workflow);
            }
        }
        startForReportVersion(report, versionCreatorId, traceId);
    }

    /**
     * Routes an authorized workflow request to the matching query, decision,
     * assignment, or retrieval operation.
     *
     * @param method HTTP method
     * @param path workflow request path
     * @param variables path-variable values extracted by the controller
     * @param body request payload, if present
     * @param bankIds authenticated bank scope
     * @param traceId correlation identifier for workflow history
     * @return workflow operation result
     * @throws InvalidRequestException when the path or method is unsupported
     * @throws InvalidStateException when the requested transition is not allowed
     */
    @PreAuthorize("@reportAuthorizationGuard.isAllowed(#p0, #p1, authentication)")
    public Map<String, Object> execute(
            String method,
            String path,
            Map<String, String> variables,
            Map<String, Object> body,
            List<Long> bankIds,
            String traceId) {
        Map<String, Object> request = body == null ? Map.of() : body;
        Long bankId = authorizedBank(bankIds);
        if ("POST".equals(method) && "/api/workflows".equals(path)) {
            throw new InvalidStateException("Workflows are created only by report generation");
        }
        if (path.contains("/queries")) {
            return queries(method, path, variables, request, bankId, traceId);
        }
        if (path.endsWith("/approve") && variables.containsKey("workflowId")) {
            return decide(variables.get("workflowId"), bankId, request, traceId, true);
        }
        if (path.endsWith("/reject") && variables.containsKey("workflowId")) {
            return decide(variables.get("workflowId"), bankId, request, traceId, false);
        }
        if (path.endsWith("/assign") && variables.containsKey("workflowId")) {
            return assignStage(variables.get("workflowId"), bankId, request, traceId);
        }
        if (path.endsWith("/reassign") && variables.containsKey("workflowId")) {
            return assignStage(variables.get("workflowId"), bankId, request, traceId);
        }
        if ("GET".equals(method) && path.equals("/api/workflow-stage-masters")) {
            return Map.of("stages", ReportWorkflowStagePolicy.stages());
        }
        if ("GET".equals(method) && path.equals("/api/workflows/dashboard")) {
            return Map.of(
                    "totalWorkflows", workflows.countByBankId(bankId),
                    "pendingWorkflows", workflows.countPendingByBankId(bankId),
                    "activeAssignments", assignments.countPendingByBankId(bankId));
        }
        if (path.endsWith("/assignments") && variables.containsKey("workflowId")) {
            WorkflowInstance workflow = workflow(variables.get("workflowId"), bankId, false);
            List<WorkflowStage> workflowStages = stages.findByWorkflowIdOrderBySequenceNumber(workflow.getId());
            List<WorkflowAssignment> currentAssignments = workflowStages.stream()
                    .flatMap(stage -> assignments.findByWorkflowStageId(stage.getId()).stream())
                    .toList();
            List<WorkflowAssignmentHistory> history = currentAssignments.stream()
                    .flatMap(assignment -> assignmentHistory.findByWorkflowAssignmentIdOrderByCreatedAt(
                            assignment.getId()).stream())
                    .toList();
            return Map.of("assignments", currentAssignments, "assignmentHistory", history);
        }
        if (path.endsWith("/approval-history") && variables.containsKey("workflowId")) {
            WorkflowInstance workflow = workflow(variables.get("workflowId"), bankId, false);
            return Map.of("approvalHistory", history(workflow));
        }
        if ("GET".equals(method) && variables.containsKey("workflowId")) {
            WorkflowInstance workflow = workflow(variables.get("workflowId"), bankId, false);
            return Map.of(
                    "workflow", workflow,
                    "stages", stages.findByWorkflowIdOrderBySequenceNumber(workflow.getId()),
                    "approvalHistory", history(workflow));
        }
        if ("GET".equals(method) && path.equals("/api/workflows")) {
            return Map.of("workflows", workflows.findAllByBankId(bankId));
        }
        throw new InvalidRequestException("Unsupported report workflow operation");
    }

    /**
     * Completes the internal report-submission stage after approvals and readiness
     * checks; external regulatory filing remains blocked.
     *
     * @param reportId report identifier
     * @param bankIds authenticated bank scope
     * @param traceId correlation identifier recorded with submission history
     * @return workflow and internal-submission status
     * @throws InvalidStateException when the workflow or report is not ready for submission
     */
    @PreAuthorize("hasAuthority('REPORT_SUBMIT')")
    public Map<String, Object> submitInternally(
            String reportId, List<Long> bankIds, String traceId) {
        Actor actor = actor();
        requireRoleAndPermission(actor, "Regulatory Reporting Analyst", "REPORT_SUBMIT");
        Long bankId = authorizedBank(bankIds);
        RegulatoryReport report = report(parseId(reportId, "reportId"), bankId, true);
        WorkflowInstance workflow = currentWorkflow(report, true);
        requirePendingWorkflow(workflow);
        List<WorkflowStage> workflowStages = stages.findByWorkflowIdForUpdate(workflow.getId());
        WorkflowStage current = currentStage(workflowStages);
        requireStage(current, ReportWorkflowStagePolicy.SUBMISSION_EXECUTION);
        requireCurrentReportReady(report, workflow, false);
        if (!"NOT_SUBMITTED".equals(report.getSubmissionStatus())) {
            throw new InvalidStateException("Only a report version not previously submitted can be submitted");
        }
        assertAssignedActor(current, actor);
        assertNotPriorApprover(workflow, workflowStages, actor);
        Long submissionAuthorizerId = requireSubmissionAuthorization(
                workflowStages, workflow.getReportVersion(), report);
        if (submissionAuthorizerId.equals(actor.userId())) {
            throw new InvalidStateException("The submission authorizer and executor must be different employees");
        }
        ensureNoOpenQueries(workflow);

        current.setStatus("APPROVED");
        stages.save(current);
        WorkflowAssignment assignment = currentAssignment(current);
        if (assignment != null) {
            assignment.setStatus("COMPLETED");
            assignments.save(assignment);
        }
        report.setApprovalStatus("APPROVED");
        report.setSubmissionStatus("INTERNALLY_SUBMITTED");

        reports.save(report);
        recordApproval(current, actor.userId(), "USER", "INTERNAL_SUBMISSION_EXECUTED", "INTERNALLY_SUBMITTED",
                report.getReportVersion(), traceId,
                "Internal submission only; external regulatory filing remains blocked");
        log.info("REGULATORY_REPORT_SUBMITTED_INTERNALLY reportId={} reportVersion={} workflowId={} actorId={} externalFiling=BLOCKED",
                report.getId(), report.getReportVersion(), workflow.getId(), actor.userId());
        return Map.of(
                "workflow", workflow,
                "stage", current,
                "submissionStatus", "INTERNALLY_SUBMITTED",
                "externalFilingStatus", "BLOCKED",
                "reportVersion", report.getReportVersion());
    }

    private Map<String, Object> decide(
            String workflowId, Long bankId, Map<String, Object> body, String traceId, boolean approve) {
        Actor actor = actor();
        WorkflowInstance workflow = workflow(workflowId, bankId, true);
        requirePendingWorkflow(workflow);
        RegulatoryReport report = report(workflow.getReportId(), bankId, true);
        requireCurrentVersion(workflow, report);
        List<WorkflowStage> workflowStages = stages.findByWorkflowIdForUpdate(workflow.getId());
        WorkflowStage current = currentStage(workflowStages);
        if (current == null || ReportWorkflowStagePolicy.SUBMISSION_EXECUTION.equals(current.getStageCode())) {
            throw new InvalidStateException("The current workflow stage cannot be approved or rejected here");
        }
        ReportWorkflowStagePolicy.Stage definition = ReportWorkflowStagePolicy.find(current.getStageCode());
        requireRoleAndPermission(actor, definition.requiredRole(), definition.requiredPermission());
        requireCurrentReportReady(report, workflow,
                ReportWorkflowStagePolicy.POST_SUBMISSION_REVIEW.equals(current.getStageCode()));
        assertAssignedActor(current, actor);
        assertNotReportMaker(workflow, actor);
        assertNotPriorApprover(workflow, workflowStages, actor);
        ensureNoOpenQueries(workflow);

        String remarks = optionalText(body, "remarks", 1000);
        if (!approve && remarks.isBlank()) {
            throw new InvalidRequestException("A rejection reason is required");
        }
        String action = approve ? "APPROVED" : "REJECTED";
        current.setStatus(action);
        stages.save(current);
        WorkflowAssignment assignment = currentAssignment(current);
        if (assignment != null) {
            assignment.setStatus("COMPLETED");
            assignments.save(assignment);
        }
        recordApproval(current, actor.userId(), "USER", action, action,
                report.getReportVersion(), traceId, remarks);

        if (!approve) {
            workflow.setStatus("REJECTED");
            workflow.setCompletedAt(Instant.now());
            workflows.save(workflow);
            report.setApprovalStatus("REJECTED");

            reports.save(report);
            log.info("REPORT_WORKFLOW_DECISION_RECORDED outcome=REJECTED reportId={} reportVersion={} workflowId={} stageCode={} actorId={}",
                    report.getId(), report.getReportVersion(), workflow.getId(), current.getStageCode(),
                    actor.userId());
            return Map.of("workflow", workflow, "stage", current, "action", action);
        }

        if ("FINANCE_REVIEW".equals(current.getStageCode())) {
            satisfyInternalGate(workflowStages, report.getReportVersion(), traceId);
        }
        if ("MANAGEMENT_APPROVAL".equals(current.getStageCode())) {
            report.setApprovalStatus("APPROVED");

            reports.save(report);
        }
        if (ReportWorkflowStagePolicy.POST_SUBMISSION_REVIEW.equals(current.getStageCode())) {
            workflow.setStatus("COMPLETED");
            workflow.setCompletedAt(Instant.now());
            workflows.save(workflow);
        }
        log.info("REPORT_WORKFLOW_DECISION_RECORDED outcome=APPROVED reportId={} reportVersion={} workflowId={} stageCode={} actorId={}",
                report.getId(), report.getReportVersion(), workflow.getId(), current.getStageCode(),
                actor.userId());
        return Map.of(
                "workflow", workflow,
                "stage", current,
                "action", action,
                "reportVersion", report.getReportVersion());
    }

    private Map<String, Object> assignStage(
            String workflowId, Long bankId, Map<String, Object> body, String traceId) {
        Actor actor = actor();
        requireRoleAndPermission(actor, "Senior Manager", "WORKFLOW_ASSIGN");
        WorkflowInstance workflow = workflow(workflowId, bankId, true);
        requirePendingWorkflow(workflow);
        RegulatoryReport report = report(workflow.getReportId(), bankId, true);
        requireCurrentVersion(workflow, report);
        List<WorkflowStage> workflowStages = stages.findByWorkflowIdForUpdate(workflow.getId());
        WorkflowStage current = currentStage(workflowStages);
        if (current == null || ReportWorkflowStagePolicy.find(current.getStageCode()).isSystemGate()) {
            throw new InvalidStateException("No assignable workflow stage is pending");
        }
        ReportWorkflowStagePolicy.Stage definition = ReportWorkflowStagePolicy.find(current.getStageCode());
        String requestedRole = optionalText(body, "assignedRole", 100);
        if (!requestedRole.isBlank() && !definition.requiredRole().equals(requestedRole)) {
            throw new InvalidRequestException("The stage role is fixed by the approved workflow");
        }
        if (body.containsKey("assignedUserId")) {
            throw new InvalidRequestException("Use assignedEmployeeId for a verified employee assignment");
        }
        Long assigneeId = null;
        if (body.containsKey("assignedEmployeeId")) {
            String employeeId = requiredText(body, "assignedEmployeeId", 100);
            assigneeId = eligibleEmployeeId(employeeId, bankId, definition.requiredRole(),
                    definition.requiredPermission(), "REPORT_WORKFLOW_STAGE_ASSIGNMENT");
        }
        WorkflowAssignment assignment = currentAssignment(current);
        if (assignment == null) {
            assignment = new WorkflowAssignment();
            assignment.setWorkflowStageId(current.getId());
            assignment.setAssignedRole(definition.requiredRole());
        }
        assignment.setAssignedUserId(assigneeId);
        assignment.setAssignedRole(definition.requiredRole());
        assignment.setStatus("PENDING");
        assignment = assignments.save(assignment);

        WorkflowAssignmentHistory history = new WorkflowAssignmentHistory();
        history.setWorkflowAssignmentId(assignment.getId());
        history.setActorUserId(actor.userId());
        history.setAssignedUserId(assigneeId);
        history.setAssignedRole(definition.requiredRole());
        history.setAction("ASSIGNED");
        history.setReportVersion(report.getReportVersion());
        history.setTraceId(traceId);
        assignmentHistory.save(history);
        log.info("REPORT_WORKFLOW_STAGE_ASSIGNED workflowId={} reportVersion={} stageCode={} assignmentId={}",
                workflow.getId(), report.getReportVersion(), current.getStageCode(), assignment.getId());
        return Map.of("assignment", assignment, "assignmentHistory", history);
    }

    private Map<String, Object> queries(
            String method,
            String path,
            Map<String, String> variables,
            Map<String, Object> body,
            Long bankId,
            String traceId) {
        String workflowId = variables.get("workflowId");
        if (workflowId == null) {
            throw new InvalidRequestException("workflowId is required");
        }
        WorkflowInstance workflow = workflow(workflowId, bankId, false);
        if ("GET".equals(method) && path.endsWith("/queries")) {
            return Map.of("queries", queries.findByWorkflowIdOrderByCreatedAt(workflow.getId()));
        }
        if ("POST".equals(method) && path.endsWith("/queries")) {
            return raiseQuery(workflowId, bankId, body, traceId);
        }
        String queryId = variables.get("queryId");
        if (queryId == null) {
            throw new InvalidRequestException("queryId is required");
        }
        if ("GET".equals(method) && path.endsWith("/history")) {
            WorkflowQuery query = query(queryId, workflow.getId(), false);
            return Map.of("query", query, "history", queryHistory.findByQueryIdOrderByCreatedAt(query.getId()));
        }
        if (!"POST".equals(method)) {
            throw new InvalidRequestException("Unsupported workflow query operation");
        }
        if (path.endsWith("/assign")) {
            return assignQuery(workflowId, queryId, bankId, body, traceId);
        }
        if (path.endsWith("/responses")) {
            return submitQueryResponse(workflowId, queryId, bankId, body, traceId);
        }
        if (path.endsWith("/resolve")) {
            return resolveQuery(workflowId, queryId, bankId, body, traceId);
        }
        if (path.endsWith("/accept")) {
            return acceptQuery(workflowId, queryId, bankId, body, traceId);
        }
        if (path.endsWith("/reopen")) {
            return reopenQuery(workflowId, queryId, bankId, body, traceId);
        }
        throw new InvalidRequestException("Unsupported workflow query operation");
    }

    private Map<String, Object> raiseQuery(
            String workflowId, Long bankId, Map<String, Object> body, String traceId) {
        Actor actor = actor();
        requireRoleAndPermission(actor, "Regulatory Reviewer", "REPORT_REGULATORY_REVIEW");
        WorkflowInstance workflow = workflow(workflowId, bankId, true);
        requireActiveQueryWorkflow(workflow);
        RegulatoryReport report = report(workflow.getReportId(), bankId, true);
        requireCurrentVersion(workflow, report);
        requirePostSubmissionReview(report, workflow);
        assertNotReportMaker(workflow, actor);
        String text = requiredText(body, "queryText", 4000);

        WorkflowQuery query = new WorkflowQuery();
        query.setWorkflowId(workflow.getId());
        query.setReportVersion(report.getReportVersion());
        query.setQueryText(text);
        query.setRaisedByUserId(actor.userId());
        query.setStatus("OPEN");
        query = queries.save(query);
        recordQuery(query, actor.userId(), "QUERY_RAISED", "OPEN", text, traceId);
        workflow.setStatus("QUERY_RAISED");
        workflows.save(workflow);
        return Map.of("query", query, "workflow", workflow);
    }

    private Map<String, Object> assignQuery(
            String workflowId, String queryId, Long bankId, Map<String, Object> body, String traceId) {
        Actor actor = actor();
        requireRoleAndPermission(actor, "Senior Manager", "QUERY_UPDATE");
        WorkflowInstance workflow = workflow(workflowId, bankId, true);
        requireActiveQueryWorkflow(workflow);
        RegulatoryReport report = report(workflow.getReportId(), bankId, true);
        requirePostSubmissionReview(report, workflow);
        WorkflowQuery query = query(queryId, workflow.getId(), true);
        requireCurrentQueryVersion(query, report);
        if (!Set.of("OPEN", "REOPENED").contains(query.getStatus())) {
            throw new InvalidStateException("Only an open query can be assigned");
        }
        String role = requiredText(body, "assignedRole", 100);
        String permission = ReportWorkflowStagePolicy.queryAssignmentPermission(role);
        if (permission == null
                || ReportWorkflowStagePolicy.queryCorrectionPermissions(role).isEmpty()) {
            throw new InvalidRequestException("Query delegation role is not permitted");
        }
        String employeeId = requiredText(body, "assignedEmployeeId", 100);
        query.setAssignedUserId(eligibleEmployeeId(
                employeeId, bankId, role, permission, "REPORT_QUERY_DELEGATION"));
        query.setAssignedRole(role);
        query.setStatus("ASSIGNED");

        query = queries.save(query);
        recordQuery(query, actor.userId(), "ASSIGNED", query.getStatus(),
                "Assigned to an eligible " + role, traceId);
        return Map.of("query", query);
    }

    private Long eligibleEmployeeId(
            String employeeId, Long bankId, String role, String permission, String operation) {
        IdentityEmployeeEligibilityClient.EmployeeEligibilityResponse eligibility =
                employeeEligibility.check(employeeId, bankId, role, permission, operation);
        if (!eligibility.eligible() || eligibility.userId() == null || eligibility.userId() <= 0) {
            throw new AccessDeniedException("The selected employee is not eligible for this assignment");
        }
        return eligibility.userId();
    }

    private Map<String, Object> submitQueryResponse(
            String workflowId, String queryId, Long bankId, Map<String, Object> body, String traceId) {
        Actor actor = actor();
        WorkflowInstance workflow = workflow(workflowId, bankId, true);
        requireActiveQueryWorkflow(workflow);
        RegulatoryReport report = report(workflow.getReportId(), bankId, true);
        requirePostSubmissionReview(report, workflow);
        WorkflowQuery query = query(queryId, workflow.getId(), true);
        requireCurrentQueryVersion(query, report);
        if (!"ASSIGNED".equals(query.getStatus())) {
            throw new InvalidStateException("The query must be assigned before a delegated response");
        }
        requireDelegatedCorrectionRole(actor, query);
        String response = requiredText(body, "responseText", 4000);
        query.setResponseText(response);
        query.setResponseByUserId(actor.userId());
        query.setStatus("RESPONSE_SUBMITTED");

        query = queries.save(query);
        recordQuery(query, actor.userId(), "RESPONSE_SUBMITTED", query.getStatus(), response, traceId);
        return Map.of("query", query);
    }

    private Map<String, Object> resolveQuery(
            String workflowId, String queryId, Long bankId, Map<String, Object> body, String traceId) {
        Actor actor = actor();
        requireRoleAndPermission(actor, "Senior Manager", "QUERY_UPDATE");
        WorkflowInstance workflow = workflow(workflowId, bankId, true);
        requireActiveQueryWorkflow(workflow);
        RegulatoryReport report = report(workflow.getReportId(), bankId, true);
        WorkflowQuery query = query(queryId, workflow.getId(), true);
        requireCurrentQueryVersion(query, report);
        if (!Set.of("OPEN", "REOPENED", "RESPONSE_SUBMITTED").contains(query.getStatus())) {
            throw new InvalidStateException("The query is not ready for management resolution");
        }
        Object modifiedValue = body.get("reportModified");
        if (modifiedValue != null && !(modifiedValue instanceof Boolean)) {
            throw new InvalidRequestException("reportModified must be a boolean");
        }
        if (Boolean.TRUE.equals(modifiedValue)) {
            throw new InvalidStateException(
                    "Report changes are blocked until the owning upstream service can provide verified correction evidence");
        }
        requirePostSubmissionReview(report, workflow);
        String resolution = requiredText(body, "resolution", 4000);
        query.setResolvedByUserId(actor.userId());
        query.setResponseText(resolution);
        query.setStatus("RESOLVED");

        query = queries.save(query);
        recordQuery(query, actor.userId(), "MANAGEMENT_RESOLVED", query.getStatus(),
                resolution, traceId);
        workflow.setStatus("QUERY_RAISED");
        workflows.save(workflow);
        return Map.of("query", query, "workflow", workflow);
    }

    private Map<String, Object> acceptQuery(
            String workflowId, String queryId, Long bankId, Map<String, Object> body, String traceId) {
        Actor actor = actor();
        requireRoleAndPermission(actor, "Regulatory Reviewer", "REPORT_REGULATORY_REVIEW");
        WorkflowInstance workflow = workflow(workflowId, bankId, true);
        requireActiveQueryWorkflow(workflow);
        RegulatoryReport report = report(workflow.getReportId(), bankId, true);
        requirePostSubmissionReview(report, workflow);
        WorkflowQuery query = query(queryId, workflow.getId(), true);
        requireCurrentQueryVersion(query, report);
        assertNotReportMaker(workflow, actor);
        if (!"RESOLVED".equals(query.getStatus())) {
            throw new InvalidStateException("Only an unchanged-version resolution can be accepted");
        }
        if (Objects.equals(query.getRaisedByUserId(), actor.userId())
                || Objects.equals(query.getResponseByUserId(), actor.userId())
                || Objects.equals(query.getResolvedByUserId(), actor.userId())) {
            throw new InvalidStateException("The query reviewer must be independent of its prior participants");
        }
        query.setStatus("ACCEPTED");

        queries.save(query);
        recordQuery(query, actor.userId(), "REVIEWER_ACCEPTED", query.getStatus(),
                optionalText(body, "remarks", 1000), traceId);
        workflow.setStatus(queries.existsByWorkflowIdAndReportVersionAndStatusIn(
                workflow.getId(), workflow.getReportVersion(), ACTIVE_QUERY_STATUSES)
                ? "QUERY_RAISED" : "PENDING");
        workflows.save(workflow);
        return Map.of("query", query);
    }

    private Map<String, Object> reopenQuery(
            String workflowId, String queryId, Long bankId, Map<String, Object> body, String traceId) {
        Actor actor = actor();
        requireRoleAndPermission(actor, "Regulatory Reviewer", "REPORT_REGULATORY_REVIEW");
        WorkflowInstance workflow = workflow(workflowId, bankId, true);
        requireActiveQueryWorkflow(workflow);
        RegulatoryReport report = report(workflow.getReportId(), bankId, true);
        requirePostSubmissionReview(report, workflow);
        WorkflowQuery query = query(queryId, workflow.getId(), true);
        requireCurrentQueryVersion(query, report);
        assertNotReportMaker(workflow, actor);
        if (!Set.of("RESOLVED", "ACCEPTED").contains(query.getStatus())) {
            throw new InvalidStateException("Only a resolved or accepted query can be reopened");
        }
        query.setAssignedRole(null);
        query.setAssignedUserId(null);
        query.setResponseText(null);
        query.setResponseByUserId(null);
        query.setResolvedByUserId(null);
        query.setStatus("REOPENED");

        query = queries.save(query);
        workflow.setStatus("QUERY_RAISED");
        workflows.save(workflow);
        recordQuery(query, actor.userId(), "REOPENED", query.getStatus(),
                optionalText(body, "remarks", 1000), traceId);
        return Map.of("query", query, "workflow", workflow);
    }

    private void requireDelegatedCorrectionRole(Actor actor, WorkflowQuery query) {
        GatewayPrincipal principal = actor.principal();
        if (query.getAssignedUserId() == null || !query.getAssignedUserId().equals(actor.userId())
                || !principal.roles().contains(query.getAssignedRole())) {
            throw new AccessDeniedException("The query is not assigned to this employee and role");
        }
        Set<String> allowedPermissions =
                ReportWorkflowStagePolicy.queryCorrectionPermissions(query.getAssignedRole());
        if (allowedPermissions.isEmpty()
                || allowedPermissions.stream().noneMatch(principal.permissions()::contains)) {
            throw new AccessDeniedException("The employee lacks an approved correction permission");
        }
    }

    private void satisfyInternalGate(
            List<WorkflowStage> workflowStages,
            int reportVersion,
            String traceId) {
        WorkflowStage risk = requiredStage(workflowStages, "RISK_REVIEW");
        WorkflowStage finance = requiredStage(workflowStages, "FINANCE_REVIEW");
        if (!"APPROVED".equals(risk.getStatus()) || !"APPROVED".equals(finance.getStatus())) {
            throw new InvalidStateException("Risk and Finance approval are both required for the internal gate");
        }
        Long riskActor = approvedBy(risk, reportVersion);
        Long financeActor = approvedBy(finance, reportVersion);
        if (riskActor.equals(financeActor)) {
            throw new InvalidStateException("Risk and Finance approvals must be performed by independent employees");
        }
        WorkflowStage gate = workflowStages.stream()
                .filter(stage -> ReportWorkflowStagePolicy.INTERNAL_REGULATORY_GATE.equals(stage.getStageCode()))
                .findFirst()
                .orElseThrow(() -> new InvalidStateException("The internal regulatory gate is missing"));
        if (!"PENDING".equals(gate.getStatus())) {
            throw new InvalidStateException("The internal regulatory gate is not pending");
        }
        gate.setStatus("SATISFIED");
        stages.save(gate);
        recordApproval(gate, null, "SYSTEM", "INTERNAL_REGULATORY_GATE_SATISFIED", "SATISFIED",
                reportVersion, traceId,
                "Risk and Finance reviews completed; internal regulatory gate satisfied by policy");
    }

    private Long requireSubmissionAuthorization(
            List<WorkflowStage> workflowStages, int reportVersion, RegulatoryReport report) {
        if (!"APPROVED".equals(report.getApprovalStatus())) {
            throw new InvalidStateException("Management has not authorized submission for this report version");
        }
        Set<Long> approverIds = new HashSet<>();
        for (String code : List.of(
                "RISK_REVIEW", "FINANCE_REVIEW", "COMPLIANCE_CLEARANCE", "MANAGEMENT_APPROVAL")) {
            WorkflowStage stage = requiredStage(workflowStages, code);
            if (!"APPROVED".equals(stage.getStatus())) {
                throw new InvalidStateException("Mandatory approval stage is incomplete: " + code);
            }
            Long approverId = approvedBy(stage, reportVersion);
            if (!approverIds.add(approverId)) {
                throw new InvalidStateException("Mandatory approval stages require distinct employees");
            }
        }
        WorkflowStage gate = requiredStage(workflowStages, ReportWorkflowStagePolicy.INTERNAL_REGULATORY_GATE);
        List<WorkflowApprovalHistory> gateEvents = approvalHistory
                .findByWorkflowStageIdInAndReportVersion(List.of(gate.getId()), reportVersion).stream()
                .filter(event -> "SYSTEM".equals(event.getActorType())
                        && "INTERNAL_REGULATORY_GATE_SATISFIED".equals(event.getAction())
                        && "SATISFIED".equals(event.getOutcome()))
                .toList();
        if (!"SATISFIED".equals(gate.getStatus()) || gateEvents.size() != 1) {
            throw new InvalidStateException("The current-version internal regulatory gate is not satisfied");
        }
        return approvedBy(requiredStage(workflowStages, "MANAGEMENT_APPROVAL"), reportVersion);
    }

    private Long approvedBy(WorkflowStage stage, int reportVersion) {
        List<Long> stageIds = List.of(stage.getId());
        List<Long> actors = approvalHistory
                .findByWorkflowStageIdInAndReportVersion(stageIds, reportVersion).stream()
                .filter(event -> "USER".equals(event.getActorType())
                        && "APPROVED".equals(event.getAction())
                        && "APPROVED".equals(event.getOutcome())
                        && event.getActorUserId() != null)
                .map(WorkflowApprovalHistory::getActorUserId)
                .distinct()
                .toList();
        if (actors.size() != 1) {
            throw new InvalidStateException(
                    "A unique persisted current-version approval is required for stage " + stage.getStageCode());
        }
        return actors.get(0);
    }

    private WorkflowStage requiredStage(List<WorkflowStage> workflowStages, String stageCode) {
        return workflowStages.stream()
                .filter(stage -> stageCode.equals(stage.getStageCode()))
                .findFirst()
                .orElseThrow(() -> new InvalidStateException("Required workflow stage is missing: " + stageCode));
    }

    private void assertNotPriorApprover(
            WorkflowInstance workflow, List<WorkflowStage> workflowStages, Actor actor) {
        List<Long> stageIds = workflowStages.stream().map(WorkflowStage::getId).toList();
        boolean alreadyActed = approvalHistory
                .findByWorkflowStageIdInAndReportVersion(stageIds, workflow.getReportVersion())
                .stream()
                .anyMatch(history -> Objects.equals(actor.userId(), history.getActorUserId())
                        && Set.of("APPROVED", "REJECTED", "INTERNAL_SUBMISSION_EXECUTED")
                        .contains(history.getAction()));
        if (alreadyActed) {
            throw new InvalidStateException("An employee may perform only one independent approval stage per report version");
        }
    }

    private void assertNotReportMaker(WorkflowInstance workflow, Actor actor) {
        if (workflow.getCreatedByUserId() == null) {
            throw new InvalidStateException("Report creator provenance is unavailable; approval is blocked");
        }
        if (workflow.getCreatedByUserId().equals(actor.userId())) {
            throw new InvalidStateException("The report version creator cannot independently approve their own report");
        }
    }

    private void requireVerifiedActorId(Actor actor, Long suppliedId, String message) {
        if (suppliedId == null || suppliedId.longValue() != actor.userId()) {
            throw new AccessDeniedException(message);
        }
    }

    private void requirePendingWorkflow(WorkflowInstance workflow) {
        if (!"PENDING".equals(workflow.getStatus())) {
            throw new InvalidStateException("Only a pending workflow may advance");
        }
    }

    private void requireActiveQueryWorkflow(WorkflowInstance workflow) {
        if (!Set.of("PENDING", "QUERY_RAISED").contains(workflow.getStatus())) {
            throw new InvalidStateException("Queries cannot change a rejected, superseded or completed workflow");
        }
    }

    private Long authorizedBank(List<Long> bankIds) {
        Long bankId = uniqueBank(bankIds);
        requireBankAccess(actor(), bankId);
        return bankId;
    }

    private void requireBankAccess(Actor actor, Long bankId) {
        if (bankId == null || !actor.principal().bankIds().contains(bankId.toString())) {
            throw new BankAccessDeniedException("Requested bank is outside the authenticated bank scope");
        }
    }

    private void requireGeneratedReport(RegulatoryReport report) {
        if (!"GENERATED".equals(report.getGenerationStatus())
                || report.getFileReference() == null
                || report.getFileReference().isBlank()
                || report.isArchived()
                || !"PENDING".equals(report.getApprovalStatus())
                || !"NOT_SUBMITTED".equals(report.getSubmissionStatus())) {
            throw new InvalidStateException(
                    "A verified, non-archived generated report file is required before workflow creation");
        }
    }

    private void requirePostSubmissionReview(RegulatoryReport report, WorkflowInstance workflow) {
        requireCurrentReportReady(report, workflow, true);
        WorkflowStage current = currentStage(stages.findByWorkflowIdForUpdate(workflow.getId()));
        requireStage(current, ReportWorkflowStagePolicy.POST_SUBMISSION_REVIEW);
    }

    private void assertAssignedActor(WorkflowStage stage, Actor actor) {
        WorkflowAssignment assignment = currentAssignment(stage);
        if (assignment == null) {
            throw new InvalidStateException("The required workflow assignment is missing");
        }
        ReportWorkflowStagePolicy.Stage definition = ReportWorkflowStagePolicy.find(stage.getStageCode());
        if (!definition.requiredRole().equals(assignment.getAssignedRole())) {
            throw new InvalidStateException("The workflow assignment does not match the approved stage role");
        }
        if (assignment.getAssignedUserId() != null
                && !assignment.getAssignedUserId().equals(actor.userId())) {
            throw new AccessDeniedException("The workflow stage is assigned to another employee");
        }
        if (assignment.getStatus() != null && !"PENDING".equals(assignment.getStatus())) {
            throw new InvalidStateException("The workflow assignment is no longer active");
        }
    }

    private void requireCurrentReportReady(RegulatoryReport report, WorkflowInstance workflow, boolean submitted) {
        if (!"GENERATED".equals(report.getGenerationStatus())) {
            throw new InvalidStateException("Only a generated report version may enter an approval stage");
        }
        requireCurrentVersion(workflow, report);
        if (submitted && !"INTERNALLY_SUBMITTED".equals(report.getSubmissionStatus())) {
            throw new InvalidStateException("Independent review requires internal submission");
        }
    }

    private void requireCurrentVersion(WorkflowInstance workflow, RegulatoryReport report) {
        if (workflow.getReportVersion() != report.getReportVersion()) {
            throw new InvalidStateException("The workflow is bound to an obsolete report version");
        }
    }

    private void requireCurrentQueryVersion(WorkflowQuery query, RegulatoryReport report) {
        if (query.getReportVersion() != report.getReportVersion()) {
            throw new InvalidStateException("The query is bound to an obsolete report version");
        }
    }

    private void ensureNoOpenQueries(WorkflowInstance workflow) {
        if (queries.existsByWorkflowIdAndReportVersionAndStatusIn(
                workflow.getId(), workflow.getReportVersion(), ACTIVE_QUERY_STATUSES)) {
            throw new InvalidStateException("All regulatory queries must be resolved before review can complete");
        }
    }

    private WorkflowStage currentStage(List<WorkflowStage> workflowStages) {
        List<WorkflowStage> orderedStages = workflowStages.stream()
                .sorted(Comparator.comparingInt(WorkflowStage::getSequenceNumber))
                .toList();
        for (WorkflowStage stage : orderedStages) {
            String status = stage.getStatus();
            if ("REJECTED".equals(status) || "SUPERSEDED".equals(status)) {
                throw new InvalidStateException("A rejected or superseded stage prevents workflow advancement");
            }
            if ("PENDING".equals(status)) {
                return stage;
            }
            if ("APPROVED".equals(status)) {
                continue;
            }
            if (ReportWorkflowStagePolicy.INTERNAL_REGULATORY_GATE.equals(stage.getStageCode())
                    && "SATISFIED".equals(status)) {
                continue;
            }
            throw new InvalidStateException("A prior workflow stage has not completed successfully");
        }
        return null;
    }

    private void requireStage(WorkflowStage stage, String code) {
        if (stage == null || !code.equals(stage.getStageCode())) {
            throw new InvalidStateException("The required workflow stage is not currently active");
        }
    }

    private WorkflowAssignment currentAssignment(WorkflowStage stage) {
        return assignments.findFirstByWorkflowStageIdOrderByAssignedAtDesc(stage.getId()).orElse(null);
    }

    private List<WorkflowApprovalHistory> history(WorkflowInstance workflow) {
        return stages.findByWorkflowIdOrderBySequenceNumber(workflow.getId()).stream()
                .flatMap(stage -> approvalHistory.findByWorkflowStageIdOrderByCreatedAtDesc(stage.getId()).stream())
                .filter(item -> item.getReportVersion() == workflow.getReportVersion())
                .toList();
    }

    private WorkflowInstance currentWorkflow(RegulatoryReport report, boolean lock) {
        return workflows.findFirstByReportIdAndReportVersionOrderByCreatedAtDesc(
                        report.getId(), report.getReportVersion())
                .map(item -> lock
                        ? workflows.findByIdForUpdate(item.getId()).orElseThrow()
                        : item)
                .orElseThrow(() -> new InvalidStateException("The current report version has no workflow"));
    }

    private WorkflowInstance workflow(String id, Long bankId, boolean lock) {
        Long workflowId = parseId(id, "workflowId");
        WorkflowInstance workflow;
        if (lock) {
            WorkflowInstance snapshot = workflows.findById(workflowId)
                    .orElseThrow(() -> new ResourceNotFoundException("Workflow not found"));
            report(snapshot.getReportId(), bankId, true);
            workflow = workflows.findByIdForUpdate(workflowId)
                    .orElseThrow(() -> new ResourceNotFoundException("Workflow not found"));
            if (!snapshot.getReportId().equals(workflow.getReportId())) {
                throw new InvalidStateException("Workflow report association changed during the operation");
            }
        } else {
            workflow = workflows.findById(workflowId)
                    .orElseThrow(() -> new ResourceNotFoundException("Workflow not found"));
            report(workflow.getReportId(), bankId, false);
        }
        return workflow;
    }

    private RegulatoryReport report(Long id, Long bankId, boolean lock) {
        RegulatoryReport report = (lock
                ? reports.findByIdForUpdate(id)
                : reports.findById(id))
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));
        if (!bankId.equals(report.getBankId())) {
            throw new BankAccessDeniedException("Report is outside bank scope");
        }
        return report;
    }

    private boolean isReportInBank(Long reportId, Long bankId) {
        return reports.findById(reportId)
                .map(report -> bankId.equals(report.getBankId()))
                .orElse(false);
    }

    private WorkflowQuery query(String id, Long workflowId, boolean lock) {
        WorkflowQuery query = (lock
                ? queries.findByIdForUpdate(parseId(id, "queryId"))
                : queries.findById(parseId(id, "queryId")))
                .orElseThrow(() -> new ResourceNotFoundException("Workflow query not found"));
        if (!workflowId.equals(query.getWorkflowId())) {
            throw new ResourceNotFoundException("Workflow query not found");
        }
        return query;
    }

    private void recordApproval(
            WorkflowStage stage,
            Long actorId,
            String actorType,
            String action,
            String outcome,
            int version,
            String traceId,
            String remarks) {
        WorkflowApprovalHistory history = new WorkflowApprovalHistory();
        history.setWorkflowStageId(stage.getId());
        history.setActorUserId(actorId);
        history.setActorType(actorType);
        history.setAction(action);
        history.setOutcome(outcome);
        history.setReportVersion(version);
        history.setTraceId(traceId);
        history.setRemarks(remarks);
        approvalHistory.save(history);
    }

    private void recordQuery(
            WorkflowQuery query,
            Long actorId,
            String action,
            String outcome,
            String remarks,
            String traceId) {
        WorkflowQueryHistory history = new WorkflowQueryHistory();
        history.setQueryId(query.getId());
        history.setActorUserId(actorId);
        history.setReportVersion(query.getReportVersion());
        history.setAction(action);
        history.setOutcome(outcome);
        history.setRemarks(remarks);
        history.setTraceId(traceId);
        queryHistory.save(history);
    }

    private void requireRoleAndPermission(Actor actor, String role, String permission) {
        if (role == null || permission == null
                || !actor.principal().roles().contains(role)
                || !actor.principal().permissions().contains(permission)) {
            throw new AccessDeniedException("The verified employee lacks the required stage role or permission");
        }
    }

    private Actor actor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof GatewayPrincipal principal)) {
            throw new AccessDeniedException("A verified internal identity is required");
        }
        try {
            long userId = Long.parseLong(principal.userId());
            if (userId <= 0) {
                throw new NumberFormatException();
            }
            return new Actor(userId, principal);
        } catch (NumberFormatException exception) {
            throw new AccessDeniedException("The verified employee identity is invalid");
        }
    }

    private static Long uniqueBank(List<Long> bankIds) {
        if (bankIds == null || bankIds.size() != 1 || bankIds.get(0) == null || bankIds.get(0) <= 0) {
            throw new BankAccessDeniedException("A single unambiguous authorized bank is required");
        }
        return bankIds.get(0);
    }

    private static Long requiredId(Map<String, Object> body, String key) {
        Long id = optionalId(body, key);
        if (id == null) {
            throw new InvalidRequestException(key + " must be a positive integer");
        }
        return id;
    }

    private static Long optionalId(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        try {
            long id = Long.parseLong(String.valueOf(value));
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException exception) {
            throw new InvalidRequestException(key + " must be a positive integer");
        }
    }

    private static Long parseId(String value, String key) {
        try {
            long id = Long.parseLong(value);
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (RuntimeException exception) {
            throw new InvalidRequestException(key + " must be a positive integer");
        }
    }

    private static String requiredText(Map<String, Object> body, String key, int maxLength) {
        String value = optionalText(body, key, maxLength);
        if (value.isBlank()) {
            throw new InvalidRequestException(key + " is required");
        }
        return value;
    }

    private static String optionalText(Map<String, Object> body, String key, int maxLength) {
        Object value = body.get(key);
        String text = value == null ? "" : String.valueOf(value).trim();
        if (text.length() > maxLength) {
            throw new InvalidRequestException(key + " exceeds the maximum length");
        }
        return text;
    }

        /**
     * Defines or coordinates actor business operations.
     *
     * Module: Regulatory Reporting & Workflow Service
     *
     * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
     *
     * Responsibilities:
     * - Provides the service-level contract or workflow for this module.
     */
    private record Actor(long userId, GatewayPrincipal principal) {
    }
}
