package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.LiquidityCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.LiquidityCalculationResponse;
import com.baseltrack.dto.response.CalculationResponses.LiquidityCalculationSummaryResponse;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.LiquidityCalculationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements liquidity calculation business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class LiquidityCalculationServiceImpl implements LiquidityCalculationService {
    private final CalculationExecutionSupport execution;

    public LiquidityCalculationServiceImpl(CalculationExecutionSupport execution) {
        this.execution = execution;
    }

    @Override
    @Transactional
    public LiquidityCalculationResponse execute(LiquidityCalculationRequest request) {
        Long bankId = CalculationPrincipalAccess.requireBank(request.bankId());
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = execution.recordBlockedRun(
                bankId,
                request.reportingPeriod(),
                "LIQUIDITY",
                "MODULE",
                actorId,
                "unverified scenarioType=" + request.scenarioType());
        return new LiquidityCalculationResponse(
                run.getId(),
                new LiquidityCalculationSummaryResponse(false, null, null,
                        CalculationExecutionSupport.ELIGIBILITY_BLOCKER),
                run.getStatus(),
                CalculationExecutionSupport.ELIGIBILITY_BLOCKER);
    }
}
