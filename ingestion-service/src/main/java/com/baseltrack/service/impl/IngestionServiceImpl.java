package com.baseltrack.service.impl;
import com.baseltrack.dto.request.*;import com.baseltrack.dto.response.*;import com.baseltrack.entity.*;import com.baseltrack.enums.FileFormat;import com.baseltrack.exception.*;import com.baseltrack.mapper.*;import com.baseltrack.repository.*;import com.baseltrack.service.IngestionService;
import org.springframework.beans.factory.annotation.Value;import org.springframework.core.io.*;import org.springframework.data.domain.*;import org.springframework.data.jpa.domain.Specification;import org.springframework.scheduling.annotation.Scheduled;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import java.io.*;import java.nio.file.*;import java.security.*;import java.time.*;import java.util.*;
import java.util.concurrent.TimeUnit;
/**
 * Implements ingestion business operations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service @Transactional @Slf4j
public class IngestionServiceImpl implements IngestionService {
 private final SourceSystemRepository sources;private final DataFeedRepository feeds;private final IngestionScheduleRepository schedules;
 private final IngestionScheduleRunRepository runs;private final DataSubmissionRepository submissions;private final SubmissionErrorRepository errors;
 private final SourceSystemMapper sourceSystemMapper;private final DataFeedMapper dataFeedMapper;private final IngestionScheduleMapper scheduleMapper;
 private final ScheduleRunMapper scheduleRunMapper;private final DataSubmissionMapper submissionMapper;private final SubmissionErrorMapper submissionErrorMapper;
 private final Path storageRoot;
 public IngestionServiceImpl(SourceSystemRepository s,DataFeedRepository f,IngestionScheduleRepository sc,IngestionScheduleRunRepository r,DataSubmissionRepository d,SubmissionErrorRepository e,SourceSystemMapper sourceSystemMapper,DataFeedMapper dataFeedMapper,IngestionScheduleMapper scheduleMapper,ScheduleRunMapper scheduleRunMapper,DataSubmissionMapper submissionMapper,SubmissionErrorMapper submissionErrorMapper,@Value("${app.ingestion.storage-root:${java.io.tmpdir}/baseltrack-ingestion}")String root)throws IOException{sources=s;feeds=f;schedules=sc;runs=r;submissions=d;errors=e;this.sourceSystemMapper=sourceSystemMapper;this.dataFeedMapper=dataFeedMapper;this.scheduleMapper=scheduleMapper;this.scheduleRunMapper=scheduleRunMapper;this.submissionMapper=submissionMapper;this.submissionErrorMapper=submissionErrorMapper;storageRoot=Paths.get(root).toAbsolutePath().normalize();Files.createDirectories(storageRoot);}
 @Override @PreAuthorize("hasAuthority('SOURCE_SYSTEM_CREATE')") public SourceSystemResponse createSource(SourceSystemRequest q,List<Long>b,String t){if(sources.findByCode(q.sourceSystemCode()).isPresent())throw new DuplicateResourceException("Source system code already exists");return mapSource(sources.save(sourceSystemMapper.toEntity(q)));}
 @Override @PreAuthorize("hasAuthority('SOURCE_SYSTEM_UPDATE')") public SourceSystemResponse updateSource(Long id,SourceSystemUpdateRequest q,List<Long>b,String t){SourceSystem s=source(id);sourceSystemMapper.update(q,s);return mapSource(sources.save(s));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('SOURCE_SYSTEM_READ')") public SourceSystemResponse getSource(Long id,List<Long>b){return mapSource(source(id));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('SOURCE_SYSTEM_READ')") public PageResponse<SourceSystemResponse> listSources(String status,String sourceType,int page,int size,String sortBy,String sortDirection){Specification<SourceSystem> spec=(r,q,cb)->cb.conjunction();if(status!=null)spec=spec.and((r,q,cb)->cb.equal(r.get("status"),status));Sort sort=sort(sortBy,sortDirection,"code");Page<SourceSystem> p=sources.findAll(spec,PageRequest.of(page,size,sort));return page(p,p.getContent().stream().map(this::mapSource).toList(),page,size);}
 @Override @PreAuthorize("hasAuthority('SOURCE_SYSTEM_DELETE')") public void deleteSource(Long id,List<Long>b,String t){SourceSystem s=source(id);if(!feeds.findBySourceSystemId(id).isEmpty())throw new InvalidStateException("Source system is in use by feeds");sources.delete(s);}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('DATA_FEED_READ')") public List<DataFeedResponse> mappedFeeds(Long id,List<Long>b){source(id);return feeds.findBySourceSystemId(id).stream().map(this::mapFeed).toList();}
 @Override @PreAuthorize("hasAuthority('DATA_FEED_CREATE')") public DataFeedResponse createFeed(DataFeedRequest q,List<Long>b,String t){if(feeds.findByCode(q.feedCode()).isPresent())throw new DuplicateResourceException("Feed code already exists");SourceSystem s=source(q.sourceSystemId());if(!"ACTIVE".equals(s.getStatus()))throw new InvalidStateException("Source system is inactive");if(q.fileFormat()!=null)parseFileFormat(q.fileFormat());DataFeed f=dataFeedMapper.toEntity(q);f.setFormat(q.fileFormat()==null?null:q.fileFormat().toUpperCase(Locale.ROOT));return mapFeed(feeds.save(f));}
 @Override @PreAuthorize("hasAuthority('DATA_FEED_UPDATE')") public DataFeedResponse updateFeed(Long id,DataFeedUpdateRequest q,List<Long>b,String t){DataFeed f=feed(id);dataFeedMapper.update(q,f);if(q.fileFormat()!=null)f.setFormat(q.fileFormat().toUpperCase(Locale.ROOT));return mapFeed(feeds.save(f));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('DATA_FEED_READ')") public DataFeedResponse getFeed(Long id,List<Long>b){return mapFeed(feed(id));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('DATA_FEED_READ')") public PageResponse<DataFeedResponse> listFeeds(Long sourceId,String status,int page,int size,String sortBy,String sortDirection){Specification<DataFeed> spec=(r,q,cb)->cb.conjunction();if(sourceId!=null)spec=spec.and((r,q,cb)->cb.equal(r.get("sourceSystemId"),sourceId));if(status!=null)spec=spec.and((r,q,cb)->cb.equal(r.get("status"),status));Page<DataFeed> p=feeds.findAll(spec,PageRequest.of(page,size,sort(sortBy,sortDirection,"code")));return page(p,p.getContent().stream().map(this::mapFeed).toList(),page,size);}
 @Override @PreAuthorize("hasAuthority('DATA_FEED_DELETE')") public void deleteFeed(Long id,List<Long>b,String t){DataFeed f=feed(id);if(!submissions.findAll().stream().filter(s->s.getDataFeedId().equals(id)).toList().isEmpty()||!schedules.findAll().stream().filter(s->s.getDataFeedId().equals(id)).toList().isEmpty())throw new InvalidStateException("Feed is in use");feeds.delete(f);}
 @Override @PreAuthorize("hasAuthority('INGESTION_SCHEDULE_CREATE')") public IngestionScheduleResponse createSchedule(IngestionScheduleRequest q,List<Long>b,String t){DataFeed f=feed(q.feedId());if(!"ACTIVE".equals(f.getStatus()))throw new InvalidStateException("Feed is inactive");IngestionSchedule s=new IngestionSchedule();s.setDataFeedId(q.feedId());s.setCronExpression(frequencyCron(q.frequency(),q.executionTime()));s.setStatus(q.status());s.setNextRunAt(nextRun(q.frequency(),q.executionTime()));return mapSchedule(schedules.save(s));}
 @Override @PreAuthorize("hasAuthority('INGESTION_SCHEDULE_UPDATE')") public IngestionScheduleResponse updateSchedule(Long id,IngestionScheduleUpdateRequest q,List<Long>b,String t){IngestionSchedule s=schedule(id);if("ACTIVE".equals(s.getStatus())&&"PAUSED".equals(q.status()))throw new InvalidStateException("Use pause operation");s.setCronExpression(frequencyCron(q.frequency(),q.executionTime()));s.setStatus(q.status());s.setNextRunAt(nextRun(q.frequency(),q.executionTime()));return mapSchedule(schedules.save(s));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('INGESTION_SCHEDULE_READ')") public IngestionScheduleResponse getSchedule(Long id,List<Long>b){return mapSchedule(schedule(id));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('INGESTION_SCHEDULE_READ')") public PageResponse<IngestionScheduleResponse> listSchedules(Long feedId,String status,int page,int size,String sortBy,String sortDirection,List<Long>b){Specification<IngestionSchedule> spec=(r,q,cb)->cb.conjunction();if(feedId!=null)spec=spec.and((r,q,cb)->cb.equal(r.get("dataFeedId"),feedId));if(status!=null)spec=spec.and((r,q,cb)->cb.equal(r.get("status"),status));Page<IngestionSchedule> p=schedules.findAll(spec,PageRequest.of(page,size,sort(sortBy,sortDirection,"id")));return page(p,p.getContent().stream().map(this::mapSchedule).toList(),page,size);}
 @Override @PreAuthorize("hasAuthority('SCHEDULE_EXECUTE')") public ScheduleRunResponse executeSchedule(Long id,String remarks,List<Long>b,String t){IngestionSchedule s=schedule(id);if(!"ACTIVE".equals(s.getStatus()))throw new InvalidStateException("Schedule is not active");DataFeed f=feed(s.getDataFeedId());SourceSystem ss=source(f.getSourceSystemId());if(!"ACTIVE".equals(ss.getStatus()))throw new InvalidStateException("Source system is inactive");IngestionScheduleRun run=new IngestionScheduleRun();run.setScheduleId(s.getId());run.setStatus("BLOCKED");run.setSummary(remarks);run.setFailureDetails("EXTERNAL_SOURCE_CONNECTOR_UNAVAILABLE");run.setEndedAt(Instant.now());run=runs.save(run);s.setLastRunAt(Instant.now());schedules.save(s);return mapRun(run);}
 /**
  * Runs due active schedules, records each outcome, and advances the next-run time.
  * A failed individual schedule is recorded without preventing other due schedules
  * from being processed.
  */
 @Scheduled(fixedDelayString="${app.ingestion.schedule-delay-ms:60000}")
 public void executeDueSchedules() {
  Map<String, String> previousMdc = MDC.getCopyOfContextMap();
  String jobId = UUID.randomUUID().toString();
  MDC.put("traceId", jobId);
  MDC.put("jobId", jobId);
  MDC.put("employeeId", "SYSTEM");
  long startedAt = System.nanoTime();
  int processed = 0;
  int succeeded = 0;
  int failed = 0;
  log.debug("SCHEDULED_JOB_STARTED job=ingestion-schedules");
  try {
   Instant now = Instant.now();
   for (IngestionSchedule schedule : schedules.findByStatus("ACTIVE")) {
    if (schedule.getNextRunAt() != null && !schedule.getNextRunAt().isAfter(now)) {
     processed++;
     try {
      executeSchedule(schedule.getId(), "Automatic scheduled execution", List.of(), "SYSTEM");
      succeeded++;
     } catch (RuntimeException exception) {
      failed++;
      IngestionScheduleRun run = new IngestionScheduleRun();
      run.setScheduleId(schedule.getId());
      run.setStatus("FAILED");
      run.setSummary("Automatic scheduled execution");
      run.setFailureDetails(safeFailure(exception));
      run.setEndedAt(now);
      runs.save(run);
      log.warn("SCHEDULED_OPERATION_FAILED job=ingestion-schedules scheduleId={} errorType={}",
              schedule.getId(), exception.getClass().getSimpleName());
     }
     schedule.setNextRunAt(nextRunFromCron(schedule.getCronExpression()));
     schedules.save(schedule);
    }
   }
   if (processed > 0) {
    log.info("SCHEDULED_JOB_COMPLETED job=ingestion-schedules processed={} succeeded={} failed={} durationMs={}",
            processed, succeeded, failed, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
   } else {
    log.debug("SCHEDULED_JOB_COMPLETED job=ingestion-schedules processed=0 durationMs={}",
            TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
   }
  } catch (RuntimeException exception) {
   log.error("SCHEDULED_JOB_FAILED job=ingestion-schedules processed={} succeeded={} failed={}",
           processed, succeeded, failed, exception);
   throw exception;
  } finally {
   restoreMdc(previousMdc);
  }
 }

 private static void restoreMdc(Map<String, String> previousMdc) {
  if (previousMdc == null) {
   MDC.clear();
  } else {
   MDC.setContextMap(previousMdc);
  }
 }
 @Override @PreAuthorize("hasAuthority('SCHEDULE_PAUSE')") public IngestionScheduleResponse pauseSchedule(Long id,List<Long>b,String t){IngestionSchedule s=schedule(id);if("PAUSED".equals(s.getStatus()))throw new InvalidStateException("Schedule is already paused");s.setStatus("PAUSED");return mapSchedule(schedules.save(s));}
 @Override @PreAuthorize("hasAuthority('SCHEDULE_RESUME')") public IngestionScheduleResponse resumeSchedule(Long id,List<Long>b,String t){IngestionSchedule s=schedule(id);if("ACTIVE".equals(s.getStatus()))throw new InvalidStateException("Schedule is already active");s.setStatus("ACTIVE");s.setNextRunAt(Instant.now().plus(Duration.ofHours(1)));return mapSchedule(schedules.save(s));}
 @Override
 @PreAuthorize("hasAuthority('DATA_SUBMISSION_CREATE')")
 public SubmissionResponse upload(SubmissionUploadRequest q, MultipartFile file, List<Long> b, String t) {
  Long bank = bank(b);
  if (q.sourceSystemId() == null || q.feedId() == null || q.reportingPeriod() == null) {
   throw new InvalidRequestException("Source, feed and reporting period are required");
  }
  SourceSystem sourceSystem = source(q.sourceSystemId());
  if (!"ACTIVE".equals(sourceSystem.getStatus())) {
   throw new InvalidStateException("Source system is inactive");
  }
  DataFeed feed = feed(q.feedId());
  if (!feed.getSourceSystemId().equals(q.sourceSystemId()) || !"ACTIVE".equals(feed.getStatus())) {
   throw new InvalidStateException("Feed is not available for source");
  }
  validateFile(file, feed.getFormat());
  try {
   String checksum = sha256(file.getBytes());
   String safeName = UUID.randomUUID() + extension(file.getOriginalFilename());
   Path target = storageRoot.resolve(safeName);
   Files.write(target, file.getBytes(), StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
   DataSubmission submission = new DataSubmission();
   submission.setBankId(bank);
   submission.setDataFeedId(feed.getId());
   submission.setReportingPeriod(q.reportingPeriod());
   submission.setOriginalFileName(safeOriginalName(file.getOriginalFilename()));
   submission.setStorageReference(safeName);
   submission.setFileSize(file.getSize());
   submission.setContentType(file.getContentType());
   submission.setChecksum(checksum);
   submission.setMalwareScanStatus("UNVERIFIED");
   submission.setSubmissionStatus("RECEIVED");
   submission.setProcessingStatus("PENDING");
   submission.setValidationStatus("PENDING");
   submission = submissions.save(submission);
   log.info("INGESTION_SUBMISSION_RECEIVED submissionId={} bankId={} feedId={} sizeBytes={}",
           submission.getId(), bank, feed.getId(), submission.getFileSize());
   return mapSubmission(submission);
  } catch (IOException e) {
   throw new FileValidationException("Unable to store uploaded file");
  }
 }
 @Override
 @PreAuthorize("hasAuthority('SUBMISSION_VALIDATE')")
 public SubmissionResponse validateSubmission(Long id, ValidateSubmissionRequest q, List<Long> b, String t) {
  DataSubmission submission = submission(id, b);
  if (!"CLEAN".equals(submission.getMalwareScanStatus())) {
   throw new InvalidStateException("Malware scan must be CLEAN before validation");
  }
  DataFeed feed = feed(submission.getDataFeedId());
  Path file = resolveStored(submission);
  if (!Files.isRegularFile(file)) {
   throw new InvalidStateException("Original file is unavailable");
  }
  int count;
  try {
   if ("CSV".equalsIgnoreCase(feed.getFormat())) {
    count = validateCsv(file, submission);
   } else {
    throw new InvalidRequestException("Approved structural parser is unavailable for " + feed.getFormat());
   }
  } catch (IOException e) {
   throw new FileValidationException("Unable to read uploaded file");
  }
  submission.setRecordCount(count);
  submission.setValidationStatus(count >= 0 ? "VALID" : "INVALID");
  submission.setProcessingStatus(count >= 0 ? "STRUCTURALLY_VALID" : "VALIDATION_FAILED");
  submission.setSubmissionStatus(count >= 0 ? "STRUCTURALLY_VALID" : "VALIDATION_FAILED");
  submission = submissions.save(submission);
  log.info("INGESTION_VALIDATION_COMPLETED submissionId={} status={} records={}",
          submission.getId(), submission.getValidationStatus(), count);
  return mapSubmission(submission);
 }
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('DATA_SUBMISSION_READ')") public SubmissionResponse getSubmission(Long id,List<Long>b){return mapSubmission(submission(id,b));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('DATA_SUBMISSION_READ')") public PageResponse<SubmissionResponse> listSubmissions(Long sourceId,Long feedId,String status,LocalDate period,int page,int size,String sortBy,String sortDirection,List<Long>b){Set<Long> banks=bankSet(b);Specification<DataSubmission> spec=(r,q,cb)->r.get("bankId").in(banks);if(feedId!=null)spec=spec.and((r,q,cb)->cb.equal(r.get("dataFeedId"),feedId));if(status!=null)spec=spec.and((r,q,cb)->cb.equal(r.get("submissionStatus"),status));if(period!=null)spec=spec.and((r,q,cb)->cb.equal(r.get("reportingPeriod"),period));if(sourceId!=null){List<Long> feedIds=feeds.findBySourceSystemId(sourceId).stream().map(DataFeed::getId).toList();spec=spec.and((r,q,cb)->r.get("dataFeedId").in(feedIds));}Page<DataSubmission> p=submissions.findAll(spec,PageRequest.of(page,size,sort(sortBy,sortDirection,"id")));return page(p,p.getContent().stream().map(this::mapSubmission).toList(),page,size);}
 @Override @PreAuthorize("hasAuthority('DATA_SUBMISSION_DELETE')") public void deleteSubmission(Long id,List<Long>b,String t){DataSubmission d=submission(id,b);if("PROCESSING".equals(d.getProcessingStatus())||"DQ_PENDING".equals(d.getSubmissionStatus()))throw new InvalidStateException("Submission cannot be deleted in its current state");submissions.delete(d);}
 @Override @PreAuthorize("hasAuthority('SUBMISSION_REPROCESS')") public SubmissionResponse reprocess(Long id,String reason,List<Long>b,String t){if(reason==null||reason.isBlank())throw new InvalidRequestException("Reprocess reason is required");DataSubmission d=submission(id,b);if("ARCHIVED".equals(d.getSubmissionStatus())||"PROCESSING".equals(d.getProcessingStatus()))throw new InvalidStateException("Submission is not eligible for reprocessing");if(!Files.isRegularFile(resolveStored(d)))throw new InvalidStateException("Original file is unavailable");d.setRetryCount(d.getRetryCount()+1);d.setProcessingStatus("REPROCESSING");d=submissions.save(d);SubmissionError e=new SubmissionError();e.setSubmissionId(id);e.setErrorCode("REPROCESS_ATTEMPT");e.setMessage(reason);errors.save(e);d.setProcessingStatus("PENDING");return mapSubmission(submissions.save(d));}
 @Override @PreAuthorize("hasAuthority('SUBMISSION_SUBMIT')") public SubmissionResponse submitDq(Long id,String remarks,List<Long>b,String t){DataSubmission d=submission(id,b);if(!"VALID".equals(d.getValidationStatus())||!"UNVERIFIED".equals(d.getMalwareScanStatus())&&!"CLEAN".equals(d.getMalwareScanStatus()))throw new InvalidStateException("Submission is not eligible for DQ handoff");d.setSubmissionStatus("DQ_PENDING");d.setProcessingStatus("AWAITING_DQ");d=submissions.save(d);log.info("INGESTION_DQ_HANDOFF_QUEUED submissionId={} status={}",d.getId(),d.getSubmissionStatus());return mapSubmission(d);}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('INGESTION_SCHEDULE_READ')") public ScheduleRunResponse getRun(Long id,List<Long>b){IngestionScheduleRun r=runs.findById(id).orElseThrow(()->new ResourceNotFoundException("Schedule run not found"));IngestionSchedule s=schedule(r.getScheduleId());DataFeed f=feed(s.getDataFeedId());if(!sourceInBanks(f,b))throw new BankAccessDeniedException("Schedule run is outside authorized bank scope");return mapRun(r);}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('INGESTION_SCHEDULE_READ')") public PageResponse<ScheduleRunResponse> listRuns(Long scheduleId,String status,Instant from,Instant to,int page,int size,String sortBy,String sortDirection,List<Long>b){List<IngestionScheduleRun> all=runs.findAll(sort(sortBy,sortDirection,"id")).stream().filter(r->scheduleId==null||scheduleId.equals(r.getScheduleId())).filter(r->status==null||status.equals(r.getStatus())).filter(r->from==null||!r.getStartedAt().isBefore(from)).filter(r->to==null||!r.getStartedAt().isAfter(to)).filter(r->{IngestionSchedule s=schedule(r.getScheduleId());DataFeed f=feed(s.getDataFeedId());return sourceInBanks(f,b);}).toList();return manualPage(all.stream().map(this::mapRun).toList(),page,size);}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('DATA_FEED_READ')") public FeedDashboardResponse feedDashboard(LocalDate period,List<Long>b){Set<Long> banks=bankSet(b);List<DataSubmission> ds=submissions.findAll().stream().filter(s->banks.contains(s.getBankId())).filter(s->period==null||period.equals(s.getReportingPeriod())).toList();return new FeedDashboardResponse(new FeedDashboardResponse.Values(feeds.count(),feeds.countByStatus("ACTIVE"),runs.countByStatus("COMPLETED"),runs.countByStatus("FAILED"),ds.stream().filter(s->"PENDING".equals(s.getProcessingStatus())).count()));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('DATA_SUBMISSION_READ')") public SubmissionDashboardResponse submissionDashboard(LocalDate period,Long feedId,List<Long>b){Set<Long> banks=bankSet(b);List<DataSubmission> ds=submissions.findForDashboard(null,feedId,period).stream().filter(s->banks.contains(s.getBankId())).toList();return new SubmissionDashboardResponse(new SubmissionDashboardResponse.Values(ds.size(),ds.stream().filter(s->"PROCESSED".equals(s.getProcessingStatus())||"STRUCTURALLY_VALID".equals(s.getProcessingStatus())).count(),ds.stream().filter(s->"FAILED".equals(s.getProcessingStatus())||"VALIDATION_FAILED".equals(s.getProcessingStatus())).count(),ds.stream().filter(s->"PENDING".equals(s.getProcessingStatus())).count()));}
 @Override @PreAuthorize("hasAuthority('SUBMISSION_DOWNLOAD')") public Resource downloadSubmission(Long id,List<Long>b){DataSubmission d=submission(id,b);if(!"CLEAN".equals(d.getMalwareScanStatus())||!"VALID".equals(d.getValidationStatus())&&"VALIDATION_FAILED".equals(d.getValidationStatus()))throw new InvalidStateException("File is not eligible for download");Path p=resolveStored(d);if(!Files.isRegularFile(p))throw new ResourceNotFoundException("Stored file not found");return new InputStreamResource(readStream(p));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('DATA_SUBMISSION_READ')") public PageResponse<SubmissionErrorResponse> submissionErrors(Long id,int page,int size,List<Long>b){submission(id,b);Page<SubmissionError> p=errors.findBySubmissionId(id,PageRequest.of(page,size,Sort.by("createdAt").descending()));return page(p,submissionErrorMapper.toResponses(p.getContent()),page,size);}
 @Override @PreAuthorize("hasAuthority('DATA_SUBMISSION_CREATE')") public BulkUploadResponse bulkUpload(BulkUploadRequest q,List<MultipartFile> files,List<Long>b,String t){if(files==null||files.isEmpty())throw new InvalidRequestException("At least one file is required");if(files.size()>100)throw new InvalidRequestException("Bulk upload may contain at most 100 files");long aggregate=files.stream().mapToLong(MultipartFile::getSize).sum();if(aggregate>100L*1024*1024)throw new InvalidRequestException("Bulk aggregate size exceeds 100 MB");List<Long> ids=new ArrayList<>();List<BulkUploadResponse.Failure> failures=new ArrayList<>();for(int i=0;i<files.size();i++){MultipartFile file=files.get(i);try{SubmissionUploadRequest r=new SubmissionUploadRequest(q.sourceSystemId(),q.feedId(),q.reportingPeriod(),q.fileName(),q.uploadFileMetadata());ids.add(upload(r,file,b,t).id());}catch(RuntimeException e){String errorCode=e.getClass().getSimpleName();failures.add(new BulkUploadResponse.Failure(i,safeOriginalName(file.getOriginalFilename()),errorCode));log.warn("Bulk upload file rejected index={} errorCode={}",i,errorCode);}}return new BulkUploadResponse(ids.size(),failures.size(),List.copyOf(ids),List.copyOf(failures));}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('INGESTION_READ')") public IngestionStatisticsResponse ingestionStatistics(Instant from,Instant to,List<Long>b){Set<Long> banks=bankSet(b);List<DataSubmission> ds=submissions.findAll().stream().filter(s->banks.contains(s.getBankId())).filter(s->from==null||!s.getCreatedAt().isBefore(from)).filter(s->to==null||!s.getCreatedAt().isAfter(to)).toList();return new IngestionStatisticsResponse(new IngestionStatisticsResponse.Values(ds.size(),runs.countByStatus("COMPLETED"),runs.countByStatus("FAILED"),ds.stream().filter(s->"PENDING".equals(s.getProcessingStatus())).count(),ds.stream().mapToLong(s->s.getFileSize()==null?0:s.getFileSize()).sum(),ds.stream().mapToInt(DataSubmission::getRetryCount).sum(),false));}
 @Override @PreAuthorize("hasAuthority('SUBMISSION_RETRY')") public SubmissionResponse retry(Long id,String reason,List<Long>b,String t){if(reason==null||reason.isBlank())throw new InvalidRequestException("Retry reason is required");DataSubmission d=submission(id,b);if(!Set.of("FAILED","VALIDATION_FAILED","INFRASTRUCTURE_FAILED").contains(d.getProcessingStatus()))throw new InvalidStateException("Submission is not eligible for retry");if(d.getRetryCount()>=5)throw new InvalidStateException("Retry limit reached");if(!Files.isRegularFile(resolveStored(d)))throw new InvalidStateException("Original file is unavailable");d.setRetryCount(d.getRetryCount()+1);d.setProcessingStatus("RETRYING");d=submissions.save(d);d.setProcessingStatus("PENDING");return mapSubmission(submissions.save(d));}
 @Override @PreAuthorize("hasAuthority('SUBMISSION_ARCHIVE')") public SubmissionResponse archive(Long id,String remarks,List<Long>b,String t){if(remarks==null||remarks.isBlank())throw new InvalidRequestException("Archive remarks are required");DataSubmission d=submission(id,b);if("PROCESSING".equals(d.getProcessingStatus())||"RETRYING".equals(d.getProcessingStatus()))throw new InvalidStateException("Active processing cannot be archived");d.setSubmissionStatus("ARCHIVED");return mapSubmission(submissions.save(d));}
 private SourceSystem source(Long id){return sources.findById(id).orElseThrow(()->new ResourceNotFoundException("Source system not found")); }
 private DataFeed feed(Long id){return feeds.findById(id).orElseThrow(()->new ResourceNotFoundException("Data feed not found")); }
 private IngestionSchedule schedule(Long id){return schedules.findById(id).orElseThrow(()->new ResourceNotFoundException("Ingestion schedule not found")); }
 private DataSubmission submission(Long id,List<Long> banks){DataSubmission d=submissions.findById(id).orElseThrow(()->new ResourceNotFoundException("Submission not found"));if(!bankSet(banks).contains(d.getBankId()))throw new BankAccessDeniedException("Submission is outside authorized bank scope");return d;}
 private Long bank(List<Long> banks){if(banks==null||banks.size()!=1)throw new BankAccessDeniedException("A single unambiguous authorized bank is required");return banks.get(0);}
 private Set<Long> bankSet(List<Long> banks){return banks==null||banks.isEmpty()?Set.of():new HashSet<>(banks);}
 private boolean sourceInBanks(DataFeed f,List<Long> banks){for(Long bank:bankSet(banks)){if(bank!=null)return true;}return false;}
 private Sort sort(String field,String direction,String fallback){String[] allowed={"id","code","name","status","createdAt","dataFeedId","submissionStatus","processingStatus","validationStatus","reportingPeriod","startedAt","scheduleId"};String f=field==null||Arrays.asList(allowed).contains(field)?(field==null?fallback:field):fallback;return "DESC".equalsIgnoreCase(direction)?Sort.by(f).descending():Sort.by(f).ascending();}
 private <T,R> PageResponse<R> page(Page<T> p,List<R> content,int page,int size){return new PageResponse<>(content,page,size,p.getTotalElements(),p.getTotalPages(),p.isFirst(),p.isLast());}
 private <R> PageResponse<R> manualPage(List<R> content,int page,int size){int from=Math.min(page*size,content.size()),to=Math.min(from+size,content.size());List<R> sub=content.subList(from,to);int pages=(int)Math.ceil(content.size()/(double)size);return new PageResponse<>(sub,page,size,content.size(),pages,page==0,page>=pages-1);}
 private String safeOriginalName(String name){if(name==null)return "upload";String n=Paths.get(name.replace("\\","/")).getFileName().toString();return n.length()>255?n.substring(0,255):n;}
 private String extension(String name){if(name==null)return "";int i=name.lastIndexOf('.');return i>=0&&i<name.length()-1?name.substring(i).toLowerCase(Locale.ROOT):"";}
 private void validateFile(MultipartFile file,String format){if(file==null||file.isEmpty())throw new InvalidRequestException("File is required");String name=safeOriginalName(file.getOriginalFilename());if(name.contains("..")||name.contains("/")||name.contains("\\")||name.length()>255)throw new InvalidRequestException("Unsafe filename");if(file.getSize()>25L*1024*1024)throw new com.baseltrack.exception.FileSizeExceededException("File exceeds 25 MB");String ext=extension(name).toLowerCase(Locale.ROOT);FileFormat expected=format==null?null:parseFileFormat(format);if(expected!=null&&!ext.isEmpty()&&!expected.extension().equals(ext))throw new InvalidRequestException("File format does not match feed");boolean supported=Arrays.stream(FileFormat.values()).anyMatch(value->value.extension().equals(ext));if(!supported)throw new InvalidRequestException("Unsupported file format");if(expected==FileFormat.XLSX||expected==FileFormat.XML||expected==FileFormat.JSON)throw new InvalidRequestException("Approved parser integration is not configured for "+format);}
 private FileFormat parseFileFormat(String format){try{return FileFormat.valueOf(format.toUpperCase(Locale.ROOT));}catch(IllegalArgumentException e){throw new InvalidRequestException("Unsupported file format");}}
 private String sha256(byte[] bytes){try{MessageDigest d=MessageDigest.getInstance("SHA-256");StringBuilder b=new StringBuilder();for(byte v:d.digest(bytes))b.append(String.format("%02x",v));return b.toString();}catch(NoSuchAlgorithmException e){throw new IllegalStateException("SHA-256 unavailable");}}
 private Path resolveStored(DataSubmission d){if(d.getStorageReference()==null||d.getStorageReference().contains("..")||d.getStorageReference().contains("/")||d.getStorageReference().contains("\\"))throw new InvalidStateException("Invalid stored file reference");Path p=storageRoot.resolve(d.getStorageReference()).normalize();if(!p.startsWith(storageRoot))throw new InvalidStateException("Stored file is outside approved storage");return p;}
 private InputStream readStream(Path p){try{return Files.newInputStream(p,StandardOpenOption.READ);}catch(IOException e){throw new ResourceNotFoundException("Stored file not found");}}
 private int validateCsv(Path p,DataSubmission d)throws IOException{int count=0;try(BufferedReader r=Files.newBufferedReader(p,java.nio.charset.StandardCharsets.UTF_8)){String line;String[] header=null;while((line=r.readLine())!=null){count++;if(count>100000)throw new IOException("Record limit exceeded");List<String> fields=parseCsvLine(line);if(header==null)header=fields.toArray(String[]::new);else if(fields.size()!=header.length){SubmissionError e=new SubmissionError();e.setSubmissionId(d.getId());e.setRowNumber(count);e.setErrorCode("COLUMN_COUNT_MISMATCH");e.setFieldName("row");e.setMessage("CSV row column count does not match header");errors.save(e);}}}return count==0?-1:count-1;}
 private List<String> parseCsvLine(String line){List<String> out=new ArrayList<>();StringBuilder b=new StringBuilder();boolean quote=false;for(int i=0;i<line.length();i++){char c=line.charAt(i);if(c=='"'){if(quote&&i+1<line.length()&&line.charAt(i+1)=='"'){b.append('"');i++;}else quote=!quote;}else if(c==','&&!quote){out.add(b.toString());b.setLength(0);}else b.append(c);}out.add(b.toString());return out;}
 private String frequencyCron(String f,String t){return f+" "+t+" UTC";}
 private Instant nextRun(String f,String t){String[] p=t.split(":");Instant now=Instant.now();LocalTime time=LocalTime.of(Integer.parseInt(p[0]),Integer.parseInt(p[1]));LocalDate date=LocalDate.ofInstant(now,ZoneOffset.UTC);Instant next=LocalDateTime.of(date,time).toInstant(ZoneOffset.UTC);if(!next.isAfter(now))next=next.plus(Duration.ofDays("MONTHLY".equals(f)?30:"WEEKLY".equals(f)?7:1));return next;}
 private Instant nextRunFromCron(String cron){try{String[] p=cron.split(" ");if(p.length<2)return Instant.now().plus(Duration.ofHours(1));Duration d="MONTHLY".equals(p[0])?Duration.ofDays(30):"WEEKLY".equals(p[0])?Duration.ofDays(7):Duration.ofDays(1);return Instant.now().plus(d);}catch(RuntimeException e){return Instant.now().plus(Duration.ofHours(1));}}
 private String safeFailure(Exception e){String s=e.getMessage();return s==null?"UNEXPECTED_EXECUTION_FAILURE":s.length()>500?s.substring(0,500):s;}
 private SourceSystemResponse mapSource(SourceSystem s){return sourceSystemMapper.toResponse(s);}
 private DataFeedResponse mapFeed(DataFeed f){return dataFeedMapper.toResponse(f);}
 private IngestionScheduleResponse mapSchedule(IngestionSchedule s){return scheduleMapper.toResponse(s);}
 private ScheduleRunResponse mapRun(IngestionScheduleRun r){return scheduleRunMapper.toResponse(r);}
 private SubmissionResponse mapSubmission(DataSubmission d){return submissionMapper.toResponse(d);}
}
