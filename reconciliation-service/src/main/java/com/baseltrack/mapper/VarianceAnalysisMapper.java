package com.baseltrack.mapper;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.VarianceAnalysis;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/** Maps variance analysis persistence records to public response DTOs. */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface VarianceAnalysisMapper {
    WorkflowResponses.VarianceAnalysisResponse toResponse(VarianceAnalysis variance);
}
