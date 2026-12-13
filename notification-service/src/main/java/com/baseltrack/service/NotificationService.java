package com.baseltrack.service;
import com.baseltrack.dto.request.CreateNotificationRequest;
import com.baseltrack.dto.response.NotificationResponse;
import com.baseltrack.dto.request.InternalNotificationEventRequest;
import com.baseltrack.dto.response.InternalNotificationEventResponse;
import java.util.List;
import java.util.Map;
public interface NotificationService{
 NotificationResponse create(CreateNotificationRequest r);
 NotificationResponse get(Long id);
 List<NotificationResponse> list();
 InternalNotificationEventResponse createEvent(InternalNotificationEventRequest request);
 Map<String,Object> execute(String method,String path,Map<String,String> variables,Map<String,Object> body,List<Long> bankIds,String actorUserId,String traceId);
}
