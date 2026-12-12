package com.baseltrack.mapper;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.BusinessExceptionRecord;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/** Maps persisted business exceptions without exposing JPA entities. */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface BusinessExceptionMapper {
    WorkflowResponses.BusinessExceptionResponse toResponse(BusinessExceptionRecord exception);

    List<WorkflowResponses.BusinessExceptionResponse> toResponses(List<BusinessExceptionRecord> exceptions);
}
