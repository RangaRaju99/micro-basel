package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.CompareCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationComparisonItemResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationComparisonResponse;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.repository.CalculationRunRepository;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationComparisonService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

/**
 * Implements calculation comparison business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationComparisonServiceImpl implements CalculationComparisonService {
    private final CalculationExecutionSupport execution;
    private final CalculationRunRepository runs;

    public CalculationComparisonServiceImpl(CalculationExecutionSupport execution, CalculationRunRepository runs) {
        this.execution = execution;
        this.runs = runs;
    }

    @Override
    @Transactional(readOnly = true)
    public CalculationComparisonResponse compare(CompareCalculationRequest request) {
        List<Long> ids = request.requestedIds();
        if (ids.size() < 2 || new HashSet<>(ids).size() != ids.size()) {
            throw new InvalidRequestException("At least two distinct calculation run IDs are required");
        }
        var banks = CalculationPrincipalAccess.requireBanks();
        var authorizedRuns = runs.findByBankIdInAndIdIn(banks, ids);
        if (authorizedRuns.size() != ids.size()) {
            throw new InvalidRequestException("One or more requested calculation runs were not found in scope");
        }
        var orderedRuns = ids.stream()
                .map(id -> authorizedRuns.stream().filter(run -> run.getId().equals(id)).findFirst().orElseThrow())
                .toList();
        var comparisonItems = orderedRuns.stream()
                .map(run -> new CalculationComparisonItemResponse(
                        run.getId(), run.getStatus(), run.getCalculationType(), run.getRuleVersion(), null,
                        "Currency, unit, approved policy version, and eligible result lineage are not available"))
                .toList();
        return new CalculationComparisonResponse(
                false,
                comparisonItems,
                "Financial comparison is blocked until compatible approved results and provenance are available");
    }
}
