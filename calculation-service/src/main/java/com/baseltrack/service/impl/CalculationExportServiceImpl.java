package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.CalculationExportRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationExportResponse;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationExportService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

/**
 * Implements calculation export business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationExportServiceImpl implements CalculationExportService {
    private static final String EXPORT_BLOCKER =
            "An approved financial export layout and eligible result set are unavailable";

    private final CalculationExecutionSupport execution;
    private final com.baseltrack.repository.CalculationRunRepository runs;

    public CalculationExportServiceImpl(
            CalculationExecutionSupport execution,
            com.baseltrack.repository.CalculationRunRepository runs) {
        this.execution = execution;
        this.runs = runs;
    }

    @Override
    @Transactional(readOnly = true)
    public CalculationExportResponse export(CalculationExportRequest request) {
        var banks = CalculationPrincipalAccess.requireBanks();
        String format = request.formatValue();
        if (format == null || !Set.of("CSV", "JSON").contains(format.trim().toUpperCase(Locale.ROOT))) {
            throw new InvalidRequestException("Supported export formats are CSV and JSON");
        }
        Long calculationId = request.calculationId();
        if (calculationId != null) {
            execution.requireRun(calculationId, banks);
        } else {
            if (request.reportingPeriod() == null || request.moduleType() == null
                    || request.moduleType().isBlank()) {
                throw new InvalidRequestException("A calculationId or reportingPeriod and moduleType are required");
            }
            var result = runs.search(
                    banks, request.reportingPeriod(), request.moduleType(), "LOCKED",
                    PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "createdAt")));
            if (!result.hasContent()) {
                throw new com.baseltrack.exception.CalculationDependencyException(
                        "No approved and locked result is available for export");
            }
            calculationId = result.getContent().get(0).getId();
        }
        return new CalculationExportResponse(
                format.trim().toUpperCase(Locale.ROOT),
                "BLOCKED",
                calculationId,
                null,
                null,
                EXPORT_BLOCKER);
    }
}
