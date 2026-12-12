package com.baseltrack.dto.response;
import java.time.Instant;
public record ModuleResponse(Long moduleId,String moduleCode,String moduleName,String moduleDescription,String status,Instant createdAt) {}
