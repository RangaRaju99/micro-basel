package com.baseltrack.mapper;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.ApprovalCase;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

/** Maps approval state to a response without exposing optimistic-lock internals.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ApprovalCaseMapper {
    WorkflowResponses.ApprovalCaseResponse toResponse(ApprovalCase approval);
}
