package com.baseltrack.service.impl;
import com.baseltrack.dto.request.CreateNotificationRequest;
import com.baseltrack.dto.request.InternalNotificationEventRequest;
import com.baseltrack.dto.response.NotificationResponse;
import com.baseltrack.dto.response.InternalNotificationEventResponse;
import com.baseltrack.entity.*;
import com.baseltrack.exception.*;
import com.baseltrack.mapper.NotificationRecordMapper;
import com.baseltrack.repository.*;
import com.baseltrack.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
/**
 * Implements notification business operations.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service @Transactional @Slf4j
public class NotificationServiceImpl implements NotificationService {
 private final NotificationRepository legacy;private final RegulatoryQueryRepository queries;private final QueryAssignmentRepository assignments;
 private final QueryResponseRepository responses;private final QueryClarificationRepository clarifications;
 private final QueryStatusHistoryRepository history;private final QueryAttachmentRepository attachments;
 private final NotificationEntityRepository notifications;private final Path storageRoot;
 private final NotificationRecordMapper notificationRecordMapper;
 public NotificationServiceImpl(NotificationRepository legacy,RegulatoryQueryRepository queries,QueryAssignmentRepository assignments,QueryResponseRepository responses,QueryClarificationRepository clarifications,QueryStatusHistoryRepository history,QueryAttachmentRepository attachments,NotificationEntityRepository notifications,NotificationRecordMapper notificationRecordMapper,@Value("${app.notification.storage-root:${java.io.tmpdir}/baseltrack-query-attachments}")String root)throws java.io.IOException{this.legacy=legacy;this.queries=queries;this.assignments=assignments;this.responses=responses;this.clarifications=clarifications;this.history=history;this.attachments=attachments;this.notifications=notifications;this.notificationRecordMapper=notificationRecordMapper;this.storageRoot=Paths.get(root).toAbsolutePath().normalize();Files.createDirectories(storageRoot);}
 @Override public NotificationResponse create(CreateNotificationRequest r){return notificationRecordMapper.toResponse(legacy.save(notificationRecordMapper.toEntity(r)));}
 @Override public NotificationResponse get(Long id){return legacy.findById(id).map(notificationRecordMapper::toResponse).orElseThrow(()->new ResourceNotFoundException("Notification not found"));}
 @Override public java.util.List<NotificationResponse> list(){return notificationRecordMapper.toResponses(legacy.findAll());}
 @Override public InternalNotificationEventResponse createEvent(InternalNotificationEventRequest request){
  if(request.recipientUserId()==null&&(request.recipientRole()==null||request.recipientRole().isBlank()))
   throw new InvalidRequestException("A recipient user or role is required");
  String entity=request.relatedEntity()==null||request.relatedEntity().isBlank()?"NOTIFICATION":request.relatedEntity();
  String entityId=request.eventId();
  java.util.Optional<Notification> existing=notifications.findByRelatedEntityAndRelatedEntityId(entity,entityId);
  if(existing.isPresent()){log.debug("NOTIFICATION_EVENT_DEDUPLICATED notificationId={}",existing.get().getId());return new InternalNotificationEventResponse(existing.get().getId(),request.eventId(),"PERSISTED","NOT_CONFIGURED",true);}
  Notification n=new Notification();
  n.setRecipientUserId(request.recipientUserId());
  n.setRecipientRole(request.recipientRole());
  n.setNotificationType(request.notificationType());
  n.setMessage(request.message());
  n.setRelatedEntity(entity);
  n.setRelatedEntityId(entityId);
  n.setStatus("UNREAD");
  n=notifications.save(n);
  log.info("NOTIFICATION_EVENT_PERSISTED notificationId={}",n.getId());
  return new InternalNotificationEventResponse(n.getId(),request.eventId(),"PERSISTED","NOT_CONFIGURED",false);
 }
 @Override @PreAuthorize("isAuthenticated()") public Map<String,Object> execute(String method,String path,Map<String,String> variables,Map<String,Object> body,List<Long> bankIds,String actor,String trace){
  Map<String,Object>b=body==null?Map.of():body;Long bank=uniqueBank(bankIds);
  if(path.startsWith("/api/queries")&&!path.equals("/api/queries/dashboard")&&!path.equals("/api/queries/metrics")&&!path.equals("/api/queries/search")&&!path.equals("/api/queries/export")&&!path.equals("/api/queries/bulk-assign")&&!path.equals("/api/queries/assigned")&&!path.equals("/api/queries/closed")&&!path.equals("/api/queries/overdue")&&!path.equals("/api/queries/aging"))return queryOperations(method,path,variables,b,bank,actor);
  if(path.equals("/api/queries/dashboard"))return dashboard(bank);
  if(path.equals("/api/queries"))return Map.of("queries",queries.findAll().stream().filter(q->bank.equals(q.getBankId())).toList());
  if(path.equals("/api/queries/assigned"))return Map.of("queries",queries.findAll().stream().filter(q->bank.equals(q.getBankId())).filter(q->q.getAssignedUserId()!=null&&q.getAssignedUserId().equals(parseActor(actor))).toList());
  if(path.equals("/api/queries/closed"))return Map.of("queries",queries.findAll().stream().filter(q->bank.equals(q.getBankId())).filter(q->"CLOSED".equals(q.getStatus())).toList());
  if(path.equals("/api/queries/overdue"))return overdue(bank);
  if(path.equals("/api/queries/metrics"))return metrics(bank);
  if(path.equals("/api/queries/bulk-assign"))return bulkAssign(b,bank,actor);
  if(path.equals("/api/queries/search"))return search(b,bank);
  if(path.equals("/api/queries/export"))return export(b,bank);
  if(path.equals("/api/notifications/send"))return sendNotification(b,bank,actor);
  if(path.equals("/api/notifications/dashboard"))return Map.of("notifications",notifications.findAll());
  if(path.equals("/api/queries/aging"))return aging(bank);
  throw new InvalidRequestException("Unsupported notification operation");
 }
 private Long uniqueBank(List<Long>b){if(b==null||b.size()!=1)throw new BankAccessDeniedException("A single unambiguous authorized bank is required");return b.get(0);}
 private Map<String,Object> queryOperations(String method,String path,Map<String,String>v,Map<String,Object>b,Long bank,String actor){
  if("POST".equals(method)&&path.equals("/api/queries")){String title=text(b,"title"),description=text(b,"description");if(title.isBlank()||description.isBlank())throw new InvalidRequestException("Title and description are required");RegulatoryQuery q=new RegulatoryQuery();q.setTitle(title);q.setDescription(description);q.setReportId(b.containsKey("reportId")?longValue(b,"reportId"):null);q.setBankId(bank);q.setPriority(text(b,"priority","NORMAL"));q.setAssignedRole(text(b,"assignedRole"));q.setAssignedUserId(b.containsKey("assignedUserId")?parseActor(text(b,"assignedUserId")):null);if(b.containsKey("dueDate"))q.setDueDate(LocalDate.parse(text(b,"dueDate")));q.setStatus("OPEN");q=queries.save(q);history(q,null,"OPEN",actor,text(b,"reason"));notify(q.getAssignedUserId(),q.getAssignedRole(),"QUERY_CREATED","Query "+q.getId()+" created");return Map.of("query",q);}
  if(v.containsKey("queryId")&&!path.contains("/"))return queryOnly(v.get("queryId"),bank);
  if(v.containsKey("queryId")){
   String id=v.get("queryId");RegulatoryQuery q=query(id,bank);
   if(path.endsWith("/assign")||path.endsWith("/reassign"))return assign(q,b,actor,path.endsWith("/reassign"));
   if(path.endsWith("/accept"))return transition(q,"ASSIGNED".equals(q.getStatus())?"IN_PROGRESS":"IN_PROGRESS",b,actor,"ACCEPTED");
   if(path.endsWith("/reject"))return transition(q,"REJECTED",b,actor,text(b,"reason"));
   if(path.endsWith("/responses")){if("POST".equals(method)){if(!b.containsKey("responseText"))throw new InvalidRequestException("Response text is required");QueryResponse r=new QueryResponse();r.setQueryId(q.getId());r.setResponseText(text(b,"responseText"));r.setRespondingUserId(parseActor(actor));responses.save(r);transition(q,"RESPONDED",b,actor,"Response submitted");return Map.of("response",r);}return Map.of("responses",responses.findAll().stream().filter(r->r.getQueryId().equals(q.getId())).toList());}
   if(path.endsWith("/clarification")){QueryClarification c=new QueryClarification();c.setQueryId(q.getId());c.setRequestText(text(b,"requestText"));c.setRequestedBy(parseActor(actor));clarifications.save(c);transition(q,"CLARIFICATION_REQUESTED",b,actor,"Clarification requested");return Map.of("clarification",c);}
   if(path.endsWith("/clarification-response")){QueryClarification c=clarifications.findAll().stream().filter(x->x.getQueryId().equals(q.getId())&&x.getResponseText()==null).findFirst().orElseThrow(()->new ResourceNotFoundException("Open clarification not found"));c.setResponseText(text(b,"responseText"));c.setRespondedBy(parseActor(actor));c.setRespondedAt(Instant.now());clarifications.save(c);transition(q,"RESPONDED",b,actor,"Clarification submitted");return Map.of("clarification",c);}
   if(path.endsWith("/escalate"))return transition(q,"ESCALATED",b,actor,text(b,"reason"));
   if(path.endsWith("/hold"))return transition(q,"ON_HOLD",b,actor,text(b,"reason"));
   if(path.endsWith("/resume"))return transition(q,"IN_PROGRESS",b,actor,text(b,"reason"));
   if(path.endsWith("/close"))return transition(q,"CLOSED",b,actor,text(b,"reason"));
   if(path.endsWith("/reopen")){if(!"CLOSED".equals(q.getStatus()))throw new InvalidQueryStateException("Only closed queries may reopen");return transition(q,"OPEN",b,actor,text(b,"reason")); }
   if(path.endsWith("/history"))return Map.of("history",history.findAll().stream().filter(h->h.getQueryId().equals(q.getId())).toList());
   if(path.endsWith("/attachments")&&"POST".equals(method))return attachmentUpload(q,b,actor);
   if(path.endsWith("/attachments"))return Map.of("attachments",attachments.findAll().stream().filter(a->a.getQueryId().equals(q.getId())).toList());
   if(path.contains("/attachments/")){Long aid=Long.valueOf(v.get("attachmentId"));QueryAttachment a=attachments.findById(aid).orElseThrow(()->new ResourceNotFoundException("Attachment not found"));if(!a.getQueryId().equals(q.getId()))throw new InvalidRequestException("Attachment is outside query");return Map.of("attachment",a,"downloadStatus","BLOCKED","reason","Malware verification and authorized file storage are unavailable");}
   if("PUT".equals(method)){if(!Set.of("OPEN","ASSIGNED").contains(q.getStatus()))throw new InvalidQueryStateException("Query is not editable");if(b.containsKey("title"))q.setTitle(text(b,"title"));if(b.containsKey("description"))q.setDescription(text(b,"description"));if(b.containsKey("priority"))q.setPriority(text(b,"priority"));queries.save(q);return Map.of("query",q);}
   if("DELETE".equals(method)){if(!Set.of("OPEN","REJECTED").contains(q.getStatus()))throw new InvalidQueryStateException("Query cannot be deleted");queries.delete(q);return Map.of("deleted",true);}
  }
  return Map.of("queries",queries.findAll().stream().filter(q->bank.equals(q.getBankId())).toList());
 }
 private Map<String,Object> queryOnly(String id,Long bank){return Map.of("query",query(id,bank));}
 private RegulatoryQuery query(String id,Long bank){RegulatoryQuery q=queries.findById(Long.valueOf(id)).orElseThrow(()->new ResourceNotFoundException("Query not found"));if(q.getBankId()!=null&&!bank.equals(q.getBankId()))throw new BankAccessDeniedException("Query is outside bank scope");return q;}
 private Map<String,Object> assign(RegulatoryQuery q,Map<String,Object>b,String actor,boolean reassign){if(reassign&&q.getAssignedUserId()!=null){for(QueryAssignment old:assignments.findAll().stream().filter(a->a.getQueryId().equals(q.getId())&&a.getReleasedAt()==null).toList()){old.setReleasedAt(Instant.now());assignments.save(old);}}if(!b.containsKey("assignedUserId")&&!b.containsKey("assignedRole"))throw new InvalidRequestException("Assignment user or role is required");Long user=b.containsKey("assignedUserId")?parseActor(text(b,"assignedUserId")):null;String role=text(b,"assignedRole");QueryAssignment a=new QueryAssignment();a.setQueryId(q.getId());a.setAssignedUserId(user);a.setAssignedRole(role);a.setActorUserId(parseActor(actor));assignments.save(a);q.setAssignedUserId(user);q.setAssignedRole(role);q.setStatus("ASSIGNED");queries.save(q);history(q,"OPEN","ASSIGNED",actor,reassign?"Reassigned":"Assigned");notify(user,role,"QUERY_ASSIGNED","Query "+q.getId()+" assigned");return Map.of("query",q,"assignment",a);}
 private Map<String,Object> transition(RegulatoryQuery q,String newStatus,Map<String,Object>b,String actor,String reason){String old=q.getStatus();q.setStatus(newStatus);if("CLOSED".equals(newStatus))q.setClosedAt(Instant.now());queries.save(q);history(q,old,newStatus,actor,reason);notify(q.getAssignedUserId(),q.getAssignedRole(),"QUERY_STATUS_"+newStatus,"Query "+q.getId()+" changed to "+newStatus);log.info("REGULATORY_QUERY_STATUS_CHANGED queryId={} previousStatus={} newStatus={}",q.getId(),old,newStatus);return Map.of("query",q,"previousStatus",old,"newStatus",newStatus);}
 private void history(RegulatoryQuery q,String previous,String next,String actor,String reason){QueryStatusHistory h=new QueryStatusHistory();h.setQueryId(q.getId());h.setPreviousStatus(previous);h.setNewStatus(next);h.setActorUserId(parseActor(actor));h.setReason(reason);history.save(h);}
 private Map<String,Object> attachmentUpload(RegulatoryQuery q,Map<String,Object>b,String actor){if(!b.containsKey("originalFileName")||!b.containsKey("checksum"))throw new InvalidRequestException("Attachment name and checksum are required");String name=safeName(text(b,"originalFileName"));long size=b.containsKey("fileSize")?Long.parseLong(text(b,"fileSize")):0L;if(size>25L*1024*1024)throw new FileSizeExceededException("Attachment exceeds 25 MB");QueryAttachment a=new QueryAttachment();a.setQueryId(q.getId());a.setOriginalFileName(name);a.setStorageReference("quarantine://"+UUID.randomUUID());a.setFileSize(size);a.setChecksum(text(b,"checksum"));a.setUploadedUserId(parseActor(actor));attachments.save(a);notify(q.getAssignedUserId(),q.getAssignedRole(),"ATTACHMENT_UPLOADED","A query attachment was uploaded and remains unverified");return Map.of("attachment",a,"verificationStatus","UNVERIFIED");}
 private Map<String,Object> dashboard(Long bank){List<RegulatoryQuery> q=queries.findAll().stream().filter(x->bank.equals(x.getBankId())).toList();return Map.of("total",q.size(),"open",q.stream().filter(x->"OPEN".equals(x.getStatus())).count(),"closed",q.stream().filter(x->"CLOSED".equals(x.getStatus())).count(),"escalated",q.stream().filter(x->"ESCALATED".equals(x.getStatus())).count(),"overdue",q.stream().filter(x->isOverdue(x)).count());}
 private Map<String,Object> overdue(Long bank){return Map.of("queries",queries.findAll().stream().filter(q->bank.equals(q.getBankId())).filter(this::isOverdue).toList());}
 private boolean isOverdue(RegulatoryQuery q){return q.getDueDate()!=null&&q.getDueDate().isBefore(LocalDate.now())&&!Set.of("CLOSED","REJECTED").contains(q.getStatus());}
 private Map<String,Object> metrics(Long bank){List<RegulatoryQuery> q=queries.findAll().stream().filter(x->bank.equals(x.getBankId())).toList();return Map.of("totalQueries",q.size(),"closedQueries",q.stream().filter(x->"CLOSED".equals(x.getStatus())).count(),"overdueQueries",q.stream().filter(this::isOverdue).count(),"averageResponseCount",responses.findAll().stream().mapToInt(r->1).count());}
 private Map<String,Object> bulkAssign(Map<String,Object>b,Long bank,String actor){Object ids=b.get("queryIds");if(!(ids instanceof List<?> list)||list.isEmpty())throw new InvalidRequestException("queryIds are required");List<Long> changed=new ArrayList<>();for(Object id:list){RegulatoryQuery q=query(id.toString(),bank);assign(q,b,actor,false);changed.add(q.getId());}return Map.of("assignedQueryIds",changed);}
 private Map<String,Object> search(Map<String,Object>b,Long bank){String term=text(b,"term").toLowerCase(Locale.ROOT);String status=text(b,"status");return Map.of("queries",queries.findAll().stream().filter(q->bank.equals(q.getBankId())).filter(q->status.isBlank()||status.equals(q.getStatus())).filter(q->term.isBlank()||q.getTitle().toLowerCase(Locale.ROOT).contains(term)||q.getDescription().toLowerCase(Locale.ROOT).contains(term)).toList());}
 private Map<String,Object> export(Map<String,Object>b,Long bank){String format=text(b,"format","CSV").toUpperCase();if(!Set.of("CSV").contains(format))throw new InvalidRequestException("Only locally supported CSV export is available");StringBuilder csv=new StringBuilder("id,title,status,priority,dueDate,assignedUserId\n");for(RegulatoryQuery q:queries.findAll()){if(bank.equals(q.getBankId()))csv.append(q.getId()).append(',').append(q.getTitle().replace(","," ")).append(',').append(q.getStatus()).append(',').append(q.getPriority()).append(',').append(q.getDueDate()).append(',').append(q.getAssignedUserId()).append('\n');}return Map.of("exportFormat","CSV","content",csv.toString(),"status","GENERATED");}
 private Map<String,Object> sendNotification(Map<String,Object>b,Long bank,String actor){if(!b.containsKey("recipientUserId")&&!b.containsKey("recipientRole"))throw new InvalidRequestException("Notification recipient is required");Notification n=notify(b.containsKey("recipientUserId")?parseActor(text(b,"recipientUserId")):null,text(b,"recipientRole"),text(b,"notificationType","GENERAL"),text(b,"message"));return Map.of("notification",n,"deliveryStatus","PERSISTED","externalDelivery","NOT_CONFIGURED");}
 private Map<String,Object> aging(Long bank){return Map.of("agingDefinition","Due date before today for non-closed/non-rejected queries","agingBuckets",Map.of("OVERDUE",queries.findAll().stream().filter(q->bank.equals(q.getBankId())).filter(this::isOverdue).count(),"CURRENT",queries.findAll().stream().filter(q->bank.equals(q.getBankId())).filter(q->!isOverdue(q)&&!"CLOSED".equals(q.getStatus())).count()));}
 private Notification notify(Long userId,String role,String type,String message){Notification n=new Notification();n.setRecipientUserId(userId);n.setRecipientRole(role);n.setNotificationType(type);n.setMessage(message);n.setRelatedEntity("QUERY");n.setStatus("UNREAD");return notifications.save(n);}
 private String text(Map<String,Object>b,String key){return text(b,key,"");}
 private String text(Map<String,Object>b,String key,String fallback){Object v=b.get(key);return v==null?fallback:String.valueOf(v);}
 private Long longValue(Map<String,Object>b,String key){try{return Long.valueOf(text(b,key));}catch(RuntimeException e){throw new InvalidRequestException(key+" must be a positive integer");}}
 private Long parseActor(String actor){try{return actor==null||actor.isBlank()?null:Long.valueOf(actor);}catch(NumberFormatException e){return null;}}
 private String safeName(String name){if(name==null)throw new InvalidRequestException("Attachment name is required");String n=Paths.get(name.replace("\\","/")).getFileName().toString();if(n.isBlank()||n.contains("..")||n.length()>255)throw new InvalidRequestException("Unsafe attachment name");return n;}
 /**
  * Sends due query reminders and records the reminder state for eligible assignments.
  */
 @Scheduled(fixedDelayString="${app.notification.reminder-delay-ms:86400000}")
 public void sendDueReminders() {
  Map<String, String> previousMdc = MDC.getCopyOfContextMap();
  String jobId = UUID.randomUUID().toString();
  MDC.put("traceId", jobId);
  MDC.put("jobId", jobId);
  MDC.put("employeeId", "SYSTEM");
  long startedAt = System.nanoTime();
  int processed = 0;
  log.debug("SCHEDULED_JOB_STARTED job=notification-reminders");
  try {
   LocalDate today = LocalDate.now();
   for (RegulatoryQuery query : queries.findAll()) {
    if (query.getDueDate() != null && query.getDueDate().isBefore(today)
            && !Set.of("CLOSED", "REJECTED").contains(query.getStatus())) {
     notify(query.getAssignedUserId(), query.getAssignedRole(), "QUERY_OVERDUE",
             "Query " + query.getId() + " is overdue");
     processed++;
    }
   }
   if (processed > 0) {
    log.info("SCHEDULED_JOB_COMPLETED job=notification-reminders processed={} durationMs={}",
            processed, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
   } else {
    log.debug("SCHEDULED_JOB_COMPLETED job=notification-reminders processed=0 durationMs={}",
            TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
   }
  } catch (RuntimeException exception) {
   log.error("SCHEDULED_JOB_FAILED job=notification-reminders processed={}", processed, exception);
   throw exception;
  } finally {
   restoreMdc(previousMdc);
  }
 }

 private static void restoreMdc(Map<String, String> previousMdc) {
  if (previousMdc == null) {
   MDC.clear();
  } else {
   MDC.setContextMap(previousMdc);
  }
 }
}
