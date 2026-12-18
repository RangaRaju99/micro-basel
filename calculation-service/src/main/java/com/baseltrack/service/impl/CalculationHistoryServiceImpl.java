package com.baseltrack.service.impl;

import com.baseltrack.dto.response.CalculationResponses.CalculationAuditResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationHistoryResponse;
import com.baseltrack.mapper.CalculationHistoryMapper;
import com.baseltrack.repository.CalculationHistoryRepository;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationHistoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements calculation history business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationHistoryServiceImpl implements CalculationHistoryService {
    private final CalculationExecutionSupport execution;
    private final CalculationHistoryRepository history;
    private final CalculationHistoryMapper mapper;

    public CalculationHistoryServiceImpl(
            CalculationExecutionSupport execution,
            CalculationHistoryRepository history,
            CalculationHistoryMapper mapper) {
        this.execution = execution;
        this.history = history;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public CalculationAuditResponse audit(Long calculationId) {
        var run = execution.requireRun(calculationId, CalculationPrincipalAccess.requireBanks());
        return new CalculationAuditResponse(
                mapper.toResponses(history.findByCalculationRunIdOrderByCreatedAtDesc(run.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public CalculationHistoryResponse history() {
        return new CalculationHistoryResponse(
                mapper.toResponses(history.findAuthorizedHistory(CalculationPrincipalAccess.requireBanks())));
    }
}
