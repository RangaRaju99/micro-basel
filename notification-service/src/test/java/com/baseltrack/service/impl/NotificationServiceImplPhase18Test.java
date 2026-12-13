package com.baseltrack.service.impl;
import com.baseltrack.entity.*;import com.baseltrack.exception.*;
import com.baseltrack.dto.response.NotificationResponse;
import com.baseltrack.mapper.NotificationRecordMapper;
import com.baseltrack.repository.*;
import com.baseltrack.mapper.NotificationRecordMapperImpl;
import org.junit.jupiter.api.*;import org.junit.jupiter.api.extension.ExtendWith;import org.junit.jupiter.api.io.TempDir;
import org.mockito.*;import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.*;import java.util.*;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.ArgumentMatchers.*;import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class NotificationServiceImplPhase18Test {
 @Mock NotificationRepository legacy;@Mock RegulatoryQueryRepository queries;@Mock QueryAssignmentRepository assignments;
 @Mock QueryResponseRepository responses;@Mock QueryClarificationRepository clarifications;@Mock QueryStatusHistoryRepository history;
 @Mock QueryAttachmentRepository attachments;@Mock NotificationEntityRepository notifications;
 @TempDir Path temp;private NotificationServiceImpl service;
 @BeforeEach void setUp() throws Exception{service=new NotificationServiceImpl(legacy,queries,assignments,responses,clarifications,history,attachments,notifications,new NotificationRecordMapperImpl(),temp.toString());}
 @Test void requiresSingleBank(){assertThrows(BankAccessDeniedException.class,()->service.execute("GET","/api/queries/dashboard",Map.of(),Map.of(),List.of(), "2","trace")); }
 @Test void rejectsMissingQueryContent(){assertThrows(InvalidRequestException.class,()->service.execute("POST","/api/queries",Map.of(),Map.of("title",""),List.of(1L),"2","trace")); }
 @Test void createsQueryAndNotification(){Map<String,Object> b=Map.of("title","Missing evidence","description","Submit evidence","priority","HIGH");when(queries.save(any())).thenAnswer(i->{RegulatoryQuery q=i.getArgument(0);q.setId(11L);return q;});Map<String,Object> out=service.execute("POST","/api/queries",Map.of(),b,List.of(1L),"2","trace");assertEquals("OPEN",((RegulatoryQuery)out.get("query")).getStatus());verify(notifications,atLeastOnce()).save(any());verify(history).save(any(QueryStatusHistory.class));}
 @Test void rejectsCrossBankQuery(){RegulatoryQuery q=new RegulatoryQuery();q.setId(12L);q.setBankId(2L);when(queries.findById(12L)).thenReturn(Optional.of(q));assertThrows(BankAccessDeniedException.class,()->service.execute("GET","/api/queries/12",Map.of("queryId","12"),Map.of(),List.of(1L),"2","trace")); }
 @Test void reopenRequiresClosed(){RegulatoryQuery q=new RegulatoryQuery();q.setId(13L);q.setBankId(1L);q.setStatus("OPEN");when(queries.findById(13L)).thenReturn(Optional.of(q));assertThrows(InvalidQueryStateException.class,()->service.execute("POST","/api/queries/13/reopen",Map.of("queryId","13"),Map.of(),List.of(1L),"2","trace")); }
 @Test void attachmentRemainsQuarantined(){RegulatoryQuery q=new RegulatoryQuery();q.setId(14L);q.setBankId(1L);q.setStatus("OPEN");when(queries.findById(14L)).thenReturn(Optional.of(q));Map<String,Object> b=Map.of("originalFileName","evidence.pdf","checksum","abc","fileSize","100");Map<String,Object> out=service.execute("POST","/api/queries/14/attachments",Map.of("queryId","14"),b,List.of(1L),"2","trace");assertEquals("UNVERIFIED",out.get("verificationStatus"));verify(attachments).save(any(QueryAttachment.class)); }
 @Test void exportUsesOnlyCsv(){Map<String,Object> b=Map.of("format","CSV");Map<String,Object> out=service.execute("POST","/api/queries/export",Map.of(),b,List.of(1L),"2","trace");assertEquals("GENERATED",out.get("status"));assertEquals("CSV",out.get("exportFormat"));assertThrows(InvalidRequestException.class,()->service.execute("POST","/api/queries/export",Map.of(),Map.of("format","PDF"),List.of(1L),"2","trace")); }
 @Test void legacyCreateGetAndListUseMappedResponses() throws Exception{when(legacy.save(any())).thenAnswer(invocation->invocation.getArgument(0));NotificationResponse created=service.create(new com.baseltrack.dto.request.CreateNotificationRequest("Reminder"));assertEquals("Reminder",created.name());when(legacy.findById(12L)).thenReturn(Optional.of(new NotificationRecord("Alert")));assertEquals("Alert",service.get(12L).name());when(legacy.findAll()).thenReturn(List.of(new NotificationRecord("Digest")));assertEquals("Digest",service.list().get(0).name());}
 @Test void internalNotificationEventPersistsWithoutExternalDelivery(){
  com.baseltrack.dto.request.InternalNotificationEventRequest request=new com.baseltrack.dto.request.InternalNotificationEventRequest("evt-001",1L,7L,"Risk Analyst","REPORT_READY","Report is ready","REPORT","44");
  when(notifications.findByRelatedEntityAndRelatedEntityId("REPORT","evt-001")).thenReturn(Optional.empty());
  when(notifications.save(any(Notification.class))).thenAnswer(i->{Notification n=i.getArgument(0);n.setId(55L);return n;});
  com.baseltrack.dto.response.InternalNotificationEventResponse result=service.createEvent(request);
  assertEquals("PERSISTED",result.persistenceStatus());
  assertEquals("NOT_CONFIGURED",result.deliveryStatus());
  assertFalse(result.duplicate());
  verify(notifications).save(any(Notification.class));
 }
 @Test void internalNotificationEventIsIdempotent(){
  com.baseltrack.dto.request.InternalNotificationEventRequest request=new com.baseltrack.dto.request.InternalNotificationEventRequest("evt-002",1L,7L,"Risk Analyst","REPORT_READY","Report is ready","REPORT","44");
  Notification existing=new Notification();existing.setId(56L);
  when(notifications.findByRelatedEntityAndRelatedEntityId("REPORT","evt-002")).thenReturn(Optional.of(existing));
  com.baseltrack.dto.response.InternalNotificationEventResponse result=service.createEvent(request);
  assertTrue(result.duplicate());
  assertEquals(56L,result.notificationId());
  verify(notifications,never()).save(any(Notification.class));
 }
}
