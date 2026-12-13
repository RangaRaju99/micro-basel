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

 @Test void assignmentUpdatesQueryAndPersistsAssignmentHistory(){
  RegulatoryQuery q=query(21L,1L,"OPEN");
  when(queries.findById(21L)).thenReturn(Optional.of(q));
  Map<String,Object> result=service.execute("POST","/api/queries/21/assign",Map.of("queryId","21"),
   Map.of("assignedUserId","44","assignedRole","Risk Analyst"),List.of(1L),"7","trace");
  assertEquals("ASSIGNED",q.getStatus());
  assertEquals(44L,q.getAssignedUserId());
  assertEquals("Risk Analyst",q.getAssignedRole());
  assertNotNull(result.get("assignment"));
  ArgumentCaptor<QueryStatusHistory> saved=ArgumentCaptor.forClass(QueryStatusHistory.class);
  verify(history).save(saved.capture());
  assertEquals("ASSIGNED",saved.getValue().getNewStatus());
  verify(assignments).save(any(QueryAssignment.class));
 }

 @Test void responseSubmissionPersistsResponseAndTransitionsQuery(){
  RegulatoryQuery q=query(22L,1L,"IN_PROGRESS");
  when(queries.findById(22L)).thenReturn(Optional.of(q));
  Map<String,Object> result=service.execute("POST","/api/queries/22/responses",Map.of("queryId","22"),
   Map.of("responseText","Evidence attached"),List.of(1L),"7","trace");
  assertEquals("RESPONDED",q.getStatus());
  QueryResponse response=(QueryResponse)result.get("response");
  assertEquals(22L,response.getQueryId());
  assertEquals("Evidence attached",response.getResponseText());
  assertEquals(7L,response.getRespondingUserId());
  verify(responses).save(response);
 }

 @Test void closingThenReopeningQueryRecordsBothTransitions(){
  RegulatoryQuery q=query(23L,1L,"IN_PROGRESS");
  when(queries.findById(23L)).thenReturn(Optional.of(q));
  Map<String,String> variables=Map.of("queryId","23");
  Map<String,Object> closed=service.execute("POST","/api/queries/23/close",variables,
   Map.of("reason","Resolved"),List.of(1L),"7","trace-close");
  assertEquals("CLOSED",q.getStatus());
  assertEquals("IN_PROGRESS",closed.get("previousStatus"));
  assertNotNull(q.getClosedAt());
  Map<String,Object> reopened=service.execute("POST","/api/queries/23/reopen",variables,
   Map.of("reason","Further review"),List.of(1L),"7","trace-reopen");
  assertEquals("OPEN",q.getStatus());
  assertEquals("CLOSED",reopened.get("previousStatus"));
  ArgumentCaptor<QueryStatusHistory> saved=ArgumentCaptor.forClass(QueryStatusHistory.class);
  verify(history,times(2)).save(saved.capture());
  assertEquals(List.of("CLOSED","OPEN"),saved.getAllValues().stream()
   .map(QueryStatusHistory::getNewStatus).toList());
 }

 @Test void searchAndExportAreRestrictedToTheRequestedBank(){
  RegulatoryQuery matching=query(31L,1L,"OPEN");
  matching.setTitle("Missing, evidence");
  matching.setDescription("Upload evidence");
  matching.setPriority("HIGH");
  RegulatoryQuery closed=query(32L,1L,"CLOSED");
  RegulatoryQuery otherBank=query(33L,2L,"OPEN");
  when(queries.findAll()).thenReturn(List.of(matching,closed,otherBank));
  Map<String,Object> found=service.execute("POST","/api/queries/search",Map.of(),
   Map.of("term","evidence","status","OPEN"),List.of(1L),"7","trace");
  assertEquals(List.of(matching),found.get("queries"));
  Map<String,Object> exported=service.execute("POST","/api/queries/export",Map.of(),
   Map.of("format","CSV"),List.of(1L),"7","trace");
  String csv=(String)exported.get("content");
  assertTrue(csv.contains("Missing  evidence"));
  assertFalse(csv.contains("33,"));
  Map<String,Object> dashboard=service.execute("GET","/api/queries/dashboard",Map.of(),Map.of(),
   List.of(1L),"7","trace");
  assertEquals(2,dashboard.get("total"));
  assertEquals(1L,dashboard.get("closed"));
 }

 @Test void uploadRejectsFilesOverTheConfiguredMaximum(){
  RegulatoryQuery q=query(24L,1L,"OPEN");
  when(queries.findById(24L)).thenReturn(Optional.of(q));
  Map<String,Object> body=Map.of("originalFileName","evidence.pdf","checksum","abc",
   "fileSize",Integer.toString(25*1024*1024+1));
  assertThrows(FileSizeExceededException.class,()->service.execute("POST","/api/queries/24/attachments",
   Map.of("queryId","24"),body,List.of(1L),"7","trace"));
  verify(attachments,never()).save(any(QueryAttachment.class));
 }

 @Test void overdueRemindersSkipCurrentAndClosedQueries(){
  RegulatoryQuery overdue=query(41L,1L,"OPEN");
  overdue.setAssignedUserId(44L);
  overdue.setAssignedRole("Risk Analyst");
  overdue.setDueDate(java.time.LocalDate.now().minusDays(1));
  RegulatoryQuery closed=query(42L,1L,"CLOSED");
  closed.setDueDate(java.time.LocalDate.now().minusDays(1));
  RegulatoryQuery current=query(43L,1L,"OPEN");
  current.setDueDate(java.time.LocalDate.now());
  when(queries.findAll()).thenReturn(List.of(overdue,closed,current));
  service.sendDueReminders();
  ArgumentCaptor<Notification> saved=ArgumentCaptor.forClass(Notification.class);
  verify(notifications).save(saved.capture());
  assertEquals(44L,saved.getValue().getRecipientUserId());
  assertEquals("QUERY_OVERDUE",saved.getValue().getNotificationType());
  assertTrue(saved.getValue().getMessage().contains("41"));
 }

 @Test void assignedClosedOverdueAndAgingViewsRemainBankScoped(){
  RegulatoryQuery overdue=query(51L,1L,"ASSIGNED");
  overdue.setAssignedUserId(7L);
  overdue.setDueDate(java.time.LocalDate.now().minusDays(1));
  RegulatoryQuery closed=query(52L,1L,"CLOSED");
  RegulatoryQuery anotherBank=query(53L,2L,"CLOSED");
  when(queries.findAll()).thenReturn(List.of(overdue,closed,anotherBank));
  assertEquals(List.of(overdue),service.execute("GET","/api/queries/assigned",Map.of(),Map.of(),
   List.of(1L),"7","trace").get("queries"));
  assertEquals(List.of(closed),service.execute("GET","/api/queries/closed",Map.of(),Map.of(),
   List.of(1L),"7","trace").get("queries"));
  assertEquals(List.of(overdue),service.execute("GET","/api/queries/overdue",Map.of(),Map.of(),
   List.of(1L),"7","trace").get("queries"));
  Map<String,Object> aging=service.execute("GET","/api/queries/aging",Map.of(),Map.of(),
   List.of(1L),"7","trace");
  @SuppressWarnings("unchecked")
  Map<String,Long> buckets=(Map<String,Long>)aging.get("agingBuckets");
  assertEquals(1L,buckets.get("OVERDUE"));
  assertEquals(0L,buckets.get("CURRENT"));
 }

 @Test void bulkAssignmentAppliesAssignmentsToEachAuthorizedQuery(){
  RegulatoryQuery first=query(61L,1L,"OPEN");
  RegulatoryQuery second=query(62L,1L,"OPEN");
  when(queries.findById(61L)).thenReturn(Optional.of(first));
  when(queries.findById(62L)).thenReturn(Optional.of(second));
  when(queries.save(any())).thenAnswer(invocation->invocation.getArgument(0));
  Map<String,Object> result=service.execute("POST","/api/queries/bulk-assign",Map.of(),
   Map.of("queryIds",List.of(61,62),"assignedRole","Risk Analyst"),List.of(1L),"7","trace");
  assertEquals(List.of(61L,62L),result.get("assignedQueryIds"));
  assertEquals("ASSIGNED",first.getStatus());
  assertEquals("ASSIGNED",second.getStatus());
  verify(assignments,times(2)).save(any(QueryAssignment.class));
  verify(history,times(2)).save(any(QueryStatusHistory.class));
  verify(notifications,times(2)).save(any(Notification.class));
 }

 @Test void reassignmentReleasesPreviousActiveAssignment(){
  RegulatoryQuery q=query(63L,1L,"ASSIGNED");
  q.setAssignedUserId(8L);
  QueryAssignment previous=new QueryAssignment();
  previous.setId(64L);
  previous.setQueryId(63L);
  QueryAssignment released=new QueryAssignment();
  released.setId(65L);
  released.setQueryId(63L);
  released.setReleasedAt(java.time.Instant.now());
  when(queries.findById(63L)).thenReturn(Optional.of(q));
  when(assignments.findAll()).thenReturn(List.of(previous,released));
  when(queries.save(any())).thenAnswer(invocation->invocation.getArgument(0));
  service.execute("POST","/api/queries/63/reassign",Map.of("queryId","63"),
   Map.of("assignedUserId","9","assignedRole","Compliance Officer"),List.of(1L),"7","trace");
  assertNotNull(previous.getReleasedAt());
  assertNotNull(released.getReleasedAt());
  assertEquals(9L,q.getAssignedUserId());
  verify(assignments,times(2)).save(any(QueryAssignment.class));
 }

 @Test void queryEditingAndDeletionRespectLifecycleState(){
  RegulatoryQuery editable=query(71L,1L,"OPEN");
  when(queries.findById(71L)).thenReturn(Optional.of(editable));
  when(queries.save(any())).thenAnswer(invocation->invocation.getArgument(0));
  Map<String,Object> edited=service.execute("PUT","/api/queries/71",Map.of("queryId","71"),
   Map.of("title","Updated title","priority","HIGH"),List.of(1L),"7","trace");
  assertEquals("Updated title",((RegulatoryQuery)edited.get("query")).getTitle());
  assertEquals("HIGH",editable.getPriority());
  RegulatoryQuery deletable=query(72L,1L,"REJECTED");
  when(queries.findById(72L)).thenReturn(Optional.of(deletable));
  Map<String,Object> deleted=service.execute("DELETE","/api/queries/72",Map.of("queryId","72"),
   Map.of(),List.of(1L),"7","trace");
  assertEquals(true,deleted.get("deleted"));
  verify(queries).delete(deletable);
 }

 @Test void metricsCountResponsesAndRejectNonCsvExport(){
  RegulatoryQuery open=query(81L,1L,"OPEN");
  when(queries.findAll()).thenReturn(List.of(open));
  QueryResponse response=new QueryResponse();
  response.setQueryId(81L);
  when(responses.findAll()).thenReturn(List.of(response));
  Map<String,Object> metrics=service.execute("GET","/api/queries/metrics",Map.of(),Map.of(),
   List.of(1L),"7","trace");
  assertEquals(1,metrics.get("totalQueries"));
  assertEquals(1L,metrics.get("averageResponseCount"));
  assertThrows(InvalidRequestException.class,()->service.execute("POST","/api/queries/export",Map.of(),
   Map.of("format","PDF"),List.of(1L),"7","trace"));
 }

 private RegulatoryQuery query(Long id,Long bankId,String status){
  RegulatoryQuery q=new RegulatoryQuery();q.setId(id);q.setBankId(bankId);q.setStatus(status);
  q.setTitle("Query "+id);q.setDescription("Description");return q;
 }
}
