package com.baseltrack.dto.response;
import java.util.List;
public record HealthCheckResponse(String configurationHealthStatus,List<String> missingConfigurations,
 List<String> invalidConfigurations) {}
