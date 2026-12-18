package com.baseltrack.service.impl;

import com.baseltrack.dto.response.CalculationResponses.CapitalSummaryResponse;
import com.baseltrack.dto.response.CalculationResponses.LeverageSummaryResponse;
import com.baseltrack.dto.response.CalculationResponses.LiquiditySummaryResponse;
import com.baseltrack.dto.response.CalculationResponses.RwaExposureListResponse;
import com.baseltrack.dto.response.CalculationResponses.RwaSummaryResponse;
import com.baseltrack.enums.CalculationApprovalStatus;
import com.baseltrack.enums.CalculationStatus;
import com.baseltrack.mapper.CalculationModuleResultMapper;
import com.baseltrack.mapper.RwaExposureMapper;
import com.baseltrack.repository.*;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationSummaryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Implements calculation summary business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationSummaryServiceImpl implements CalculationSummaryService {
    private static final String NO_APPROVED_RESULTS =
            "No approved and locked results are available for this bank scope";

    private final CalculationRunRepository runs;
    private final CalculationApprovalRepository approvals;
    private final RwaResultRepository rwa;
    private final CapitalResultRepository capital;
    private final LiquidityResultRepository liquidity;
    private final LeverageResultRepository leverage;
    private final RwaExposureMapper rwaMapper;
    private final CalculationModuleResultMapper moduleMapper;

    public CalculationSummaryServiceImpl(
            CalculationRunRepository runs,
            CalculationApprovalRepository approvals,
            RwaResultRepository rwa,
            CapitalResultRepository capital,
            LiquidityResultRepository liquidity,
            LeverageResultRepository leverage,
            RwaExposureMapper rwaMapper,
            CalculationModuleResultMapper moduleMapper) {
        this.runs = runs;
        this.approvals = approvals;
        this.rwa = rwa;
        this.capital = capital;
        this.liquidity = liquidity;
        this.leverage = leverage;
        this.rwaMapper = rwaMapper;
        this.moduleMapper = moduleMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public RwaSummaryResponse rwaSummary() {
        List<Long> runIds = lockedRunIds();
        if (runIds.isEmpty()) {
            return new RwaSummaryResponse(List.of(), "BLOCKED", NO_APPROVED_RESULTS);
        }
        var records = rwaMapper.toResponses(rwa.findByCalculationRunIdIn(runIds));
        return new RwaSummaryResponse(records, status(records.isEmpty()), records.isEmpty() ? NO_APPROVED_RESULTS : null);
    }

    @Override
    @Transactional(readOnly = true)
    public RwaExposureListResponse rwaExposures() {
        List<Long> runIds = lockedRunIds();
        if (runIds.isEmpty()) {
            return new RwaExposureListResponse(List.of(), "BLOCKED", NO_APPROVED_RESULTS);
        }
        var records = rwaMapper.toResponses(rwa.findByCalculationRunIdIn(runIds));
        return new RwaExposureListResponse(records, status(records.isEmpty()), records.isEmpty() ? NO_APPROVED_RESULTS : null);
    }

    @Override
    @Transactional(readOnly = true)
    public CapitalSummaryResponse capitalSummary() {
        List<Long> runIds = lockedRunIds();
        if (runIds.isEmpty()) {
            return new CapitalSummaryResponse(List.of(), "BLOCKED", NO_APPROVED_RESULTS);
        }
        var records = moduleMapper.toCapitalResponses(capital.findByCalculationRunIdIn(runIds));
        return new CapitalSummaryResponse(records, status(records.isEmpty()), records.isEmpty() ? NO_APPROVED_RESULTS : null);
    }

    @Override
    @Transactional(readOnly = true)
    public LiquiditySummaryResponse liquiditySummary() {
        List<Long> runIds = lockedRunIds();
        if (runIds.isEmpty()) {
            return new LiquiditySummaryResponse(List.of(), "BLOCKED", NO_APPROVED_RESULTS);
        }
        var records = moduleMapper.toLiquidityResponses(liquidity.findByCalculationRunIdIn(runIds));
        return new LiquiditySummaryResponse(records, status(records.isEmpty()), records.isEmpty() ? NO_APPROVED_RESULTS : null);
    }

    @Override
    @Transactional(readOnly = true)
    public LeverageSummaryResponse leverageSummary() {
        List<Long> runIds = lockedRunIds();
        if (runIds.isEmpty()) {
            return new LeverageSummaryResponse(List.of(), "BLOCKED", NO_APPROVED_RESULTS);
        }
        var records = moduleMapper.toLeverageResponses(leverage.findByCalculationRunIdIn(runIds));
        return new LeverageSummaryResponse(records, status(records.isEmpty()), records.isEmpty() ? NO_APPROVED_RESULTS : null);
    }

    private List<Long> lockedRunIds() {
        List<Long> lockedIds = runs.findByBankIdInAndStatus(
                        CalculationPrincipalAccess.requireBanks(), CalculationStatus.LOCKED.name())
                .stream()
                .map(run -> run.getId())
                .toList();
        if (lockedIds.isEmpty()) {
            return List.of();
        }
        Set<Long> approvedIds = new HashSet<>(approvals.findByCalculationRunIdInAndStatus(
                        lockedIds, CalculationApprovalStatus.APPROVED.name())
                .stream()
                .map(approval -> approval.getCalculationRunId())
                .toList());
        return lockedIds.stream().filter(approvedIds::contains).toList();
    }

    private static String status(boolean empty) {
        return empty ? "BLOCKED" : "AVAILABLE";
    }
}
