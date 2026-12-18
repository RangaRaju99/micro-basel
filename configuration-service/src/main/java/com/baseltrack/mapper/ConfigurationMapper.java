package com.baseltrack.mapper;

import com.baseltrack.dto.request.SystemConfigurationRequest;
import com.baseltrack.dto.request.SystemConfigurationUpdateRequest;
import com.baseltrack.dto.response.ConfigurationResponse;
import com.baseltrack.entity.SystemConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps configuration data between application representations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ConfigurationMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    SystemConfiguration toEntity(SystemConfigurationRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "configKey", ignore = true)
    @Mapping(target = "moduleId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    void update(SystemConfigurationUpdateRequest request, @MappingTarget SystemConfiguration configuration);

    @Mapping(target = "configId", source = "id")
    @Mapping(target = "version", expression = "java(configuration.getVersion() == 0 ? 1 : configuration.getVersion())")
    ConfigurationResponse toResponse(SystemConfiguration configuration);

    List<ConfigurationResponse> toResponses(List<SystemConfiguration> configurations);
}
