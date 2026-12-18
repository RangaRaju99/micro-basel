package com.baseltrack.service;
import com.baseltrack.dto.request.CreateReportRequest;
import com.baseltrack.dto.response.ReportResponse;
import java.util.List;
import java.util.Map;
/**
 * Defines or coordinates report business operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface ReportService{
 ReportResponse create(CreateReportRequest r);
 ReportResponse get(Long id);
 List<ReportResponse> list();
 Map<String,Object> execute(String method,String path,Map<String,String> variables,Map<String,Object> body,List<Long> bankIds,String actorUserId,String traceId);
}
