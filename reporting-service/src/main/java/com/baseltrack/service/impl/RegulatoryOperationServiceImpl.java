package com.baseltrack.service.impl;
import com.baseltrack.dto.request.RegulatoryCommandRequest;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.entity.RegulatoryRecord;
import com.baseltrack.repository.RegulatoryRecordRepository;
import com.baseltrack.service.RegulatoryOperationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.baseltrack.util.QueryParameterValidator;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;
/**
 * Implements regulatory operation business operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
@Slf4j
public class RegulatoryOperationServiceImpl implements RegulatoryOperationService {
 private final RegulatoryRecordRepository repository; private final ObjectMapper mapper;
 public RegulatoryOperationServiceImpl(RegulatoryRecordRepository repository,ObjectMapper mapper){this.repository=repository;this.mapper=mapper;}
 @Override @Transactional
 public ApiResponse<?> execute(String method,String path,Map<String,String> vars,Map<String,String> query,RegulatoryCommandRequest request,String user,String correlationId){
   QueryParameterValidator.validate(query);
   String resource=path.replaceFirst("^/api/","").split("/")[0];
   log.debug("OPERATION_STARTED method={} resource={}",method,resource);
   if("GET".equals(method)){
     if(!vars.isEmpty() && vars.values().stream().findFirst().orElse("").matches("\\d+")){
       Long id=Long.valueOf(vars.values().iterator().next());
       return ApiResponse.ok("Resource retrieved",correlationId,repository.findById(id).orElseThrow(()->new NoSuchElementException("Resource not found: "+id)));
     }
     return ApiResponse.ok("Resources retrieved",correlationId,repository.findByResourceTypeOrderByCreatedAtDesc(resource));
   }
   if("DELETE".equals(method)){
     Long id=vars.values().stream().filter(v->v.matches("\\d+")).map(Long::valueOf).findFirst().orElseThrow(()->new IllegalArgumentException("Numeric resource id is required"));
     if(!repository.existsById(id)) throw new NoSuchElementException("Resource not found: "+id); repository.deleteById(id);
     return ApiResponse.ok("Resource deleted",correlationId,Map.of("id",id));
   }
   RegulatoryRecord record=new RegulatoryRecord(); record.setResourceType(resource); record.setOperation(method+" "+path); record.setStatus("COMPLETED");
   try{record.setPayload(mapper.writeValueAsString(request==null?Map.of():request));}catch(Exception e){throw new IllegalArgumentException("Request payload could not be processed");}
   RegulatoryRecord saved=repository.save(record);
   log.debug("OPERATION_COMPLETED method={} path={} resourceId={}",method,path,saved.getId());
   return ApiResponse.ok("Operation completed",correlationId,Map.of("id",saved.getId(),"status",saved.getStatus(),"operation",saved.getOperation()));
 }
}
