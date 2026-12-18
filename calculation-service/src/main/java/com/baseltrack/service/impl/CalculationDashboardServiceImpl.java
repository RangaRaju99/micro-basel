package com.baseltrack.service.impl;

import com.baseltrack.dto.response.CalculationResponses.CalculationDashboardResponse;
import com.baseltrack.dto.response.CalculationResponses.ModuleWiseSummaryResponse;
import com.baseltrack.enums.CalculationStatus;
import com.baseltrack.repository.CalculationRunRepository;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationDashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implements calculation dashboard business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationDashboardServiceImpl implements CalculationDashboardService {
    private final CalculationRunRepository runs;

    public CalculationDashboardServiceImpl(CalculationRunRepository runs) {
        this.runs = runs;
    }

    @Override
    @Transactional(readOnly = true)
    public CalculationDashboardResponse dashboard() {
        List<Long> banks = CalculationPrincipalAccess.requireBanks();
        long pending = count(banks, CalculationStatus.QUEUED)
                + count(banks, CalculationStatus.RUNNING)
                + count(banks, CalculationStatus.RECALCULATING)
                + count(banks, CalculationStatus.RETRYING);
        List<ModuleWiseSummaryResponse> modules = runs.summarizeByCalculationType(banks).stream()
                .map(count -> new ModuleWiseSummaryResponse(
                        count.getModule(),
                        count.getTotalRuns() == null ? 0 : count.getTotalRuns(),
                        count.getCompletedRuns() == null ? 0 : count.getCompletedRuns(),
                        count.getFailedRuns() == null ? 0 : count.getFailedRuns()))
                .toList();
        return new CalculationDashboardResponse(
                runs.countByBankIdIn(banks),
                count(banks, CalculationStatus.COMPLETED),
                count(banks, CalculationStatus.FAILED),
                pending,
                count(banks, CalculationStatus.BLOCKED),
                count(banks, CalculationStatus.CANCELLED),
                modules);
    }

    private long count(List<Long> banks, CalculationStatus status) {
        return runs.countByBankIdInAndStatus(banks, status.name());
    }
}
