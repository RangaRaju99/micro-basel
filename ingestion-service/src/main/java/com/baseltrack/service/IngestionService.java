package com.baseltrack.service;
import com.baseltrack.dto.request.*;
import com.baseltrack.dto.response.*;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import java.time.*;
import java.util.*;
/**
 * Defines or coordinates ingestion business operations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface IngestionService {
 SourceSystemResponse createSource(SourceSystemRequest r,List<Long> banks,String trace);
 SourceSystemResponse updateSource(Long id,SourceSystemUpdateRequest r,List<Long> banks,String trace);
 SourceSystemResponse getSource(Long id,List<Long> banks);
 PageResponse<SourceSystemResponse> listSources(String status,String sourceType,int page,int size,String sortBy,String sortDirection);
 void deleteSource(Long id,List<Long> banks,String trace);
 List<DataFeedResponse> mappedFeeds(Long sourceId,List<Long> banks);
 DataFeedResponse createFeed(DataFeedRequest r,List<Long> banks,String trace);
 DataFeedResponse updateFeed(Long id,DataFeedUpdateRequest r,List<Long> banks,String trace);
 DataFeedResponse getFeed(Long id,List<Long> banks);
 PageResponse<DataFeedResponse> listFeeds(Long sourceId,String status,int page,int size,String sortBy,String sortDirection);
 void deleteFeed(Long id,List<Long> banks,String trace);
 IngestionScheduleResponse createSchedule(IngestionScheduleRequest r,List<Long> banks,String trace);
 IngestionScheduleResponse updateSchedule(Long id,IngestionScheduleUpdateRequest r,List<Long> banks,String trace);
 IngestionScheduleResponse getSchedule(Long id,List<Long> banks);
 PageResponse<IngestionScheduleResponse> listSchedules(Long feedId,String status,int page,int size,String sortBy,String sortDirection,List<Long> banks);
 ScheduleRunResponse executeSchedule(Long id,String remarks,List<Long> banks,String trace);
 IngestionScheduleResponse pauseSchedule(Long id,List<Long> banks,String trace);
 IngestionScheduleResponse resumeSchedule(Long id,List<Long> banks,String trace);
 SubmissionResponse upload(SubmissionUploadRequest r,MultipartFile file,List<Long> banks,String trace);
 SubmissionResponse validateSubmission(Long id,ValidateSubmissionRequest r,List<Long> banks,String trace);
 SubmissionResponse getSubmission(Long id,List<Long> banks);
 PageResponse<SubmissionResponse> listSubmissions(Long sourceId,Long feedId,String status,LocalDate period,int page,int size,String sortBy,String sortDirection,List<Long> banks);
 void deleteSubmission(Long id,List<Long> banks,String trace);
 SubmissionResponse reprocess(Long id,String reason,List<Long> banks,String trace);
 SubmissionResponse submitDq(Long id,String remarks,List<Long> banks,String trace);
 ScheduleRunResponse getRun(Long id,List<Long> banks);
 PageResponse<ScheduleRunResponse> listRuns(Long scheduleId,String status,Instant from,Instant to,int page,int size,String sortBy,String sortDirection,List<Long> banks);
 FeedDashboardResponse feedDashboard(LocalDate period,List<Long> banks);
 SubmissionDashboardResponse submissionDashboard(LocalDate period,Long feedId,List<Long> banks);
 Resource downloadSubmission(Long id,List<Long> banks);
 PageResponse<SubmissionErrorResponse> submissionErrors(Long id,int page,int size,List<Long> banks);
 BulkUploadResponse bulkUpload(BulkUploadRequest r,List<MultipartFile> files,List<Long> banks,String trace);
 IngestionStatisticsResponse ingestionStatistics(Instant from,Instant to,List<Long> banks);
 SubmissionResponse retry(Long id,String reason,List<Long> banks,String trace);
 SubmissionResponse archive(Long id,String remarks,List<Long> banks,String trace);
}
