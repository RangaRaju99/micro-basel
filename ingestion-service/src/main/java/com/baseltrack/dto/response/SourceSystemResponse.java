package com.baseltrack.dto.response;
import java.time.Instant;
public record SourceSystemResponse(Long id,String code,String name,String sourceType,String description,String status,Instant createdAt){}
