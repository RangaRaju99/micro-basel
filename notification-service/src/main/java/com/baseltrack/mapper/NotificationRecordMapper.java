package com.baseltrack.mapper;

import com.baseltrack.dto.request.CreateNotificationRequest;
import com.baseltrack.dto.response.NotificationResponse;
import com.baseltrack.entity.NotificationRecord;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ObjectFactory;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps notification record data between application representations.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface NotificationRecordMapper {
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    NotificationRecord toEntity(CreateNotificationRequest request);

    NotificationResponse toResponse(NotificationRecord record);

    List<NotificationResponse> toResponses(List<NotificationRecord> records);

    @ObjectFactory
    default NotificationRecord createRecord(CreateNotificationRequest request) {
        return new NotificationRecord(request.name());
    }
}
