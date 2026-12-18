package com.baseltrack.mapper;

import com.baseltrack.dto.response.CalculationResponses.CalculationSnapshotFileResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationSnapshotResponse;
import com.baseltrack.entity.CalculationSnapshot;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

/**
 * Maps calculation snapshot data between application representations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CalculationSnapshotMapper {
    @Mapping(target = "snapshotId", source = "id")
    @Mapping(target = "calculationId", source = "calculationRunId")
    @Mapping(target = "status", constant = "AVAILABLE")
    @Mapping(target = "reason", ignore = true)
    @Mapping(target = "createdAt", source = "createdAt")
    CalculationSnapshotResponse toResponse(CalculationSnapshot snapshot);

    @Mapping(target = "snapshotId", source = "id")
    @Mapping(target = "calculationId", source = "calculationRunId")
    @Mapping(target = "status", constant = "METADATA_ONLY")
    @Mapping(target = "reason", constant = "Snapshot binary content is not stored by the current schema")
    CalculationSnapshotFileResponse toFileResponse(CalculationSnapshot snapshot);
}
