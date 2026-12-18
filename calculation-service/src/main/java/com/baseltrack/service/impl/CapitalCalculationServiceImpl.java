package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.CapitalCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CapitalCalculationResponse;
import com.baseltrack.dto.response.CalculationResponses.CapitalCalculationSummaryResponse;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CapitalCalculationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements capital calculation business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CapitalCalculationServiceImpl implements CapitalCalculationService {
    private final CalculationExecutionSupport execution;

    public CapitalCalculationServiceImpl(CalculationExecutionSupport execution) {
        this.execution = execution;
    }

    @Override
    @Transactional
    public CapitalCalculationResponse execute(CapitalCalculationRequest request) {
        Long bankId = CalculationPrincipalAccess.requireBank(request.bankId());
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = execution.recordBlockedRun(
                bankId, request.reportingPeriod(), request.calculationType(), "MODULE", actorId);
        return new CapitalCalculationResponse(
                run.getId(),
                new CapitalCalculationSummaryResponse(false, null, null, null,
                        CalculationExecutionSupport.ELIGIBILITY_BLOCKER),
                run.getStatus(),
                CalculationExecutionSupport.ELIGIBILITY_BLOCKER);
    }
}
