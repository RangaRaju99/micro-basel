package com.baseltrack.mapper;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.ExceptionCategory;
import com.baseltrack.entity.RootCauseCategory;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/** Maps locally owned exception and root-cause master records to DTOs.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ExceptionMasterMapper {
    WorkflowResponses.ExceptionMasterResponse toExceptionResponse(ExceptionCategory category);

    List<WorkflowResponses.ExceptionMasterResponse> toExceptionResponses(List<ExceptionCategory> categories);

    WorkflowResponses.RootCauseResponse toRootCauseResponse(RootCauseCategory category);

    List<WorkflowResponses.RootCauseResponse> toRootCauseResponses(List<RootCauseCategory> categories);
}
