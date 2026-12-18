package com.baseltrack.dto.request;
import java.util.Map;
/**
 * Models audit trail data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record AuditTrailRequest(String moduleName,String action,String entityName,String entityId,
 Map<String,Object> oldValue,Map<String,Object> newValue){}
