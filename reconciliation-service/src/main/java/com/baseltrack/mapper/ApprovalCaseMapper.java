package com.baseltrack.mapper;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.ApprovalCase;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/** Maps approval state to a response without exposing optimistic-lock internals. */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ApprovalCaseMapper {
    WorkflowResponses.ApprovalCaseResponse toResponse(ApprovalCase approval);
}
