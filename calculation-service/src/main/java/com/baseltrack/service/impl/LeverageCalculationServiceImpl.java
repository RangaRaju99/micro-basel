package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.LeverageCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.LeverageCalculationResponse;
import com.baseltrack.dto.response.CalculationResponses.LeverageCalculationSummaryResponse;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.LeverageCalculationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements leverage calculation business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class LeverageCalculationServiceImpl implements LeverageCalculationService {
    private final CalculationExecutionSupport execution;

    public LeverageCalculationServiceImpl(CalculationExecutionSupport execution) {
        this.execution = execution;
    }

    @Override
    @Transactional
    public LeverageCalculationResponse execute(LeverageCalculationRequest request) {
        Long bankId = CalculationPrincipalAccess.requireBank(request.bankId());
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = execution.recordBlockedRun(bankId, request.reportingPeriod(), "LEVERAGE", "MODULE", actorId);
        return new LeverageCalculationResponse(
                run.getId(),
                new LeverageCalculationSummaryResponse(false, null, null,
                        CalculationExecutionSupport.ELIGIBILITY_BLOCKER),
                run.getStatus(),
                CalculationExecutionSupport.ELIGIBILITY_BLOCKER);
    }
}
