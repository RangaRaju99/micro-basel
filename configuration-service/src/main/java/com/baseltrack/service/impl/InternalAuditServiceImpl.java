package com.baseltrack.service.impl;
import com.baseltrack.dto.request.AuditTrailRequest;import com.baseltrack.dto.response.AuditTrailResponse;import com.baseltrack.entity.AuditTrail;import com.baseltrack.mapper.AuditTrailMapper;import com.baseltrack.repository.AuditTrailRepository;import com.baseltrack.service.InternalAuditService;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
/**
 * Implements internal audit business operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service @Transactional public class InternalAuditServiceImpl implements InternalAuditService {
 private final AuditTrailRepository repo;private final AuditTrailMapper auditMapper;
 public InternalAuditServiceImpl(AuditTrailRepository repo,AuditTrailMapper auditMapper){this.repo=repo;this.auditMapper=auditMapper;}
 @Override public AuditTrailResponse accept(String eventId,AuditTrailRequest r,String source,Long actor,String trace){UUID id;try{id=UUID.fromString(eventId);}catch(RuntimeException e){throw new IllegalArgumentException("Invalid event ID");}return repo.findByEventId(id).map(auditMapper::toResponse).orElseGet(()->{AuditTrail a=new AuditTrail();a.setEventId(id);a.setActorUserId(actor);a.setModule(r.moduleName());a.setAction(r.action());a.setEntityName(r.entityName());a.setEntityId(r.entityId());a.setOldValue(r.oldValue()==null?null:r.oldValue().toString());a.setNewValue(r.newValue()==null?null:r.newValue().toString());a.setTraceId(trace);return auditMapper.toResponse(repo.save(a));});}
}
