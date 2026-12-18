package com.baseltrack.mapper;

import com.baseltrack.dto.response.IngestionScheduleResponse;
import com.baseltrack.entity.IngestionSchedule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps ingestion schedule data between application representations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface IngestionScheduleMapper {
    @Mapping(target = "feedId", source = "dataFeedId")
    @Mapping(target = "scheduleName", ignore = true)
    @Mapping(target = "frequency", ignore = true)
    @Mapping(target = "executionTime", ignore = true)
    @Mapping(target = "status", expression = "java(com.baseltrack.enums.ScheduleStatus.valueOf(schedule.getStatus()).name())")
    IngestionScheduleResponse toResponse(IngestionSchedule schedule);

    List<IngestionScheduleResponse> toResponses(List<IngestionSchedule> schedules);
}
