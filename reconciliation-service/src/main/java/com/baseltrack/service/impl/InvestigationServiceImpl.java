package com.baseltrack.service.impl;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.BusinessExceptionRecord;
import com.baseltrack.entity.InvestigationCase;
import com.baseltrack.entity.InvestigationFinding;
import com.baseltrack.enums.BusinessExceptionStatus;
import com.baseltrack.enums.InvestigationStatus;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.BusinessExceptionNotFoundException;
import com.baseltrack.exception.InvalidInvestigationStateException;
import com.baseltrack.exception.InvalidInvestigatorException;
import com.baseltrack.exception.InvestigationNotFoundException;
import com.baseltrack.mapper.InvestigationMapper;
import com.baseltrack.repository.BusinessExceptionRecordRepository;
import com.baseltrack.repository.InvestigationCaseRepository;
import com.baseltrack.repository.InvestigationFindingRepository;
import com.baseltrack.service.InvestigationService;
import com.baseltrack.service.WorkflowAuditService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Owns bank-scoped investigations and append-only finding submission.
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
public class InvestigationServiceImpl implements InvestigationService {
    private final BusinessExceptionRecordRepository exceptions;
    private final InvestigationCaseRepository investigations;
    private final InvestigationFindingRepository findings;
    private final InvestigationMapper mapper;
    private final WorkflowAuditService audit;

    public InvestigationServiceImpl(
            BusinessExceptionRecordRepository exceptions,
            InvestigationCaseRepository investigations,
            InvestigationFindingRepository findings,
            InvestigationMapper mapper,
            WorkflowAuditService audit) {
        this.exceptions = exceptions;
        this.investigations = investigations;
        this.findings = findings;
        this.mapper = mapper;
        this.audit = audit;
    }

