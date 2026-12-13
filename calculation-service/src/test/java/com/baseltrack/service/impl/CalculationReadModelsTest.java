package com.baseltrack.service.impl;

import com.baseltrack.entity.CalculationRun;
import com.baseltrack.enums.CalculationStatus;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.mapper.CalculationModuleResultMapper;
import com.baseltrack.mapper.RwaExposureMapper;
import com.baseltrack.repository.CalculationApprovalRepository;
import com.baseltrack.repository.CalculationRunRepository;
import com.baseltrack.repository.CapitalResultRepository;
import com.baseltrack.repository.LeverageResultRepository;
import com.baseltrack.repository.LiquidityResultRepository;
import com.baseltrack.repository.RwaResultRepository;
import com.baseltrack.security.GatewayPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculationReadModelsTest {
    @Mock CalculationRunRepository runs;
    @Mock CalculationApprovalRepository approvals;
    @Mock RwaResultRepository rwa;
    @Mock CapitalResultRepository capital;
    @Mock LiquidityResultRepository liquidity;
    @Mock LeverageResultRepository leverage;
    @Mock RwaExposureMapper rwaMapper;
    @Mock CalculationModuleResultMapper moduleMapper;

    @BeforeEach
    void authenticate() {
        GatewayPrincipal principal = new GatewayPrincipal(
                "42", "analyst", List.of("CALCULATION_ANALYST"),
                List.of("CALCULATION_READ"), List.of("7", "8"), "session-1");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, List.of()));
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void statisticsCountStatusesAndApplyInclusiveStartExclusiveEndDates() {
        Instant start = LocalDate.parse("2026-03-01").atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = LocalDate.parse("2026-04-01").atStartOfDay(ZoneOffset.UTC).toInstant();
        when(runs.findByBankIdIn(List.of(7L, 8L))).thenReturn(List.of(
                run(CalculationStatus.COMPLETED, start),
                run(CalculationStatus.FAILED, end.minusSeconds(1)),
                run(CalculationStatus.BLOCKED, end),
                run(CalculationStatus.QUEUED, start.minusSeconds(1)),
                run(CalculationStatus.RUNNING, start.plusSeconds(5)),
                run(CalculationStatus.RECALCULATING, start.plusSeconds(6)),
                run(CalculationStatus.RETRYING, start.plusSeconds(7))));
        CalculationStatisticsServiceImpl service = new CalculationStatisticsServiceImpl(runs);

        var result = service.statistics(LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31"));

        assertEquals(5, result.totalRuns());
        assertEquals(1, result.completedRuns());
        assertEquals(1, result.failedRuns());
        assertEquals(0, result.blockedRuns());
        assertEquals(3, result.pendingRuns());
        verify(runs, times(8)).findByBankIdIn(List.of(7L, 8L));
    }

    @Test
    void statisticsRejectReversedDateRangeBeforeRepositoryAccess() {
        CalculationStatisticsServiceImpl service = new CalculationStatisticsServiceImpl(runs);

        assertThrows(InvalidRequestException.class, () -> service.statistics(
                LocalDate.parse("2026-04-01"), LocalDate.parse("2026-03-01")));
        verifyNoInteractions(runs);
    }

    @Test
    void statisticsRequireVerifiedBankScope() {
        SecurityContextHolder.clearContext();
        CalculationStatisticsServiceImpl service = new CalculationStatisticsServiceImpl(runs);

        assertThrows(BankAccessDeniedException.class, () -> service.statistics(null, null));
        verifyNoInteractions(runs);
    }

    @Test
    void allSummaryViewsExcludeLockedRunsWithoutApprovedDecisions() {
        CalculationRun locked = run(CalculationStatus.LOCKED, Instant.now());
        locked.setId(91L);
        when(runs.findByBankIdInAndStatus(List.of(7L, 8L), CalculationStatus.LOCKED.name()))
                .thenReturn(List.of(locked));
        when(approvals.findByCalculationRunIdInAndStatus(List.of(91L), "APPROVED"))
                .thenReturn(List.of());
        CalculationSummaryServiceImpl service = summaryService();

        assertEquals("BLOCKED", service.rwaSummary().status());
        assertEquals("BLOCKED", service.rwaExposures().status());
        assertEquals("BLOCKED", service.capitalSummary().status());
        assertEquals("BLOCKED", service.liquiditySummary().status());
        assertEquals("BLOCKED", service.leverageSummary().status());
        verify(approvals, times(5)).findByCalculationRunIdInAndStatus(List.of(91L), "APPROVED");
        verifyNoInteractions(rwa, capital, liquidity, leverage, rwaMapper, moduleMapper);
    }

    @Test
    void approvedLockedRunWithNoResultRowsReturnsBlockedEmptySummaries() {
        CalculationRun locked = run(CalculationStatus.LOCKED, Instant.now());
        locked.setId(92L);
        when(runs.findByBankIdInAndStatus(List.of(7L, 8L), CalculationStatus.LOCKED.name()))
                .thenReturn(List.of(locked));
        var approval = new com.baseltrack.entity.CalculationApproval();
        approval.setCalculationRunId(92L);
        when(approvals.findByCalculationRunIdInAndStatus(List.of(92L), "APPROVED"))
                .thenReturn(List.of(approval));
        when(rwa.findByCalculationRunIdIn(List.of(92L))).thenReturn(List.of());
        when(capital.findByCalculationRunIdIn(List.of(92L))).thenReturn(List.of());
        when(liquidity.findByCalculationRunIdIn(List.of(92L))).thenReturn(List.of());
        when(leverage.findByCalculationRunIdIn(List.of(92L))).thenReturn(List.of());
        when(rwaMapper.toResponses(List.of())).thenReturn(List.of());
        when(moduleMapper.toCapitalResponses(List.of())).thenReturn(List.of());
        when(moduleMapper.toLiquidityResponses(List.of())).thenReturn(List.of());
        when(moduleMapper.toLeverageResponses(List.of())).thenReturn(List.of());
        CalculationSummaryServiceImpl service = summaryService();

        assertEquals("BLOCKED", service.rwaSummary().status());
        assertEquals("BLOCKED", service.rwaExposures().status());
        assertEquals("BLOCKED", service.capitalSummary().status());
        assertEquals("BLOCKED", service.liquiditySummary().status());
        assertEquals("BLOCKED", service.leverageSummary().status());
    }

    private CalculationSummaryServiceImpl summaryService() {
        return new CalculationSummaryServiceImpl(
                runs, approvals, rwa, capital, liquidity, leverage, rwaMapper, moduleMapper);
    }

    private static CalculationRun run(CalculationStatus status, Instant createdAt) {
        CalculationRun run = new CalculationRun();
        run.setStatus(status.name());
        ReflectionTestUtils.setField(run, "createdAt", createdAt);
        return run;
    }
}
