package com.baseltrack.mapper;

import com.baseltrack.dto.response.DqResponses;
import com.baseltrack.entity.ValidationResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps validation result data between application representations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ValidationResultMapper {
    @Mapping(target = "resultStatus", expression = "java(com.baseltrack.enums.ValidationResultStatus.valueOf(result.getResultStatus()).name())")
    @Mapping(target = "rowReference", ignore = true)
    DqResponses.ResultResponse toResponse(ValidationResult result);

    List<DqResponses.ResultResponse> toResponses(List<ValidationResult> results);
}
