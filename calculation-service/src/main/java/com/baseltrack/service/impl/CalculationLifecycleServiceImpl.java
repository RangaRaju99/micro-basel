package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.CancelCalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.RecalculationRequest;
import com.baseltrack.dto.request.CalculationRequests.RetryCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationLifecycleResponse;
import com.baseltrack.enums.CalculationStatus;
import com.baseltrack.exception.InvalidStateException;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationLifecycleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements calculation lifecycle business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationLifecycleServiceImpl implements CalculationLifecycleService {
    private final CalculationExecutionSupport execution;

    public CalculationLifecycleServiceImpl(CalculationExecutionSupport execution) {
        this.execution = execution;
    }

    @Override
    @Transactional
    public CalculationLifecycleResponse recalculate(Long calculationId, RecalculationRequest request) {
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = execution.requireRunForUpdate(calculationId, CalculationPrincipalAccess.requireBanks());
        CalculationStatus status = CalculationStatus.fromStored(run.getStatus());
        if (status == CalculationStatus.LOCKED || status == CalculationStatus.CANCELLED) {
            throw new InvalidStateException("Locked or cancelled calculations cannot be recalculated");
        }
        if (status == CalculationStatus.RUNNING || status == CalculationStatus.QUEUED
                || status == CalculationStatus.RECALCULATING || status == CalculationStatus.RETRYING) {
            throw new InvalidStateException("A calculation execution is already in progress");
        }
        execution.recordHistory(run.getId(), "RECALCULATION_BLOCKED", actorId,
                CalculationExecutionSupport.ELIGIBILITY_BLOCKER);
        return new CalculationLifecycleResponse(
                run.getId(), "BLOCKED", CalculationExecutionSupport.ELIGIBILITY_BLOCKER);
    }

    @Override
    @Transactional
    public CalculationLifecycleResponse cancel(Long calculationId, CancelCalculationRequest request) {
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = execution.requireRunForUpdate(calculationId, CalculationPrincipalAccess.requireBanks());
        CalculationStatus status = CalculationStatus.fromStored(run.getStatus());
        if (status != CalculationStatus.RUNNING && status != CalculationStatus.QUEUED
                && status != CalculationStatus.RECALCULATING && status != CalculationStatus.RETRYING) {
            throw new InvalidStateException("Calculation is not in a cancellable state");
        }
        execution.recordHistory(run.getId(), "CANCELLATION_BLOCKED", actorId,
                "No asynchronous calculation executor is configured; the run was not changed");
        return new CalculationLifecycleResponse(
                run.getId(), run.getStatus(), "No asynchronous executor is available to cancel this run");
    }

    @Override
    @Transactional
    public CalculationLifecycleResponse retry(Long calculationId, RetryCalculationRequest request) {
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = execution.requireRunForUpdate(calculationId, CalculationPrincipalAccess.requireBanks());
        if (CalculationStatus.fromStored(run.getStatus()) != CalculationStatus.FAILED) {
            throw new InvalidStateException("Only failed calculations may be retried");
        }
        if (run.getRetryCount() >= 5) {
            throw new InvalidStateException("Retry limit reached");
        }
        execution.recordHistory(run.getId(), "RETRY_BLOCKED", actorId,
                CalculationExecutionSupport.ELIGIBILITY_BLOCKER);
        return new CalculationLifecycleResponse(
                run.getId(), "BLOCKED", CalculationExecutionSupport.ELIGIBILITY_BLOCKER);
    }
}
