package com.baseltrack.service.impl;
import com.baseltrack.entity.*;import com.baseltrack.exception.*;
import com.baseltrack.dto.response.ReportResponse;
import com.baseltrack.mapper.ReportRecordMapper;
import com.baseltrack.repository.*;
import com.baseltrack.mapper.ReportRecordMapperImpl;
import org.junit.jupiter.api.*;import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.ArgumentMatchers.*;import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ReportServiceImplPhase18Test {
 @Mock ReportRepository legacy;@Mock ReportRequestRepository requests;@Mock ReportTemplateRepository templates;@Mock ReportTemplateVersionRepository versions;
 @Mock RegulatoryReportRepository reports;@Mock SupportingDocumentRepository documents;@Mock WorkflowInstanceRepository workflows;
 @Mock WorkflowStageRepository stages;@Mock WorkflowAssignmentRepository assignments;@Mock WorkflowApprovalHistoryRepository approvalHistory;
 private ReportServiceImpl service;
 @BeforeEach void setUp(){service=new ReportServiceImpl(legacy,requests,templates,versions,reports,documents,workflows,stages,assignments,approvalHistory,new ReportRecordMapperImpl());}
 @Test void requiresSingleBank(){assertThrows(BankAccessDeniedException.class,()->service.execute("GET","/api/reports",Map.of(),Map.of(),List.of(), "2","trace")); }
 @Test void createsReportRequest(){Map<String,Object>b=Map.of("reportType","BASEL","reportName","Quarterly","reportingPeriod","2026-03-31");when(requests.save(any())).thenAnswer(i->{ReportRequest r=i.getArgument(0);r.setId(1L);return r;});Map<String,Object>out=service.execute("POST","/api/report-requests",Map.of(),b,List.of(1L),"2","trace");assertEquals("PENDING",((ReportRequest)out.get("reportRequest")).getStatus());}
 @Test void rejectsDuplicateTemplateCode(){ReportTemplate t=new ReportTemplate();t.setCode("BASEL");when(templates.findByCode("BASEL")).thenReturn(Optional.of(t));assertThrows(DuplicateResourceException.class,()->service.execute("POST","/api/report-templates",Map.of(),Map.of("code","BASEL","name","Basel","reportType","BASEL"),List.of(1L),"2","trace")); }
 @Test void reportGenerationRequiresApprovedTemplate(){ReportTemplateVersion v=new ReportTemplateVersion();v.setId(3L);v.setStatus("DRAFT");when(versions.findById(3L)).thenReturn(Optional.of(v));assertThrows(InvalidStateException.class,()->service.execute("POST","/api/reports/generate",Map.of(),Map.of("templateVersionId","3","reportingPeriod","2026-03-31","calculationResultId","9"),List.of(1L),"2","trace")); }
 @Test void reportExportOnlySupportsCsv(){RegulatoryReport r=new RegulatoryReport();r.setId(4L);r.setBankId(1L);r.setReportingPeriod(java.time.LocalDate.parse("2026-03-31"));r.setGenerationStatus("BLOCKED");r.setApprovalStatus("PENDING");r.setSubmissionStatus("NOT_SUBMITTED");when(reports.findById(4L)).thenReturn(Optional.of(r));Map<String,Object>out=service.execute("POST","/api/reports/4/export",Map.of("reportId","4"),Map.of("format","CSV"),List.of(1L),"2","trace");assertEquals("GENERATED",out.get("status"));assertThrows(InvalidRequestException.class,()->service.execute("POST","/api/reports/4/export",Map.of("reportId","4"),Map.of("format","PDF"),List.of(1L),"2","trace")); }
 @Test void makerCheckerRejectsSelfApproval(){RegulatoryReport r=new RegulatoryReport();r.setId(5L);r.setBankId(1L);r.setGenerationStatus("GENERATED");when(reports.findById(5L)).thenReturn(Optional.of(r));assertThrows(InvalidStateException.class,()->service.execute("POST","/api/reports/5/approve",Map.of("reportId","5"),Map.of("actorUserId","2"),List.of(1L),"2","trace")); }
 @Test void legacyCreateGetAndListUseMappedResponses(){when(legacy.save(any())).thenAnswer(invocation->invocation.getArgument(0));ReportResponse created=service.create(new com.baseltrack.dto.request.CreateReportRequest("Quarterly"));assertEquals("Quarterly",created.name());when(legacy.findById(12L)).thenReturn(Optional.of(new ReportRecord("Annual")));assertEquals("Annual",service.get(12L).name());when(legacy.findAll()).thenReturn(List.of(new ReportRecord("Monthly")));assertEquals("Monthly",service.list().get(0).name());}
}
