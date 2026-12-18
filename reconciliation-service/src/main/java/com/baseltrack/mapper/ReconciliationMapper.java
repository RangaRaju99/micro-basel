package com.baseltrack.mapper;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.ReconciliationRun;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/** Maps run persistence records to reconciliation API responses.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ReconciliationMapper {
    @Mapping(target = "blockReason", expression =
            "java(com.baseltrack.enums.ReconciliationStatus.BLOCKED.name().equals(run.getStatus()) ? \"Approved matching policy and eligible dataset source are unavailable\" : null)")
    WorkflowResponses.ReconciliationRunResponse toResponse(ReconciliationRun run);

    List<WorkflowResponses.ReconciliationRunResponse> toResponses(List<ReconciliationRun> runs);
}
