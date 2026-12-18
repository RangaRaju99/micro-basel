package com.baseltrack.service.impl;
import com.baseltrack.entity.AuditOutbox;
import com.baseltrack.repository.AuditOutboxRepository;
import com.baseltrack.service.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/**
 * Implements audit business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class AuditServiceImpl implements AuditService {
 private final AuditOutboxRepository repository;
 public AuditServiceImpl(AuditOutboxRepository repository){this.repository=repository;}
 @Override @Transactional public void record(Long actor,String action,String entity,String entityId,String traceId){repository.save(new AuditOutbox(actor,action,entity,entityId,traceId));}
}
