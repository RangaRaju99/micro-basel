package com.baseltrack.mapper;

import com.baseltrack.dto.response.CalculationResponses.CalculationResultResponse;
import com.baseltrack.entity.CalculationResult;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CalculationResultMapper {
    CalculationResultResponse toResponse(CalculationResult result);

    List<CalculationResultResponse> toResponses(List<CalculationResult> results);
}
