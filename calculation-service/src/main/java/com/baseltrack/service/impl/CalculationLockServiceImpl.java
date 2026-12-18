package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.CalculationLockRequest;
import com.baseltrack.dto.request.CalculationRequests.CalculationUnlockRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationLockResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationUnlockResponse;
import com.baseltrack.enums.CalculationApprovalStatus;
import com.baseltrack.enums.CalculationStatus;
import com.baseltrack.exception.CalculationDependencyException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.exception.InvalidStateException;
import com.baseltrack.repository.CalculationApprovalRepository;
import com.baseltrack.repository.CalculationResultRepository;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationLockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Implements calculation lock business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationLockServiceImpl implements CalculationLockService {
    private final CalculationExecutionSupport execution;
    private final CalculationApprovalRepository approvals;
    private final CalculationResultRepository results;

    public CalculationLockServiceImpl(
            CalculationExecutionSupport execution,
            CalculationApprovalRepository approvals,
            CalculationResultRepository results) {
        this.execution = execution;
        this.approvals = approvals;
        this.results = results;
    }

    @Override
    @Transactional
    public CalculationLockResponse lock(Long calculationId, CalculationLockRequest request) {
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = execution.requireRunForUpdate(calculationId, CalculationPrincipalAccess.requireBanks());
        if (!CalculationStatus.COMPLETED.name().equals(run.getStatus())) {
            throw new InvalidStateException("Only completed calculation results may be locked");
        }
        if (request.remarks() == null || request.remarks().isBlank()) {
            throw new InvalidRequestException("Lock remarks are required");
        }
        if (!approvals.existsByCalculationRunIdAndStatus(
                calculationId, CalculationApprovalStatus.APPROVED.name())) {
            throw new CalculationDependencyException("An eligible approved calculation is required before locking");
        }
        List<com.baseltrack.entity.CalculationResult> rows = results.findByCalculationRunId(calculationId);
        if (rows.isEmpty() || rows.stream().anyMatch(result -> !result.isApproved())) {
            throw new CalculationDependencyException("Approved persisted calculation results are unavailable");
        }
        rows.forEach(result -> {
            result.setLocked(true);
            results.save(result);
        });
        run.setStatus(CalculationStatus.LOCKED.name());
        execution.recordHistory(
                run.getId(), "LOCKED", actorId, request.remarks(),
                CalculationStatus.COMPLETED.name(), CalculationStatus.LOCKED.name());
        return new CalculationLockResponse(run.getId(), "LOCKED", actorId, request.remarks(), Instant.now());
    }

    @Override
    @Transactional
    public CalculationUnlockResponse unlock(Long calculationId, CalculationUnlockRequest request) {
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = execution.requireRunForUpdate(calculationId, CalculationPrincipalAccess.requireBanks());
        if (!CalculationStatus.LOCKED.name().equals(run.getStatus())) {
            throw new InvalidStateException("Calculation is not locked");
        }
        if (request.unlockReasonValue() == null || request.unlockReasonValue().isBlank()) {
            throw new InvalidRequestException("Unlock reason is required");
        }
        execution.recordHistory(
                run.getId(), "UNLOCK_BLOCKED", actorId,
                "Approved unlock policy is unavailable",
                CalculationStatus.LOCKED.name(),
                CalculationStatus.LOCKED.name());
        return new CalculationUnlockResponse(
                run.getId(), "BLOCKED", actorId, request.unlockReasonValue(), Instant.now());
    }
}
