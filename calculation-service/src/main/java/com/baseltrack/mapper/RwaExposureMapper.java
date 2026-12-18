package com.baseltrack.mapper;

import com.baseltrack.dto.response.CalculationResponses.RwaExposureResponse;
import com.baseltrack.entity.RwaResult;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps rwa exposure data between application representations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RwaExposureMapper {
    RwaExposureResponse toResponse(RwaResult result);

    List<RwaExposureResponse> toResponses(List<RwaResult> results);
}
