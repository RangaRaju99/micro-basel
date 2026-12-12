package com.baseltrack.mapper;

import com.baseltrack.dto.response.ConfigurationHistoryResponse;
import com.baseltrack.entity.ConfigurationHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ConfigurationHistoryMapper {
    @Mapping(target = "historyId", source = "id")
    @Mapping(target = "previousValue", source = "oldValue")
    @Mapping(target = "previousDescription", ignore = true)
    @Mapping(target = "newDescription", ignore = true)
    @Mapping(target = "action", constant = "UPDATE")
    @Mapping(target = "traceId", ignore = true)
    ConfigurationHistoryResponse toResponse(ConfigurationHistory history);

    List<ConfigurationHistoryResponse> toResponses(List<ConfigurationHistory> history);
}
