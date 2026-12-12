package com.baseltrack.service;
import com.baseltrack.dto.request.CreateReportRequest;
import com.baseltrack.dto.response.ReportResponse;
import java.util.List;
import java.util.Map;
public interface ReportService{
 ReportResponse create(CreateReportRequest r);
 ReportResponse get(Long id);
 List<ReportResponse> list();
 Map<String,Object> execute(String method,String path,Map<String,String> variables,Map<String,Object> body,List<Long> bankIds,String actorUserId,String traceId);
}
