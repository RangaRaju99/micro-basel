package com.baseltrack.mapper;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.InvestigationCase;
import com.baseltrack.entity.InvestigationFinding;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/** Maps investigation records and their append-only evidence history.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface InvestigationMapper {
    @Mapping(target = "findings", ignore = true)
    WorkflowResponses.InvestigationResponse toResponse(InvestigationCase investigation);

    List<WorkflowResponses.InvestigationResponse> toResponses(List<InvestigationCase> investigations);

    WorkflowResponses.InvestigationFindingResponse toFindingResponse(InvestigationFinding finding);

    List<WorkflowResponses.InvestigationFindingResponse> toFindingResponses(List<InvestigationFinding> findings);
}
