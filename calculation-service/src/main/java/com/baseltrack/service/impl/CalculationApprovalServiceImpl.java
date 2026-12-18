package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.CalculationApprovalRequest;
import com.baseltrack.dto.request.CalculationRequests.CalculationRejectionRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationApprovalResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationRejectionResponse;
import com.baseltrack.entity.CalculationApproval;
import com.baseltrack.enums.CalculationApprovalStatus;
import com.baseltrack.enums.CalculationStatus;
import com.baseltrack.exception.CalculationDependencyException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.exception.InvalidStateException;
import com.baseltrack.mapper.CalculationApprovalMapper;
import com.baseltrack.repository.CalculationApprovalRepository;
import com.baseltrack.repository.CalculationHistoryRepository;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationApprovalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;

/**
 * Implements calculation approval business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
@Slf4j
public class CalculationApprovalServiceImpl implements CalculationApprovalService {
    private final CalculationExecutionSupport execution;
    private final CalculationApprovalRepository approvals;
    private final CalculationHistoryRepository history;
    private final CalculationApprovalMapper mapper;

    public CalculationApprovalServiceImpl(
            CalculationExecutionSupport execution,
            CalculationApprovalRepository approvals,
            CalculationHistoryRepository history,
            CalculationApprovalMapper mapper) {
        this.execution = execution;
        this.approvals = approvals;
        this.history = history;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public CalculationApprovalResponse approve(Long calculationId, CalculationApprovalRequest request) {
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = execution.requireRunForUpdate(calculationId, CalculationPrincipalAccess.requireBanks());
        requireCompleted(run.getStatus());
        requireDifferentFromMaker(run.getId(), actorId);
        if (!approvals.findByCalculationRunId(run.getId()).isEmpty()) {
            throw new InvalidStateException("A decision already exists for this calculation version");
        }
        if (request.remarks() == null || request.remarks().isBlank()) {
            throw new InvalidRequestException("Approval remarks are required");
        }
        log.warn("CALCULATION_APPROVAL_BLOCKED calculationId={} actorId={} reason=DEPENDENCY_UNAVAILABLE",
                run.getId(), actorId);
        throw new CalculationDependencyException(CalculationExecutionSupport.ELIGIBILITY_BLOCKER);
    }

    @Override
    @Transactional
    public CalculationRejectionResponse reject(Long calculationId, CalculationRejectionRequest request) {
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = execution.requireRunForUpdate(calculationId, CalculationPrincipalAccess.requireBanks());
        requireCompleted(run.getStatus());
        requireDifferentFromMaker(run.getId(), actorId);
        String reason = request.rejectionReasonValue();
        if (reason == null || reason.isBlank()) {
            throw new InvalidRequestException("A rejection reason is required");
        }
        if (!approvals.findByCalculationRunId(run.getId()).isEmpty()) {
            throw new InvalidStateException("A decision already exists for this calculation version");
        }
        CalculationApproval rejection = new CalculationApproval();
        rejection.setCalculationRunId(run.getId());
        rejection.setStatus(CalculationApprovalStatus.REJECTED.name());
        rejection.setActorUserId(actorId);
        rejection.setReason(reason);
        rejection.setDecidedAt(Instant.now());
        CalculationApproval saved = approvals.save(rejection);
        run.setStatus(CalculationStatus.REJECTED.name());
        execution.recordHistory(
                run.getId(), "REJECTED", actorId, reason,
                CalculationStatus.COMPLETED.name(), CalculationStatus.REJECTED.name());
        Long rejectedCalculationId = run.getId();
        Long approvalId = saved.getId();
        Runnable logDecision = () -> log.info(
                "CALCULATION_REJECTED calculationId={} approvalId={} actorId={}",
                rejectedCalculationId, approvalId, actorId);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    logDecision.run();
                }
            });
        } else {
            logDecision.run();
        }
        return mapper.toRejectionResponse(saved);
    }

    private void requireDifferentFromMaker(Long runId, Long actorId) {
        var maker = history.findByCalculationRunIdOrderByCreatedAtDesc(runId).stream()
                .filter(entry -> "CREATED".equals(entry.getAction()))
                .findFirst()
                .orElseThrow(() -> new CalculationDependencyException(
                        "Calculation maker identity is not available for maker-checker verification"));
        Long makerId = maker.getActorUserId();
        if (makerId == null) {
            throw new CalculationDependencyException(
                    "Calculation maker identity is not available for maker-checker verification");
        }
        if (makerId.equals(actorId)) {
            throw new InvalidStateException("The calculation maker cannot decide their own calculation");
        }
    }

    private static void requireCompleted(String status) {
        if (!CalculationStatus.COMPLETED.name().equals(status)) {
            throw new InvalidStateException("Only completed calculations may receive an approval decision");
        }
    }
}
