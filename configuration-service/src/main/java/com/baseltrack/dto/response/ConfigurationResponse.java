package com.baseltrack.dto.response;
import java.time.Instant;
public record ConfigurationResponse(Long configId,String configKey,String configValue,Long moduleId,
 String description,String status,Instant createdAt,Instant updatedAt,long version) {}
