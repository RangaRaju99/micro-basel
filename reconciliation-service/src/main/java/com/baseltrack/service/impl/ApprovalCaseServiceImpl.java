package com.baseltrack.service.impl;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.ApprovalCase;
import com.baseltrack.entity.BusinessExceptionRecord;
import com.baseltrack.entity.InvestigationCase;
import com.baseltrack.enums.ApprovalStatus;
import com.baseltrack.enums.InvestigationStatus;
import com.baseltrack.exception.ApprovalCaseNotFoundException;
import com.baseltrack.exception.ApprovalConflictException;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.BusinessExceptionNotFoundException;
import com.baseltrack.exception.DuplicateApprovalCaseException;
import com.baseltrack.exception.InvalidApprovalStateException;
import com.baseltrack.exception.InvestigationNotFoundException;
import com.baseltrack.exception.MakerCheckerViolationException;
import com.baseltrack.mapper.ApprovalCaseMapper;
import com.baseltrack.repository.ApprovalCaseRepository;
import com.baseltrack.repository.BusinessExceptionRecordRepository;
import com.baseltrack.repository.InvestigationCaseRepository;
import com.baseltrack.service.ApprovalCaseService;
import com.baseltrack.service.WorkflowAuditService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/** Enforces one approval decision per submitted investigation with trusted actor identity.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
@Transactional
@Slf4j
public class ApprovalCaseServiceImpl implements ApprovalCaseService {
    private final ApprovalCaseRepository approvals;
    private final InvestigationCaseRepository investigations;
    private final BusinessExceptionRecordRepository exceptions;
    private final ApprovalCaseMapper mapper;
    private final WorkflowAuditService audit;

    public ApprovalCaseServiceImpl(
            ApprovalCaseRepository approvals,
            InvestigationCaseRepository investigations,
            BusinessExceptionRecordRepository exceptions,
            ApprovalCaseMapper mapper,
            WorkflowAuditService audit) {
        this.approvals = approvals;
        this.investigations = investigations;
        this.exceptions = exceptions;
        this.mapper = mapper;
        this.audit = audit;
    }

    @Override
    @PreAuthorize("hasAuthority('APPROVAL_UPDATE')")
    public WorkflowResponses.ApprovalCaseEnvelope create(
            WorkflowRequests.CreateApprovalCaseRequest request, List<Long> bankIds, Long actorId) {
        requireActor(actorId);
        InvestigationCase investigation = scopedInvestigation(request.investigationId(), bankIds, true);
        if (!InvestigationStatus.SUBMITTED.name().equals(investigation.getStatus())) {
            throw new InvalidApprovalStateException("Only submitted investigations may enter approval");
        }
        if (approvals.existsByInvestigationId(investigation.getId())) {
            throw new DuplicateApprovalCaseException(investigation.getId());
        }

        ApprovalCase approval = new ApprovalCase();
        approval.setInvestigationId(investigation.getId());
        approval.setStatus(ApprovalStatus.PENDING.name());
        approval.setRemarks(request.remarks());
        try {
            approval = approvals.saveAndFlush(approval);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateApprovalCaseException(investigation.getId());
        }
        audit.record("APPROVAL_CASE", "CREATE", actorId,
                new AuditPayload(approval.getId(), investigation.getId(), "PENDING"));
        log.info("APPROVAL_CASE_CREATED approvalId={} investigationId={} actorId={}",
                approval.getId(), investigation.getId(), actorId);
        return new WorkflowResponses.ApprovalCaseEnvelope(mapper.toResponse(approval));
    }

    @Override
    @PreAuthorize("hasAuthority('APPROVAL_UPDATE')")
    public WorkflowResponses.ApprovalCaseEnvelope approve(
            Long approvalId, WorkflowRequests.ApproveCaseRequest request,
            List<Long> bankIds, Long actorId) {
        return decide(approvalId, request.remarks(), bankIds, actorId, true);
    }

    @Override
    @PreAuthorize("hasAuthority('APPROVAL_UPDATE')")
    public WorkflowResponses.ApprovalCaseEnvelope reject(
            Long approvalId, WorkflowRequests.RejectCaseRequest request,
            List<Long> bankIds, Long actorId) {
        return decide(approvalId, request.remarks(), bankIds, actorId, false);
    }

    private WorkflowResponses.ApprovalCaseEnvelope decide(
            Long approvalId, String remarks, List<Long> bankIds, Long actorId, boolean approve) {
        requireBanks(bankIds);
        requireActor(actorId);
        if (!approve && (remarks == null || remarks.isBlank())) {
            throw new InvalidApprovalStateException("A rejection reason is required");
        }
        ApprovalCase approval = approvals.findScopedForUpdate(approvalId, bankIds)
                .orElseThrow(() -> new ApprovalCaseNotFoundException(approvalId));
        if (!ApprovalStatus.PENDING.name().equals(approval.getStatus())) {
            throw new InvalidApprovalStateException("Approval case has already been decided");
        }
        InvestigationCase investigation = scopedInvestigation(approval.getInvestigationId(), bankIds, true);
        if (!InvestigationStatus.SUBMITTED.name().equals(investigation.getStatus())) {
            throw new InvalidApprovalStateException("The investigation is no longer eligible for approval");
        }
        if (investigation.getAssignedUserId() != null
                && investigation.getAssignedUserId().equals(actorId)) {
            throw new MakerCheckerViolationException();
        }

        approval.setActorUserId(actorId);
        approval.setRemarks(remarks);
        approval.setDecidedAt(Instant.now());
        String decision = approve ? ApprovalStatus.APPROVED.name() : ApprovalStatus.REJECTED.name();
        approval.setStatus(decision);
        investigation.setStatus(approve
                ? InvestigationStatus.APPROVED.name()
                : InvestigationStatus.REJECTED.name());
        investigation.setCompletedAt(Instant.now());
        try {
            investigations.saveAndFlush(investigation);
            approval = approvals.saveAndFlush(approval);
        } catch (ObjectOptimisticLockingFailureException exception) {
            throw new ApprovalConflictException();
        }
        audit.record("APPROVAL_CASE", decision, actorId,
                new AuditPayload(approval.getId(), investigation.getId(), decision));
        log.info("APPROVAL_CASE_DECIDED approvalId={} investigationId={} actorId={} outcome={}",
                approval.getId(), investigation.getId(), actorId, decision);
        return new WorkflowResponses.ApprovalCaseEnvelope(mapper.toResponse(approval));
    }

    private InvestigationCase scopedInvestigation(Long investigationId, List<Long> bankIds, boolean lock) {
        requireBanks(bankIds);
        InvestigationCase investigation = (lock
                ? investigations.findForUpdateById(investigationId)
                : investigations.findById(investigationId))
                .orElseThrow(() -> new InvestigationNotFoundException(investigationId));
        BusinessExceptionRecord exception = exceptions.findById(investigation.getExceptionId())
                .orElseThrow(() -> new BusinessExceptionNotFoundException(investigation.getExceptionId()));
        if (!bankIds.contains(exception.getBankId())) {
            throw new BankAccessDeniedException("Approval resource is outside the authorized bank scope");
        }
        return investigation;
    }

    private static void requireBanks(List<Long> bankIds) {
        if (bankIds == null || bankIds.isEmpty() || bankIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new BankAccessDeniedException("No authorized bank scope is available");
        }
    }

    private static void requireActor(Long actorId) {
        if (actorId == null || actorId <= 0) {
            throw new BankAccessDeniedException("Authenticated approver identity is unavailable");
        }
    }

        /**
     * Defines or coordinates audit payload business operations.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Provides the service-level contract or workflow for this module.
     */
    private record AuditPayload(Long approvalId, Long investigationId, String status) {
    }
}
