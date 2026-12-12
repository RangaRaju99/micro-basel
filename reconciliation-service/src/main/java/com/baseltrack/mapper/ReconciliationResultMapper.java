package com.baseltrack.mapper;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.ReconciliationResult;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/** Maps stored exact comparison results to typed response records. */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ReconciliationResultMapper {
    WorkflowResponses.ReconciliationResultResponse toResponse(ReconciliationResult result);

    List<WorkflowResponses.ReconciliationResultResponse> toResponses(List<ReconciliationResult> results);
}
