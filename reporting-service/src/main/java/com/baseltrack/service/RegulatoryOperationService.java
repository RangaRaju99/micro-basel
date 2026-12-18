package com.baseltrack.service;
import com.baseltrack.dto.request.RegulatoryCommandRequest;
import com.baseltrack.response.ApiResponse;
import java.util.Map;
/**
 * Defines or coordinates regulatory operation business operations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface RegulatoryOperationService {
 ApiResponse<?> execute(String method,String path,Map<String,String> pathVariables,Map<String,String> query,RegulatoryCommandRequest request,String user,String correlationId);
}
