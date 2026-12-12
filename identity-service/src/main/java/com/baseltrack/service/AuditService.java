package com.baseltrack.service;
public interface AuditService {void record(Long actor,String action,String entity,String entityId,String traceId);}
