package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.RwaCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.RwaCalculationResponse;
import com.baseltrack.dto.response.CalculationResponses.RwaCalculationSummaryResponse;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.RwaCalculationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements rwa calculation business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class RwaCalculationServiceImpl implements RwaCalculationService {
    private final CalculationExecutionSupport execution;

    public RwaCalculationServiceImpl(CalculationExecutionSupport execution) {
        this.execution = execution;
    }

    @Override
    @Transactional
    public RwaCalculationResponse execute(RwaCalculationRequest request) {
        Long bankId = CalculationPrincipalAccess.requireBank(request.bankId());
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = execution.recordBlockedRun(
                bankId, request.reportingPeriod(), request.calculationType(), request.executionMode(), actorId);
        return new RwaCalculationResponse(
                run.getId(),
                new RwaCalculationSummaryResponse(false, null, null, CalculationExecutionSupport.ELIGIBILITY_BLOCKER),
                run.getStatus(),
                CalculationExecutionSupport.ELIGIBILITY_BLOCKER);
    }
}
