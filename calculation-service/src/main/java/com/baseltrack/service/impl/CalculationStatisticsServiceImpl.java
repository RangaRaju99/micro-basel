package com.baseltrack.service.impl;

import com.baseltrack.dto.response.CalculationResponses.ProcessingStatisticsResponse;
import com.baseltrack.enums.CalculationStatus;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.repository.CalculationRunRepository;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationStatisticsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Implements calculation statistics business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationStatisticsServiceImpl implements CalculationStatisticsService {
    private final CalculationRunRepository runs;

    public CalculationStatisticsServiceImpl(CalculationRunRepository runs) {
        this.runs = runs;
    }

    @Override
    @Transactional(readOnly = true)
    public ProcessingStatisticsResponse statistics(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidRequestException("fromDate must be on or before toDate");
        }
        List<Long> banks = CalculationPrincipalAccess.requireBanks();
        Instant fromTime = from == null ? null : from.atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
        Instant toTime = to == null ? null : to.plusDays(1).atStartOfDay(java.time.ZoneOffset.UTC).toInstant();
        return new ProcessingStatisticsResponse(
                count(banks, fromTime, toTime, null),
                count(banks, fromTime, toTime, CalculationStatus.COMPLETED),
                count(banks, fromTime, toTime, CalculationStatus.FAILED),
                count(banks, fromTime, toTime, CalculationStatus.BLOCKED),
                count(banks, fromTime, toTime, CalculationStatus.QUEUED)
                        + count(banks, fromTime, toTime, CalculationStatus.RUNNING)
                        + count(banks, fromTime, toTime, CalculationStatus.RECALCULATING)
                        + count(banks, fromTime, toTime, CalculationStatus.RETRYING));
    }

    private long count(List<Long> banks, Instant from, Instant to, CalculationStatus status) {
        return runs.findByBankIdIn(banks).stream()
                .filter(run -> from == null || !run.getCreatedAt().isBefore(from))
                .filter(run -> to == null || run.getCreatedAt().isBefore(to))
                .filter(run -> status == null || status.name().equals(run.getStatus()))
                .count();
    }
}