    @Override
    @PreAuthorize("hasAuthority('INVESTIGATION_UPDATE')")
    public WorkflowResponses.InvestigationEnvelope create(
            WorkflowRequests.CreateInvestigationRequest request, List<Long> bankIds, Long actorId) {
        requireBanks(bankIds);
        requireActor(actorId);
        BusinessExceptionRecord exception = exceptions.findById(request.exceptionId())
                .orElseThrow(() -> new BusinessExceptionNotFoundException(request.exceptionId()));
        requireExceptionScope(exception, bankIds);
        if (!BusinessExceptionStatus.OPEN.name().equals(exception.getStatus())) {
            throw new InvalidInvestigationStateException("Only open business exceptions can be investigated");
        }
        if (!request.assignedUserId().equals(actorId)) {
            throw new InvalidInvestigatorException();
        }

        InvestigationCase investigation = new InvestigationCase();
        investigation.setExceptionId(exception.getId());
        investigation.setAssignedUserId(actorId);
        investigation.setStatus(InvestigationStatus.OPEN.name());
        investigation = investigations.save(investigation);
        audit.record("INVESTIGATION", "CREATE", actorId,
                new AuditPayload(investigation.getId(), exception.getId(), exception.getBankId()));
        return new WorkflowResponses.InvestigationEnvelope(toResponse(investigation));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('INVESTIGATION_READ')")
    public WorkflowResponses.InvestigationEnvelope get(Long caseId, List<Long> bankIds) {
        InvestigationCase investigation = scopedCase(caseId, bankIds, false);
        return new WorkflowResponses.InvestigationEnvelope(toResponse(investigation));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('INVESTIGATION_READ')")
    public WorkflowResponses.InvestigationsEnvelope list(
            List<Long> bankIds, String status, Pageable pageable) {
        requireBanks(bankIds);
        String normalizedStatus = validateStatus(status);
        Page<InvestigationCase> page = investigations.findScoped(bankIds, normalizedStatus, pageable);
        return new WorkflowResponses.InvestigationsEnvelope(
                page.getContent().stream().map(this::toResponse).toList(),
                new WorkflowResponses.PageMetadata(page.getNumber(), page.getSize(), page.getTotalElements(),
                        page.getTotalPages(), page.isFirst(), page.isLast()));
    }

    @Override
    @PreAuthorize("hasAuthority('INVESTIGATION_UPDATE')")
    public WorkflowResponses.InvestigationFindingsResponse submitFindings(
            Long caseId, WorkflowRequests.InvestigationFindingsRequest request,
            List<Long> bankIds, Long actorId) {
        InvestigationCase investigation = scopedCase(caseId, bankIds, true);
        if (!InvestigationStatus.OPEN.name().equals(investigation.getStatus())) {
            throw new InvalidInvestigationStateException("Findings can only be submitted to an open investigation");
        }
        if (investigation.getAssignedUserId() == null || !investigation.getAssignedUserId().equals(actorId)) {
            throw new InvalidInvestigatorException();
        }

        InvestigationFinding finding = new InvestigationFinding();
        finding.setInvestigationId(investigation.getId());
        finding.setFinding(request.findings());
        finding.setActorUserId(actorId);
        finding = findings.save(finding);
        investigation.setStatus(InvestigationStatus.SUBMITTED.name());
        try {
            investigations.saveAndFlush(investigation);
        } catch (ObjectOptimisticLockingFailureException exception) {
            throw new InvalidInvestigationStateException("The investigation changed concurrently; reload it");
        }
        audit.record("INVESTIGATION", "SUBMIT_FINDING", actorId,
                new FindingAuditPayload(investigation.getId(), finding.getId()));
        List<WorkflowResponses.InvestigationFindingResponse> history =
                mapper.toFindingResponses(findings.findByInvestigationIdOrderByCreatedAtAsc(investigation.getId()));
        return new WorkflowResponses.InvestigationFindingsResponse(
                investigation.getId(), investigation.getStatus(), history);
    }

    private WorkflowResponses.InvestigationResponse toResponse(InvestigationCase investigation) {
        WorkflowResponses.InvestigationResponse response = mapper.toResponse(investigation);
        return new WorkflowResponses.InvestigationResponse(
                response.id(), response.exceptionId(), response.assignedUserId(), response.status(),
                response.createdAt(), response.completedAt(),
                mapper.toFindingResponses(findings.findByInvestigationIdOrderByCreatedAtAsc(investigation.getId())));
    }

    private InvestigationCase scopedCase(Long caseId, List<Long> bankIds, boolean lock) {
        requireBanks(bankIds);
        InvestigationCase investigation = (lock
                ? investigations.findForUpdateById(caseId)
                : investigations.findById(caseId))
                .orElseThrow(() -> new InvestigationNotFoundException(caseId));
        BusinessExceptionRecord exception = exceptions.findById(investigation.getExceptionId())
                .orElseThrow(() -> new BusinessExceptionNotFoundException(investigation.getExceptionId()));
        requireExceptionScope(exception, bankIds);
        return investigation;
    }

    private static void requireExceptionScope(BusinessExceptionRecord exception, List<Long> bankIds) {
        if (!bankIds.contains(exception.getBankId())) {
            throw new BankAccessDeniedException("Investigation resource is outside the authorized bank scope");
        }
    }

    private static String validateStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return InvestigationStatus.valueOf(status).name();
        } catch (IllegalArgumentException exception) {
            throw new com.baseltrack.exception.InvalidRequestException("Unsupported investigation status");
        }
    }

    private static void requireBanks(List<Long> bankIds) {
        if (bankIds == null || bankIds.isEmpty()) {
            throw new BankAccessDeniedException("No authorized bank scope is available");
        }
    }

    private static void requireActor(Long actorId) {
        if (actorId == null || actorId <= 0) {
            throw new BankAccessDeniedException("Authenticated user identity is unavailable");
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
    private record AuditPayload(Long investigationId, Long exceptionId, Long bankId) {
    }

        /**
     * Defines or coordinates finding audit payload business operations.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Provides the service-level contract or workflow for this module.
     */
    private record FindingAuditPayload(Long investigationId, Long findingId) {
    }
}
