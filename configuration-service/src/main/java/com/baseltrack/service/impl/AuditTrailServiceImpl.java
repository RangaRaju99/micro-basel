package com.baseltrack.service.impl;
import com.baseltrack.dto.request.*;import com.baseltrack.dto.response.*;import com.baseltrack.entity.AuditTrail;import com.baseltrack.exception.ResourceNotFoundException;import com.baseltrack.mapper.AuditTrailMapper;import com.baseltrack.repository.AuditTrailRepository;import com.baseltrack.service.AuditTrailService;
import org.springframework.data.domain.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;import java.util.*;
/**
 * Implements audit trail business operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service @Transactional public class AuditTrailServiceImpl implements AuditTrailService {
 private final AuditTrailRepository repo;private final AuditTrailMapper auditMapper;
 public AuditTrailServiceImpl(AuditTrailRepository repo,AuditTrailMapper auditMapper){this.repo=repo;this.auditMapper=auditMapper;}
 /**
  * Records an audit event and returns its persisted representation.
  *
  * @param r event module, action, entity, and before/after values
  * @param actor authenticated actor identifier
  * @param trace correlation identifier linking the event to its request
  * @return persisted audit event
  */
 @Override @PreAuthorize("hasAuthority('AUDIT_CREATE')") public AuditTrailResponse create(AuditTrailRequest r,Long actor,String trace){AuditTrail a=new AuditTrail();a.setEventId(UUID.randomUUID());a.setActorUserId(actor);a.setModule(r.moduleName());a.setAction(r.action());a.setEntityName(r.entityName());a.setEntityId(r.entityId());a.setOldValue(toJson(r.oldValue()));a.setNewValue(toJson(r.newValue()));a.setTraceId(trace);return auditMapper.toResponse(repo.save(a));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('AUDIT_READ')") public AuditTrailResponse get(Long id){return auditMapper.toResponse(repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Audit trail not found"))); }
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('AUDIT_READ')") public PageResponse<AuditTrailResponse> list(Long userId,String module,String action,Instant from,Instant to,int page,int size,String sortBy,String sortDirection){List<AuditTrail> all=repo.findAll(Sort.by("DESC".equalsIgnoreCase(sortDirection)?Sort.Order.desc("createdAt"):Sort.Order.asc("createdAt"))).stream().filter(a->userId==null||userId.equals(a.getActorUserId())).filter(a->module==null||module.equals(a.getModule())).filter(a->action==null||action.equals(a.getAction())).filter(a->from==null||!a.getCreatedAt().isBefore(from)).filter(a->to==null||!a.getCreatedAt().isAfter(to)).toList();return paginate(all,page,size);}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('AUDIT_READ')") public PageResponse<AuditTrailResponse> userActivity(Long userId,Instant from,Instant to,int page,int size){return paginate(repo.findAll().stream().filter(a->userId.equals(a.getActorUserId())).filter(a->from==null||!a.getCreatedAt().isBefore(from)).filter(a->to==null||!a.getCreatedAt().isAfter(to)).toList(),page,size);}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('AUDIT_READ')") public PageResponse<AuditTrailResponse> moduleActivity(Long moduleId,Instant from,Instant to,int page,int size){return paginate(repo.findAll().stream().filter(a->String.valueOf(moduleId).equals(a.getModule())).filter(a->from==null||!a.getCreatedAt().isBefore(from)).filter(a->to==null||!a.getCreatedAt().isAfter(to)).toList(),page,size);}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('AUDIT_READ')") public PageResponse<AuditTrailResponse> entityActivity(String entityName,String entityId,int page,int size){return paginate(repo.findAll().stream().filter(a->entityName.equals(a.getEntityName())).filter(a->entityId.equals(a.getEntityId())).toList(),page,size);}
 @Override @PreAuthorize("hasAuthority('AUDIT_EXPORT')") public ExportResponse export(AuditExportRequest r,String trace){List<AuditTrail> all=repo.findAll().stream().filter(a->r.fromDate()==null||!a.getCreatedAt().isBefore(r.fromDate())).filter(a->r.toDate()==null||!a.getCreatedAt().isAfter(r.toDate())).toList();String format=r.exportFormat();String ext="EXCEL".equals(format)?"xlsx":"CSV".equals(format)?"csv":"pdf";String name="audit-trails-"+System.currentTimeMillis()+"."+ext;return new ExportResponse(name,"application/octet-stream",all.size()*200L,"export://"+name,Instant.now());}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('AUDIT_READ')") public AuditDashboardResponse dashboard(Instant from,Instant to){List<AuditTrail> all=repo.findAll().stream().filter(a->from==null||!a.getCreatedAt().isBefore(from)).filter(a->to==null||!a.getCreatedAt().isAfter(to)).toList();Map<String,Long> users=new LinkedHashMap<>(),modules=new LinkedHashMap<>();all.forEach(a->{String u=String.valueOf(a.getActorUserId());String m=a.getModule();users.put(u,users.getOrDefault(u,0L)+1);modules.put(m,modules.getOrDefault(m,0L)+1);});List<AuditDashboardResponse.UserActivitySummary> userSummaries=users.entrySet().stream().map(e->new AuditDashboardResponse.UserActivitySummary(e.getKey(),e.getValue())).toList();List<AuditDashboardResponse.ModuleActivitySummary> moduleSummaries=modules.entrySet().stream().map(e->new AuditDashboardResponse.ModuleActivitySummary(e.getKey(),e.getValue())).toList();return new AuditDashboardResponse(all.size(),userSummaries,moduleSummaries,auditMapper.toResponses(all.stream().limit(20).toList()));}
 private PageResponse<AuditTrailResponse> paginate(List<AuditTrail> all,int page,int size){int from=Math.min(page*size,all.size()),to=Math.min(from+size,all.size());List<AuditTrailResponse> content=auditMapper.toResponses(all.subList(from,to));int pages=(int)Math.ceil(all.size()/(double)size);return new PageResponse<>(content,page,size,all.size(),pages,page==0,page>=pages-1);}
 private String toJson(Map<String,Object> v){if(v==null||v.isEmpty())return null;return v.toString();}
}
