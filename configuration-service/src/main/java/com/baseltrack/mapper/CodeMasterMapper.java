package com.baseltrack.mapper;

import com.baseltrack.dto.request.CodeMasterRequest;
import com.baseltrack.dto.request.CodeMasterUpdateRequest;
import com.baseltrack.dto.response.CodeMasterResponse;
import com.baseltrack.entity.CodeMaster;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps code master data between application representations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CodeMasterMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "description", source = "codeDescription")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CodeMaster toEntity(CodeMasterRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "codeType", ignore = true)
    @Mapping(target = "description", source = "codeDescription")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(CodeMasterUpdateRequest request, @MappingTarget CodeMaster codeMaster);

    @Mapping(target = "codeId", source = "id")
    @Mapping(target = "codeDescription", source = "description")
    CodeMasterResponse toResponse(CodeMaster codeMaster);

    List<CodeMasterResponse> toResponses(List<CodeMaster> codeMasters);
}
