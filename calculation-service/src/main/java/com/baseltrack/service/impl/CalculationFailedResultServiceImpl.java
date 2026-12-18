package com.baseltrack.service.impl;

import com.baseltrack.dto.response.CalculationResponses.FailedCalculationsResponse;
import com.baseltrack.enums.CalculationStatus;
import com.baseltrack.mapper.CalculationRunMapper;
import com.baseltrack.repository.CalculationRunRepository;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationFailedResultService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements calculation failed result business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationFailedResultServiceImpl implements CalculationFailedResultService {
    private final CalculationRunRepository runs;
    private final CalculationRunMapper mapper;

    public CalculationFailedResultServiceImpl(CalculationRunRepository runs, CalculationRunMapper mapper) {
        this.runs = runs;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public FailedCalculationsResponse failed(int page, int size, String sortBy, String sortDirection) {
        var pageable = CalculationResultServiceImpl.pageable(page, size, sortBy, sortDirection);
        var results = runs.search(
                CalculationPrincipalAccess.requireBanks(),
                null,
                null,
                CalculationStatus.FAILED.name(),
                pageable);
        return new FailedCalculationsResponse(mapper.toPage(results));
    }
}
