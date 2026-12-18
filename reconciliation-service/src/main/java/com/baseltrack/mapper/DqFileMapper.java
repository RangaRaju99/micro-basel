package com.baseltrack.mapper;

import com.baseltrack.dto.response.DqResponses;
import com.baseltrack.entity.DataQualityFile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps dq file data between application representations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DqFileMapper {
    @Mapping(target = "status", expression = "java(com.baseltrack.enums.DqFileStatus.valueOf(file.getStatus()).name())")
    DqResponses.FileResponse toResponse(DataQualityFile file);

    List<DqResponses.FileResponse> toResponses(List<DataQualityFile> files);
}
