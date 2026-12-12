package com.baseltrack.service;
import com.baseltrack.dto.request.RegulatoryCommandRequest;
import com.baseltrack.response.ApiResponse;
import java.util.Map;
public interface RegulatoryOperationService {
 ApiResponse<?> execute(String method,String path,Map<String,String> pathVariables,Map<String,String> query,RegulatoryCommandRequest request,String user,String correlationId);
}
