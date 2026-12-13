package com.baseltrack.service.impl;
import com.baseltrack.dto.request.CreateReportRequest;
import com.baseltrack.dto.response.ReportResponse;
import com.baseltrack.entity.*;
import com.baseltrack.exception.*;
import com.baseltrack.mapper.ReportRecordMapper;
import com.baseltrack.repository.*;
import com.baseltrack.client.CalculationSnapshotProvider;
import com.baseltrack.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.*;
import java.util.*;
@Service @Transactional
public class ReportServiceImpl implements ReportService {
 private final ReportRepository legacy;private final ReportRequestRepository requests;private final ReportTemplateRepository templates;
 private final ReportTemplateVersionRepository templateVersions;private final RegulatoryReportRepository reports;
 private final SupportingDocumentRepository documents;
 private final ReportWorkflowService workflowService;
 private final ReportRecordMapper reportRecordMapper;
 private final CalculationSnapshotProvider snapshotProvider;
 public ReportServiceImpl(ReportRepository legacy,ReportRequestRepository requests,ReportTemplateRepository templates,ReportTemplateVersionRepository templateVersions,RegulatoryReportRepository reports,SupportingDocumentRepository documents,ReportWorkflowService workflowService,ReportRecordMapper reportRecordMapper){
  this(legacy,requests,templates,templateVersions,reports,documents,workflowService,reportRecordMapper,null);
 }
 @Autowired
 public ReportServiceImpl(ReportRepository legacy,ReportRequestRepository requests,ReportTemplateRepository templates,ReportTemplateVersionRepository templateVersions,RegulatoryReportRepository reports,SupportingDocumentRepository documents,ReportWorkflowService workflowService,ReportRecordMapper reportRecordMapper,CalculationSnapshotProvider snapshotProvider){
  this.legacy=legacy;this.requests=requests;this.templates=templates;this.templateVersions=templateVersions;this.reports=reports;this.documents=documents;this.workflowService=workflowService;this.reportRecordMapper=reportRecordMapper;this.snapshotProvider=snapshotProvider;
 }
 @Override public ReportResponse create(CreateReportRequest r){return reportRecordMapper.toResponse(legacy.save(reportRecordMapper.toEntity(r)));}
 @Override public ReportResponse get(Long id){return legacy.findById(id).map(reportRecordMapper::toResponse).orElseThrow(()->new ResourceNotFoundException("Report not found"));}
 @Override public List<ReportResponse> list(){return reportRecordMapper.toResponses(legacy.findAll());}
 @Override @PreAuthorize("@reportAuthorizationGuard.isAllowed(#p0, #p1, authentication)") public Map<String,Object> execute(String method,String path,Map<String,String> variables,Map<String,Object> body,List<Long> bankIds,String actor,String trace){
  Map<String,Object>b=body==null?Map.of():body;Long bank=uniqueBank(bankIds);workflowService.verifyBankAccess(bank);
  if(path.startsWith("/api/report-requests"))return reportRequests(method,path,variables,b,bank,actor);
  if(path.startsWith("/api/report-templates"))return templates(method,path,variables,b,bank,actor);
  if(path.startsWith("/api/report-template-versions"))return templateVersions(method,b,actor);
  if(path.equals("/api/reports/submission-status"))return Map.of("status","INTERNAL_ONLY","externalFilingStatus","BLOCKED","reason","No approved external regulatory filing provider is configured");
  if(path.startsWith("/api/reports/audit"))return workflowService.audit(bankIds);
  if(path.startsWith("/api/report-template-copies"))return templateCopy(b,actor);
  if(path.startsWith("/api/reports"))return reports(method,path,variables,b,bank,actor,trace);
  if(path.startsWith("/api/supporting-documents"))return supportingDocuments(method,path,variables,b,bank,actor);
  if(path.startsWith("/api/workflows"))return workflowService.execute(method,path,variables,b,bankIds,trace);
  if(path.equals("/api/reporting/dashboard"))return Map.of("totalRequests",requests.countByBankId(bank),"pendingRequests",requests.countByBankIdAndStatus(bank,"PENDING"),"totalReports",reports.countByBankId(bank),"approvedReports",reports.countByBankIdAndApprovalStatus(bank,"APPROVED"),"submittedReports",reports.countByBankIdAndSubmissionStatusIn(bank,List.of("SUBMITTED","INTERNALLY_SUBMITTED")));
  throw new InvalidRequestException("Unsupported reporting operation");
 }
 private Long uniqueBank(List<Long>b){if(b==null||b.size()!=1)throw new BankAccessDeniedException("A single unambiguous authorized bank is required");return b.get(0);}
 private Map<String,Object> reportRequests(String method,String path,Map<String,String>v,Map<String,Object>b,Long bank,String actor){
  if("POST".equals(method)){if(!b.containsKey("reportType")||!b.containsKey("reportName")||!b.containsKey("reportingPeriod"))throw new InvalidRequestException("Report type, name and period are required");ReportRequest r=new ReportRequest();r.setReportType(text(b,"reportType"));r.setReportName(text(b,"reportName"));r.setReportingPeriod(LocalDate.parse(text(b,"reportingPeriod")));r.setBankId(bank);r.setPriority(text(b,"priority","NORMAL"));r.setRemarks(text(b,"remarks"));r.setStatus("PENDING");return Map.of("reportRequest",requests.save(r));}
  if("PUT".equals(method)){ReportRequest r=request(v.get("requestId"),bank);if(!Set.of("PENDING","DRAFT").contains(r.getStatus()))throw new InvalidStateException("Report request cannot be updated");if(b.containsKey("reportName"))r.setReportName(text(b,"reportName"));if(b.containsKey("priority"))r.setPriority(text(b,"priority"));if(b.containsKey("remarks"))r.setRemarks(text(b,"remarks"));r.setUpdatedAt(Instant.now());return Map.of("reportRequest",requests.save(r));}
  if(path.endsWith("/cancel")){ReportRequest r=request(v.get("requestId"),bank);if(!Set.of("PENDING","DRAFT").contains(r.getStatus()))throw new InvalidStateException("Report request cannot be cancelled");r.setStatus("CANCELLED");r.setCancellationReason(text(b,"cancellationReason"));r.setUpdatedAt(Instant.now());return Map.of("reportRequest",requests.save(r));}
  if(v.containsKey("requestId"))return Map.of("reportRequest",request(v.get("requestId"),bank));
  return Map.of("reportRequests",requests.findByBankIdOrderByCreatedAtDesc(bank));
 }
 private ReportRequest request(String id,Long bank){ReportRequest r=requests.findById(Long.valueOf(id)).orElseThrow(()->new ResourceNotFoundException("Report request not found"));if(!bank.equals(r.getBankId()))throw new BankAccessDeniedException("Report request is outside bank scope");return r;}
 private Map<String,Object> templates(String method,String path,Map<String,String>v,Map<String,Object>b,Long bank,String actor){
  if("POST".equals(method)){String code=text(b,"code");if(code.isBlank()||text(b,"name").isBlank())throw new InvalidRequestException("Template code and name are required");if(templates.findByCode(code).isPresent())throw new DuplicateResourceException("Template code already exists");ReportTemplate t=new ReportTemplate();t.setCode(code);t.setName(text(b,"name"));t.setReportType(text(b,"reportType"));t.setDescription(text(b,"description"));return Map.of("template",templates.save(t));}
  if("PUT".equals(method)){ReportTemplate t=template(v.get("templateId"));t.setName(text(b,"name",t.getName()));t.setReportType(text(b,"reportType",t.getReportType()));t.setDescription(text(b,"description",t.getDescription()));t.setStatus(text(b,"status",t.getStatus()));return Map.of("template",templates.save(t));}
  if(path.endsWith("/versions"))return Map.of("versions",templateVersions.findAll().stream().filter(vv->vv.getTemplateId().equals(Long.valueOf(v.get("templateId")))).toList());
  if(v.containsKey("templateId"))return Map.of("template",template(v.get("templateId")));
  return Map.of("templates",templates.findAll());
 }
 private ReportTemplate template(String id){return templates.findById(Long.valueOf(id)).orElseThrow(()->new ResourceNotFoundException("Report template not found")); }
 private Map<String,Object> templateVersions(String method,Map<String,Object>b,String actor){
  Object templateId=b.get("templateId");if(templateId==null)throw new InvalidRequestException("templateId is required");
  ReportTemplate t=templates.findById(Long.valueOf(templateId.toString())).orElseThrow(()->new ResourceNotFoundException("Report template not found"));
  int max=templateVersions.findByTemplateIdOrderByVersionDesc(t.getId()).stream().mapToInt(ReportTemplateVersion::getVersion).max().orElse(0);
  ReportTemplateVersion v=new ReportTemplateVersion();v.setTemplateId(t.getId());v.setVersion(max+1);v.setContentReference(text(b,"contentReference"));v.setStatus("DRAFT");return Map.of("templateVersion",templateVersions.save(v));
 }
 private Map<String,Object> reports(String method,String path,Map<String,String>v,Map<String,Object>b,Long bank,String actor,String trace){
  if(path.endsWith("/archive")&&v.containsKey("reportId")){RegulatoryReport r=report(v.get("reportId"),bank);if(!"APPROVED".equals(r.getApprovalStatus())&&!"SUBMITTED".equals(r.getSubmissionStatus()))throw new InvalidStateException("Only approved or submitted reports may be archived");r.setArchived(true);r.setUpdatedAt(Instant.now());return Map.of("report",reports.save(r),"archiveStatus","ARCHIVED");}
  if(path.equals("/api/reports/generate")&&"POST".equals(method)){
   if(!b.containsKey("templateVersionId")||!b.containsKey("reportingPeriod"))throw new InvalidRequestException("Template version and reporting period are required");
   Long templateVersionId=longValue(b,"templateVersionId");
   ReportTemplateVersion tv=templateVersions.findById(templateVersionId).orElseThrow(()->new ResourceNotFoundException("Template version not found"));
   if(!"APPROVED".equals(tv.getStatus()))throw new InvalidStateException("Template version is not approved");
   if(!b.containsKey("calculationSnapshotId")&&!b.containsKey("calculationResultId"))throw new InvalidRequestException("Approved calculation snapshot reference is required");
   Long calculationSnapshotId=longValue(b,b.containsKey("calculationSnapshotId")?"calculationSnapshotId":"calculationResultId");
   CalculationSnapshotProvider.SnapshotEligibility snapshotEligibility =
           snapshotProvider==null ? new CalculationSnapshotProvider.SnapshotEligibility(
                   false,"BLOCKED","Reporting snapshot provider is not configured",
                   calculationSnapshotId,null,null,null)
                   : snapshotProvider.get(calculationSnapshotId);
   Long creatorId=workflowService.verifiedActorId("Regulatory Reporting Analyst","REPORT_GENERATE",bank);
   Long requestId=b.containsKey("reportRequestId")?longValue(b,"reportRequestId"):null;
   if(requestId!=null)request(requestId.toString(),bank);
   RegulatoryReport r=new RegulatoryReport();r.setReportRequestId(requestId);r.setTemplateVersionId(templateVersionId);r.setBankId(bank);r.setReportingPeriod(LocalDate.parse(text(b,"reportingPeriod")));r.setGenerationStatus("BLOCKED");r.setApprovalStatus("PENDING");r.setSubmissionStatus("NOT_SUBMITTED");r.setReportVersion(1);r.setCreatedByUserId(creatorId);
   r.setFileReference(null);r=reports.save(r);return Map.of("report",r,"generationStatus",r.getGenerationStatus(),"workflowStatus","NOT_STARTED","reason",snapshotEligibility.reason()+"; approved report renderer and template content are still required");
  }
  if(path.endsWith("/regenerate")&&v.containsKey("reportId")){RegulatoryReport r=report(v.get("reportId"),bank);if(r.isArchived())throw new InvalidStateException("Archived report cannot be regenerated");throw new InvalidStateException("Report regeneration is blocked until verified upstream correction evidence and the approved calculation-to-report handoff are available");}
  if((path.endsWith("/approve")||path.endsWith("/reject"))&&v.containsKey("reportId"))throw new InvalidStateException("Direct report approval is disabled; use the assigned workflow stage");
  if(path.endsWith("/submit")&&v.containsKey("reportId"))return workflowService.submitInternally(v.get("reportId"),List.of(bank),trace);
  if(path.endsWith("/export")&&v.containsKey("reportId")){report(v.get("reportId"),bank);String format=text(b,"format","CSV").toUpperCase();if(!Set.of("CSV").contains(format))throw new InvalidRequestException("Only CSV export is defined by the current API contract");throw new InvalidStateException("Report export is blocked until the approved report renderer and genuine output file are available");}
  if(path.endsWith("/download")&&v.containsKey("reportId")){RegulatoryReport r=report(v.get("reportId"),bank);if(r.getFileReference()==null)throw new ResourceNotFoundException("No generated report file");return Map.of("fileReference",r.getFileReference(),"status","BLOCKED","reason","Binary download requires a genuine generated file");}
  if(path.endsWith("/details")&&v.containsKey("reportId")){RegulatoryReport r=report(v.get("reportId"),bank);return Map.of("report",r,"template",templateVersions.findById(r.getTemplateVersionId()).orElseThrow(()->new ResourceNotFoundException("Template version not found")),"supportingDocuments",documents.findByReportId(r.getId()));}
  if(v.containsKey("reportId"))return Map.of("report",report(v.get("reportId"),bank));
  return Map.of("reports",reports.findByBankIdOrderByCreatedAtDesc(bank));
 }
 private RegulatoryReport report(String id,Long bank){RegulatoryReport r=reports.findById(Long.valueOf(id)).orElseThrow(()->new ResourceNotFoundException("Report not found"));if(!bank.equals(r.getBankId()))throw new BankAccessDeniedException("Report is outside bank scope");return r;}
 private Map<String,Object> supportingDocuments(String method,String path,Map<String,String>v,Map<String,Object>b,Long bank,String actor){
  if(path.endsWith("/supporting-documents")&&"POST".equals(method)){Long reportId=Long.valueOf(v.get("reportId"));report(reportId.toString(),bank);if(!b.containsKey("originalFileName")||!b.containsKey("checksum"))throw new InvalidRequestException("Document name and checksum are required");SupportingDocument d=new SupportingDocument();d.setReportId(reportId);d.setOriginalFileName(safeName(text(b,"originalFileName")));d.setStorageReference("pending://"+UUID.randomUUID());d.setFileSize(b.containsKey("fileSize")?Long.valueOf(text(b,"fileSize")):0L);d.setContentType(text(b,"contentType"));d.setChecksum(text(b,"checksum"));d.setUploadedUserId(workflowService.verifiedActorIdWithPermission("DOCUMENT_CREATE",bank));d.setVerificationStatus("UNVERIFIED");return Map.of("document",documents.save(d));}
  if(v.containsKey("documentId")){SupportingDocument d=documents.findById(Long.valueOf(v.get("documentId"))).orElseThrow(()->new ResourceNotFoundException("Supporting document not found"));RegulatoryReport r=report(d.getReportId().toString(),bank);if(path.endsWith("/download"))return Map.of("document",d,"downloadStatus","BLOCKED","reason","Document malware verification or file availability is not confirmed");if("DELETE".equals(method)){if(!"UNVERIFIED".equals(d.getVerificationStatus()))throw new InvalidStateException("Verified documents require retention approval");documents.delete(d);return Map.of("deleted",true);}return Map.of("document",d);}
  throw new InvalidRequestException("Unsupported supporting document operation");
 }
 private Map<String,Object> templateCopy(Map<String,Object>b,String actor){Object id=b.get("templateId");if(id==null)throw new InvalidRequestException("templateId is required");ReportTemplate source=template(id.toString());ReportTemplate copy=new ReportTemplate();copy.setCode(source.getCode()+"_COPY_"+System.currentTimeMillis());copy.setName(source.getName()+" Copy");copy.setReportType(source.getReportType());copy.setDescription(source.getDescription());copy.setStatus("DRAFT");return Map.of("template",templates.save(copy));}
 private String text(Map<String,Object>b,String key){return text(b,key,"");}
 private String text(Map<String,Object>b,String key,String fallback){Object v=b.get(key);return v==null?fallback:String.valueOf(v);}
 private Long longValue(Map<String,Object>b,String key){try{long value=Long.parseLong(text(b,key));if(value<=0)throw new NumberFormatException();return value;}catch(RuntimeException e){throw new InvalidRequestException(key+" must be a positive integer");}}
 private String safeName(String name){String n=Paths.get(name.replace("\\","/")).getFileName().toString();if(n.isBlank()||n.contains("..")||n.length()>255)throw new InvalidRequestException("Unsafe supporting document name");return n;}
}
