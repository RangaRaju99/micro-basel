package com.baseltrack.service.impl;

import com.baseltrack.dto.response.CalculationResponses.CalculationDetailsResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationListResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationStatusResponse;
import com.baseltrack.dto.response.CalculationResponses.RwaExposureResponse;
import com.baseltrack.dto.response.PageResponse;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.mapper.CalculationResultMapper;
import com.baseltrack.mapper.CalculationRunMapper;
import com.baseltrack.mapper.RwaExposureMapper;
import com.baseltrack.repository.CalculationResultRepository;
import com.baseltrack.repository.CalculationRunRepository;
import com.baseltrack.repository.RwaResultRepository;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationResultService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Implements calculation result business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationResultServiceImpl implements CalculationResultService {
    private static final Set<String> SORT_FIELDS = Set.of("id", "createdAt", "reportingPeriod", "status");

    private final CalculationExecutionSupport execution;
    private final CalculationRunRepository runs;
    private final CalculationResultRepository results;
    private final RwaResultRepository rwaResults;
    private final CalculationRunMapper runMapper;
    private final CalculationResultMapper resultMapper;
    private final RwaExposureMapper rwaMapper;

    public CalculationResultServiceImpl(
            CalculationExecutionSupport execution,
            CalculationRunRepository runs,
            CalculationResultRepository results,
            RwaResultRepository rwaResults,
            CalculationRunMapper runMapper,
            CalculationResultMapper resultMapper,
            RwaExposureMapper rwaMapper) {
        this.execution = execution;
        this.runs = runs;
        this.results = results;
        this.rwaResults = rwaResults;
        this.runMapper = runMapper;
        this.resultMapper = resultMapper;
        this.rwaMapper = rwaMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public CalculationDetailsResponse get(Long calculationId) {
        var run = execution.requireRun(calculationId, CalculationPrincipalAccess.requireBanks());
        List<RwaExposureResponse> rwa = rwaMapper.toResponses(
                rwaResults.findByCalculationRunIdIn(List.of(run.getId())));
        return new CalculationDetailsResponse(
                runMapper.toResponse(run),
                resultMapper.toResponses(results.findByCalculationRunId(run.getId())),
                rwa);
    }

    @Override
    @Transactional(readOnly = true)
    public CalculationListResponse list(
            LocalDate reportingPeriod,
            String calculationType,
            String status,
            int page,
            int size,
            String sortBy,
            String sortDirection) {
        List<Long> banks = CalculationPrincipalAccess.requireBanks();
        Pageable pageable = pageable(page, size, sortBy, sortDirection);
        var resultPage = runs.search(banks, reportingPeriod, normalized(calculationType), normalized(status), pageable);
        return new CalculationListResponse(runMapper.toPage(resultPage));
    }

    @Override
    @Transactional(readOnly = true)
    public CalculationStatusResponse status(Long calculationId) {
        var run = execution.requireRun(calculationId, CalculationPrincipalAccess.requireBanks());
        return new CalculationStatusResponse(run.getId(), run.getStatus(), run.getFailureDetails());
    }

    static Pageable pageable(int page, int size, String sortBy, String sortDirection) {
        if (page < 0 || size < 1 || size > 200) {
            throw new InvalidRequestException("Pagination values are outside the supported range");
        }
        String property = sortBy == null || sortBy.isBlank() ? "createdAt" : sortBy;
        if (!SORT_FIELDS.contains(property)) {
            throw new InvalidRequestException("Unsupported calculation sort field");
        }
        Sort.Direction direction;
        try {
            direction = Sort.Direction.fromString(sortDirection == null ? "DESC" : sortDirection);
        } catch (IllegalArgumentException exception) {
            throw new InvalidRequestException("Unsupported sort direction");
        }
        return PageRequest.of(page, size, Sort.by(direction, property));
    }

    private static String normalized(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
