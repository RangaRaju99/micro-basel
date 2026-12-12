package com.baseltrack.dto.response;
import java.util.Map;
public record ConfigurationDashboardResponse(long totalConfigurations,long activeConfigurations,
 Map<String,Long> moduleWiseConfigurations) {}
