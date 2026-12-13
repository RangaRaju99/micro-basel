package com.baseltrack.service.impl;
import com.baseltrack.dto.request.*;
import com.baseltrack.dto.response.BulkUploadResponse;
import com.baseltrack.entity.*;
import com.baseltrack.exception.*;
import com.baseltrack.mapper.*;
import com.baseltrack.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class IngestionServiceImplTest {
 @Mock SourceSystemRepository sources;@Mock DataFeedRepository feeds;@Mock IngestionScheduleRepository schedules;
 @Mock IngestionScheduleRunRepository runs;@Mock DataSubmissionRepository submissions;@Mock SubmissionErrorRepository errors;
 @TempDir Path temp;
 private IngestionServiceImpl service;
 @BeforeEach void setUp() throws Exception{service=new IngestionServiceImpl(sources,feeds,schedules,runs,submissions,errors,new SourceSystemMapperImpl(),new DataFeedMapperImpl(),new IngestionScheduleMapperImpl(),new ScheduleRunMapperImpl(),new DataSubmissionMapperImpl(),new SubmissionErrorMapperImpl(),temp.toString());}
 @Test void sourceCodeMustBeUnique(){when(sources.findByCode("SRC")).thenReturn(Optional.of(new SourceSystem()));assertThrows(DuplicateResourceException.class,()->service.createSource(new SourceSystemRequest("SRC","Source",null,null,"ACTIVE"),List.of(), "trace"));verify(sources,never()).save(any());}
 @Test void submissionRequiresSingleUnambiguousBank(){assertThrows(BankAccessDeniedException.class,()->service.upload(new SubmissionUploadRequest(1L,1L,LocalDate.now(),null,null),new MockMultipartFile("file","x.csv","text/csv","a,b\n1,2".getBytes()),List.of(), "trace"));assertThrows(BankAccessDeniedException.class,()->service.upload(new SubmissionUploadRequest(1L,1L,LocalDate.now(),null,null),new MockMultipartFile("file","x.csv","text/csv","a,b\n1,2".getBytes()),List.of(1L,2L), "trace")); }
 @Test void deleteSubmissionFailsWhileProcessing(){DataSubmission d=new DataSubmission();d.setId(9L);d.setBankId(1L);d.setProcessingStatus("PROCESSING");when(submissions.findById(9L)).thenReturn(Optional.of(d));assertThrows(InvalidStateException.class,()->service.deleteSubmission(9L,List.of(1L),"trace"));verify(submissions,never()).deleteById(9L);}
 @Test void feedRequiresActiveSource(){SourceSystem s=new SourceSystem();s.setId(1L);s.setStatus("INACTIVE");when(sources.findById(1L)).thenReturn(Optional.of(s));assertThrows(InvalidStateException.class,()->service.createFeed(new DataFeedRequest("F","Feed",1L,"REGULATORY","CSV","ACTIVE"),List.of(),"trace")); }
 @Test void scheduleCannotExecuteWhenPaused(){IngestionSchedule s=new IngestionSchedule();s.setId(3L);s.setStatus("PAUSED");when(schedules.findById(3L)).thenReturn(Optional.of(s));assertThrows(InvalidStateException.class,()->service.executeSchedule(3L,"remarks",List.of(1L),"trace")); }
 @Test void retryRequiresFailureAndBound(){DataSubmission d=new DataSubmission();d.setId(4L);d.setBankId(1L);d.setProcessingStatus("FAILED");d.setRetryCount(5);when(submissions.findById(4L)).thenReturn(Optional.of(d));assertThrows(InvalidStateException.class,()->service.retry(4L,"retry",List.of(1L),"trace")); }
 @Test void archiveRejectsActiveProcessing(){DataSubmission d=new DataSubmission();d.setId(5L);d.setBankId(1L);d.setProcessingStatus("RETRYING");when(submissions.findById(5L)).thenReturn(Optional.of(d));assertThrows(InvalidStateException.class,()->service.archive(5L,"archive",List.of(1L),"trace")); }
 @Test void bulkUploadRejectsAggregateTooLarge(){MockMultipartFile f=new MockMultipartFile("file","a.csv","text/csv",new byte[60*1024*1024]);assertThrows(InvalidRequestException.class,()->service.bulkUpload(new BulkUploadRequest(1L,1L,LocalDate.now(),null,null),List.of(f,f),List.of(1L),"trace")); }
 @Test void bulkUploadReportsPerFileFailuresWithoutExposingExceptionMessages(){when(sources.findById(1L)).thenReturn(Optional.empty());MockMultipartFile file=new MockMultipartFile("file","private-name.csv","text/csv","a,b\n1,2".getBytes());BulkUploadResponse response=service.bulkUpload(new BulkUploadRequest(1L,1L,LocalDate.now(),null,null),List.of(file),List.of(1L),"trace");assertEquals(0,response.acceptedCount());assertEquals(1,response.failedCount());assertEquals("private-name.csv",response.failures().get(0).fileName());assertEquals("ResourceNotFoundException",response.failures().get(0).errorCode());}
 @Test void sourceUpdatePersistsChangedFields(){
  SourceSystem source=new SourceSystem();source.setId(2L);source.setStatus("ACTIVE");
  when(sources.findById(2L)).thenReturn(Optional.of(source));
  when(sources.save(any(SourceSystem.class))).thenAnswer(i->i.getArgument(0));
  var response=service.updateSource(2L,new SourceSystemUpdateRequest("Updated","API","desc","ACTIVE"),List.of(1L),"trace");
  assertEquals("Updated",response.name());
 }
 @Test void deleteSourceRejectsMappedFeeds(){
  SourceSystem source=new SourceSystem();source.setId(3L);
  when(sources.findById(3L)).thenReturn(Optional.of(source));
  DataFeed feed=new DataFeed();feed.setId(30L);feed.setSourceSystemId(3L);
  when(feeds.findBySourceSystemId(3L)).thenReturn(List.of(feed));
  assertThrows(InvalidStateException.class,()->service.deleteSource(3L,List.of(1L),"trace"));
  verify(sources,never()).delete(source);
 }
 @Test void deleteFeedRejectsExistingSubmission(){
  DataFeed feed=new DataFeed();feed.setId(4L);
  when(feeds.findById(4L)).thenReturn(Optional.of(feed));
  DataSubmission submission=new DataSubmission();submission.setId(40L);submission.setDataFeedId(4L);
  when(submissions.findAll()).thenReturn(List.of(submission));
  assertThrows(InvalidStateException.class,()->service.deleteFeed(4L,List.of(1L),"trace"));
 }
 @Test void schedulePauseAndResumePreserveState(){
  IngestionSchedule paused=new IngestionSchedule();paused.setId(5L);paused.setStatus("PAUSED");
  when(schedules.findById(5L)).thenReturn(Optional.of(paused));
  when(schedules.save(any())).thenAnswer(i->i.getArgument(0));
  var resumed=service.resumeSchedule(5L,List.of(1L),"trace");
  assertEquals("ACTIVE",resumed.status());
 }
 @Test void validationRejectsUnscannedSubmission(){
  DataSubmission d=new DataSubmission();d.setId(6L);d.setBankId(1L);d.setMalwareScanStatus("UNVERIFIED");
  when(submissions.findById(6L)).thenReturn(Optional.of(d));
  assertThrows(InvalidStateException.class,()->service.validateSubmission(6L,new ValidateSubmissionRequest("STRUCTURAL"),List.of(1L),"trace"));
 }
 @Test void submissionCannotBeSubmittedBeforeValidation(){
  DataSubmission d=new DataSubmission();d.setId(7L);d.setBankId(1L);d.setValidationStatus("PENDING");d.setMalwareScanStatus("UNVERIFIED");
  when(submissions.findById(7L)).thenReturn(Optional.of(d));
  assertThrows(InvalidStateException.class,()->service.submitDq(7L,"remarks",List.of(1L),"trace"));
 }
 @Test void reprocessRejectsBlankReason(){
  assertThrows(InvalidRequestException.class,()->service.reprocess(8L," ",List.of(1L),"trace"));
 }
 @Test void reprocessRejectsMissingStoredFile(){
  DataSubmission d=new DataSubmission();d.setId(8L);d.setBankId(1L);d.setStorageReference("missing.csv");
  d.setProcessingStatus("PENDING");
  when(submissions.findById(8L)).thenReturn(Optional.of(d));
  assertThrows(InvalidStateException.class,()->service.reprocess(8L,"retry",List.of(1L),"trace"));
 }

 @Test void csvUploadValidationAndDownloadFollowMalwareGate() throws Exception{
  SourceSystem source=new SourceSystem();source.setId(1L);source.setStatus("ACTIVE");
  DataFeed feed=new DataFeed();feed.setId(2L);feed.setSourceSystemId(1L);feed.setFormat("CSV");feed.setStatus("ACTIVE");
  when(sources.findById(1L)).thenReturn(Optional.of(source));
  when(feeds.findById(2L)).thenReturn(Optional.of(feed));
  when(submissions.save(any(DataSubmission.class))).thenAnswer(invocation->{
   DataSubmission saved=invocation.getArgument(0);saved.setId(9L);return saved;
  });
  MockMultipartFile file=new MockMultipartFile("file","exposure.csv","text/csv",
   "account,\"balance,amount\"\nA1,100\nA2\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));
  var uploaded=service.upload(new SubmissionUploadRequest(1L,2L,LocalDate.now(),null,null),
   file,List.of(7L),"trace-upload");
  assertEquals("UNVERIFIED",uploaded.malwareScanStatus());
  ArgumentCaptor<DataSubmission> captured=org.mockito.ArgumentCaptor.forClass(DataSubmission.class);
  verify(submissions).save(captured.capture());
  DataSubmission submission=captured.getValue();
  assertEquals("exposure.csv",submission.getOriginalFileName());
  assertEquals(64,submission.getChecksum().length());
  assertTrue(java.nio.file.Files.exists(temp.resolve(submission.getStorageReference())));

  submission.setMalwareScanStatus("CLEAN");
  when(submissions.findById(9L)).thenReturn(Optional.of(submission));
  var validated=service.validateSubmission(9L,new ValidateSubmissionRequest("STRUCTURAL"),
   List.of(7L),"trace-validate");
  assertEquals(2,validated.recordCount());
  assertEquals("VALID",validated.validationStatus());
  verify(errors).save(any(com.baseltrack.entity.SubmissionError.class));

  org.springframework.core.io.Resource downloaded=service.downloadSubmission(9L,List.of(7L));
  assertTrue(downloaded.exists());
  assertEquals(file.getSize(),downloaded.contentLength());
 }
}
