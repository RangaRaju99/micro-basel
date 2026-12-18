package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.CalculationInputValidationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationInputValidationResponse;
import com.baseltrack.dto.response.CalculationResponses.DependencyStatusResponse;
import com.baseltrack.enums.CalculationModule;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationInputValidationService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implements calculation input validation business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationInputValidationServiceImpl implements CalculationInputValidationService {
    private final ReconciliationRiskInputProvider riskInputs;

    public CalculationInputValidationServiceImpl(ReconciliationRiskInputProvider riskInputs) {
        this.riskInputs = riskInputs;
    }

    @Override
    public CalculationInputValidationResponse validate(CalculationInputValidationRequest request) {
        Long bankId = CalculationPrincipalAccess.requireBank(request.bankId());
        CalculationModule.fromRequest(request.moduleType());
        DependencyStatusResponse riskInputStatus = riskInputs.forBank(bankId);
        List<String> missing = riskInputStatus.status().equalsIgnoreCase("ELIGIBLE")
                ? List.of(
                        "Approved policy and version for the requested module",
                        "Approved financial-input provenance for the reporting period")
                : List.of(
                        "Approved validated-risk-input evidence",
                        "Approved policy and version for the requested module",
                        "Approved financial-input provenance for the reporting period");
        List<String> blockers = riskInputStatus.status().equalsIgnoreCase("ELIGIBLE")
                ? List.of()
                : List.of(riskInputStatus.reason() == null
                        ? "Reconciliation validated risk inputs are " + riskInputStatus.status()
                        : riskInputStatus.reason());
        return new CalculationInputValidationResponse(false, false, "BLOCKED", missing, blockers);
    }
}
