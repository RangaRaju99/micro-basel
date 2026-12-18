package com.baseltrack.service;
import com.baseltrack.dto.request.*; import com.baseltrack.dto.response.*;
/**
 * Defines or coordinates configuration business operations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface ConfigurationService {
 ConfigurationResponse create(SystemConfigurationRequest request,String traceId);
 ConfigurationResponse update(Long configId,SystemConfigurationUpdateRequest request,String traceId);
 ConfigurationResponse get(Long configId);
 PageResponse<ConfigurationResponse> list(Long moduleId,String status,int page,int size,String sortBy,String sortDirection);
 ConfigurationResponse getByKey(String configKey);
 void delete(Long configId,String traceId);
 ConfigurationDashboardResponse dashboard(Long moduleId);
 java.util.List<ConfigurationHistoryResponse> history(Long configId);
 HealthCheckResponse healthCheck();
 LookupResponse lookups(String lookupType,String moduleCode);
 ExportResponse exportCodeMasters(String codeType,String status);
}
