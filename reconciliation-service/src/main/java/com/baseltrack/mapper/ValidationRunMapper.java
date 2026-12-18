package com.baseltrack.mapper;

import com.baseltrack.dto.response.DqResponses;
import com.baseltrack.entity.ValidationRun;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps validation run data between application representations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ValidationRunMapper {
    @Mapping(target = "status", expression = "java(com.baseltrack.enums.ValidationRunStatus.valueOf(run.getStatus()).name())")
    DqResponses.RunResponse toResponse(ValidationRun run);

    List<DqResponses.RunResponse> toResponses(List<ValidationRun> runs);
}
