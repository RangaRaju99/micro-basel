package com.baseltrack.service.impl;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.repository.ReconciliationRunRepository;
import com.baseltrack.repository.VarianceAnalysisRepository;
import com.baseltrack.service.ReconciliationDashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Aggregates reconciliation dashboard counts in the database for authorized banks.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class ReconciliationDashboardServiceImpl implements ReconciliationDashboardService {
    private final ReconciliationRunRepository runs;
    private final VarianceAnalysisRepository analyses;

    public ReconciliationDashboardServiceImpl(
            ReconciliationRunRepository runs, VarianceAnalysisRepository analyses) {
        this.runs = runs;
        this.analyses = analyses;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyAuthority('DASHBOARD_READ', 'RECONCILIATION_READ')")
    public WorkflowResponses.ReconciliationDashboardResponse get(List<Long> bankIds) {
        requireBanks(bankIds);
        return new WorkflowResponses.ReconciliationDashboardResponse(
                runs.countByBankIdIn(bankIds),
                runs.countOpenByBankIds(bankIds),
                analyses.countByBankIds(bankIds));
    }

    private static void requireBanks(List<Long> bankIds) {
        if (bankIds == null || bankIds.isEmpty()) {
            throw new BankAccessDeniedException("No authorized bank scope is available");
        }
    }
}
