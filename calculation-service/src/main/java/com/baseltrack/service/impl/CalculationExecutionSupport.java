package com.baseltrack.service.impl;

import com.baseltrack.entity.CalculationHistory;
import com.baseltrack.entity.CalculationRun;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.ResourceNotFoundException;
import com.baseltrack.repository.CalculationHistoryRepository;
import com.baseltrack.repository.CalculationRunRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.MDC;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Defines or coordinates calculation execution support business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
@Component
public class CalculationExecutionSupport {
    public static final String ELIGIBILITY_BLOCKER =
            "Approved validated-risk inputs and calculation policies are not available";

    private final CalculationRunRepository runs;
    private final CalculationHistoryRepository history;

    public CalculationExecutionSupport(
            CalculationRunRepository runs,
            CalculationHistoryRepository history) {
        this.runs = runs;
        this.history = history;
    }

    @Transactional
    public CalculationRun recordBlockedRun(
            Long bankId,
            LocalDate reportingPeriod,
            String calculationType,
            String executionMode,
            Long actorId) {
        return recordBlockedRun(bankId, reportingPeriod, calculationType, executionMode, actorId, null);
    }

    @Transactional
    public CalculationRun recordBlockedRun(
            Long bankId,
            LocalDate reportingPeriod,
            String calculationType,
            String executionMode,
            Long actorId,
            String requestContext) {
        CalculationRun run = new CalculationRun();
        run.setBankId(bankId);
        run.setReportingPeriod(reportingPeriod);
        run.setCalculationType(calculationType);
        run.setExecutionMode(executionMode);
        run.setStatus("BLOCKED");
        run.setFailureDetails(ELIGIBILITY_BLOCKER);
        CalculationRun saved = runs.save(run);
        String details = requestContext == null
                ? "Calculation request accepted"
                : "Calculation request accepted; " + requestContext;
        recordHistory(saved.getId(), "CREATED", actorId, details, null, "BLOCKED");
        recordHistory(saved.getId(), "BLOCKED", actorId, ELIGIBILITY_BLOCKER, null, "BLOCKED");
        return saved;
    }

    @Transactional
    public CalculationRun requireRun(Long id, java.util.Collection<Long> bankIds) {
        CalculationRun run = runs.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Calculation run was not found"));
        if (bankIds == null || !bankIds.contains(run.getBankId())) {
            throw new BankAccessDeniedException("Calculation run is outside the authorized bank scope");
        }
        return run;
    }

    @Transactional
    public CalculationRun requireRunForUpdate(Long id, java.util.Collection<Long> bankIds) {
        CalculationRun run = runs.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Calculation run was not found"));
        if (bankIds == null || !bankIds.contains(run.getBankId())) {
            throw new BankAccessDeniedException("Calculation run is outside the authorized bank scope");
        }
        return run;
    }

    @Transactional
    public void recordHistory(Long runId, String action, Long actorId, String details) {
        recordHistory(runId, action, actorId, details, null, null);
    }

    @Transactional
    public void recordHistory(
            Long runId,
            String action,
            Long actorId,
            String details,
            String previousStatus,
            String newStatus) {
        CalculationHistory entry = new CalculationHistory();
        entry.setCalculationRunId(runId);
        entry.setAction(action);
        entry.setActorUserId(actorId);
        entry.setDetails(details);
        entry.setPreviousStatus(previousStatus);
        entry.setNewStatus(newStatus);
        entry.setCorrelationId(MDC.get("traceId"));
        history.save(entry);
    }
}
