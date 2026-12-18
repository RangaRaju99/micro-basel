package com.baseltrack.mapper;

import com.baseltrack.dto.request.ModuleRequest;
import com.baseltrack.dto.request.ModuleUpdateRequest;
import com.baseltrack.dto.response.ModuleResponse;
import com.baseltrack.entity.ModuleMaster;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps module data between application representations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ModuleMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", source = "moduleCode")
    @Mapping(target = "name", source = "moduleName")
    @Mapping(target = "description", source = "moduleDescription")
    @Mapping(target = "createdAt", ignore = true)
    ModuleMaster toEntity(ModuleRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", ignore = true)
    @Mapping(target = "name", source = "moduleName")
    @Mapping(target = "description", source = "moduleDescription")
    @Mapping(target = "createdAt", ignore = true)
    void update(ModuleUpdateRequest request, @MappingTarget ModuleMaster module);

    @Mapping(target = "moduleId", source = "id")
    @Mapping(target = "moduleCode", source = "code")
    @Mapping(target = "moduleName", source = "name")
    @Mapping(target = "moduleDescription", source = "description")
    ModuleResponse toResponse(ModuleMaster module);

    List<ModuleResponse> toResponses(List<ModuleMaster> modules);
}
