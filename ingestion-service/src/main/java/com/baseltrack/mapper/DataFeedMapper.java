package com.baseltrack.mapper;

import com.baseltrack.dto.request.DataFeedRequest;
import com.baseltrack.dto.request.DataFeedUpdateRequest;
import com.baseltrack.dto.response.DataFeedResponse;
import com.baseltrack.entity.DataFeed;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps data feed data between application representations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DataFeedMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", source = "feedCode")
    @Mapping(target = "name", source = "feedName")
    @Mapping(target = "format", source = "fileFormat")
    @Mapping(target = "status", expression = "java(com.baseltrack.enums.DataFeedStatus.valueOf(request.status()).name())")
    DataFeed toEntity(DataFeedRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sourceSystemId", ignore = true)
    @Mapping(target = "code", ignore = true)
    @Mapping(target = "name", source = "feedName")
    @Mapping(target = "format", source = "fileFormat")
    @Mapping(target = "status", expression = "java(com.baseltrack.enums.DataFeedStatus.valueOf(request.status()).name())")
    void update(DataFeedUpdateRequest request, @MappingTarget DataFeed feed);

    @Mapping(target = "fileFormat", source = "format")
    DataFeedResponse toResponse(DataFeed feed);

    List<DataFeedResponse> toResponses(List<DataFeed> feeds);
}
