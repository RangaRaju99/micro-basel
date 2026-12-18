package com.baseltrack.mapper;

import com.baseltrack.dto.response.CalculationResponses.CalculationApprovalResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationRejectionResponse;
import com.baseltrack.entity.CalculationApproval;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Maps calculation approval data between application representations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CalculationApprovalMapper {
    @Mapping(target = "calculationId", source = "calculationRunId")
    @Mapping(target = "approvalStatus", source = "status")
    @Mapping(target = "approvalRemarks", source = "reason")
    CalculationApprovalResponse toApprovalResponse(CalculationApproval approval);

    @Mapping(target = "calculationId", source = "calculationRunId")
    @Mapping(target = "approvalStatus", source = "status")
    @Mapping(target = "rejectionReason", source = "reason")
    CalculationRejectionResponse toRejectionResponse(CalculationApproval approval);
}
