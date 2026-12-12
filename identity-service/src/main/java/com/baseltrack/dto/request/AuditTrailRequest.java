package com.baseltrack.dto.request;
import java.util.Map;
public record AuditTrailRequest(String moduleName,String action,String entityName,String entityId,
 Map<String,Object> oldValue,Map<String,Object> newValue){}
