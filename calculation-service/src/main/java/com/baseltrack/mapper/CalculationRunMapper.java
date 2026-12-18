package com.baseltrack.mapper;

import com.baseltrack.dto.response.CalculationResponses.CalculationRunResponse;
import com.baseltrack.dto.response.PageResponse;
import com.baseltrack.entity.CalculationRun;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Maps calculation run data between application representations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CalculationRunMapper {
    CalculationRunResponse toResponse(CalculationRun run);

    List<CalculationRunResponse> toResponses(List<CalculationRun> runs);

    default PageResponse<CalculationRunResponse> toPage(Page<CalculationRun> page) {
        return new PageResponse<>(
                toResponses(page.getContent()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast());
    }
}
