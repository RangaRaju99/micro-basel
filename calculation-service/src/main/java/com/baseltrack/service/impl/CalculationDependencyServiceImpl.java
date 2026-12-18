package com.baseltrack.service.impl;

import com.baseltrack.dto.response.CalculationResponses.CalculationDependencyResponse;
import com.baseltrack.dto.response.CalculationResponses.DependencyStatusResponse;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationDependencyService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Implements calculation dependency business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationDependencyServiceImpl implements CalculationDependencyService {
    private final ReconciliationRiskInputProvider riskInputs;

    public CalculationDependencyServiceImpl(ReconciliationRiskInputProvider riskInputs) {
        this.riskInputs = riskInputs;
    }

    @Override
    public CalculationDependencyResponse dependencies(LocalDate reportingPeriod) {
        Long bankId = CalculationPrincipalAccess.requireSingleScopeBank();
        List<DependencyStatusResponse> dependencies = List.of(
                riskInputs.forBank(bankId),
                new DependencyStatusResponse(
                        "Ingestion dataset eligibility",
                        "UNAVAILABLE",
                        "No approved calculation-to-ingestion provider contract is configured"),
                new DependencyStatusResponse(
                        "Calculation policy version",
                        "UNAVAILABLE",
                        "No approved calculation policy provider is configured"));
        return new CalculationDependencyResponse(reportingPeriod, false, dependencies);
    }
}
