package com.baseltrack.mapper;

import com.baseltrack.dto.response.CalculationResponses.CapitalResultResponse;
import com.baseltrack.dto.response.CalculationResponses.LeverageResultResponse;
import com.baseltrack.dto.response.CalculationResponses.LiquidityResultResponse;
import com.baseltrack.entity.CapitalResult;
import com.baseltrack.entity.LeverageResult;
import com.baseltrack.entity.LiquidityResult;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps calculation module result data between application representations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CalculationModuleResultMapper {
    CapitalResultResponse toCapitalResponse(CapitalResult result);
    List<CapitalResultResponse> toCapitalResponses(List<CapitalResult> results);

    LiquidityResultResponse toLiquidityResponse(LiquidityResult result);
    List<LiquidityResultResponse> toLiquidityResponses(List<LiquidityResult> results);

    LeverageResultResponse toLeverageResponse(LeverageResult result);
    List<LeverageResultResponse> toLeverageResponses(List<LeverageResult> results);
}
