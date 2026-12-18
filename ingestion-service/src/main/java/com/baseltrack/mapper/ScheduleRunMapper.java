package com.baseltrack.mapper;

import com.baseltrack.dto.response.ScheduleRunResponse;
import com.baseltrack.entity.IngestionScheduleRun;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps schedule run data between application representations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ScheduleRunMapper {
    @Mapping(target = "failureCategory", source = "failureDetails")
    @Mapping(target = "status", expression = "java(com.baseltrack.enums.ScheduleRunStatus.valueOf(run.getStatus()).name())")
    ScheduleRunResponse toResponse(IngestionScheduleRun run);

    List<ScheduleRunResponse> toResponses(List<IngestionScheduleRun> runs);
}
