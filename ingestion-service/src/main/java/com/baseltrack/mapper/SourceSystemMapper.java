package com.baseltrack.mapper;

import com.baseltrack.dto.request.SourceSystemRequest;
import com.baseltrack.dto.request.SourceSystemUpdateRequest;
import com.baseltrack.dto.response.SourceSystemResponse;
import com.baseltrack.entity.SourceSystem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps source system data between application representations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SourceSystemMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", source = "sourceSystemCode")
    @Mapping(target = "name", source = "sourceSystemName")
    @Mapping(target = "status", expression = "java(com.baseltrack.enums.SourceSystemStatus.valueOf(request.status()).name())")
    @Mapping(target = "createdAt", ignore = true)
    SourceSystem toEntity(SourceSystemRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", ignore = true)
    @Mapping(target = "name", source = "sourceSystemName")
    @Mapping(target = "status", expression = "java(com.baseltrack.enums.SourceSystemStatus.valueOf(request.status()).name())")
    @Mapping(target = "createdAt", ignore = true)
    void update(SourceSystemUpdateRequest request, @MappingTarget SourceSystem sourceSystem);

    @Mapping(target = "sourceType", ignore = true)
    SourceSystemResponse toResponse(SourceSystem sourceSystem);

    List<SourceSystemResponse> toResponses(List<SourceSystem> sourceSystems);
}
