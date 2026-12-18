package com.baseltrack.controller;
import com.baseltrack.dto.request.*;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.service.IngestionService;
import com.baseltrack.util.ResponseUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.Map;
/**
 * Exposes HTTP endpoints for data submission operations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
@RequestMapping("/api/data-submissions")
public class DataSubmissionController {
 private final IngestionService service;
 public DataSubmissionController(IngestionService s){this.service=s;}
 private java.util.List<Long> banks(GatewayPrincipal p){return p==null?java.util.List.of():p.bankIds().stream().map(Long::valueOf).toList();}
 @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public ResponseEntity<ApiResponse<?>> upload(@RequestParam @Positive Long sourceSystemId,@RequestParam @Positive Long feedId,@RequestParam LocalDate reportingPeriod,@RequestParam(required=false)Map<String,Object> fileMetadata,@RequestParam("file")MultipartFile file,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){var r=new SubmissionUploadRequest(sourceSystemId,feedId,reportingPeriod,file.getOriginalFilename(),fileMetadata);var data=service.upload(r,file,banks(p),trace);return ResponseUtil.success(ApiResponse.ok("Data submission accepted",trace,data));}
 @PostMapping("/{submissionId}/validate") public ResponseEntity<ApiResponse<?>> validate(@PathVariable @Positive Long submissionId,@Valid @RequestBody ValidateSubmissionRequest r,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){var data=service.validateSubmission(submissionId,r,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Submission validation completed",trace,data));}
 @GetMapping("/{submissionId}") public ResponseEntity<ApiResponse<?>> get(@PathVariable @Positive Long submissionId,@AuthenticationPrincipal GatewayPrincipal p){var data=service.getSubmission(submissionId,banks(p));return ResponseUtil.ok(ApiResponse.ok("Submission retrieved",null,data));}
 @GetMapping public ResponseEntity<ApiResponse<?>> list(@RequestParam(required=false)Long sourceSystemId,@RequestParam(required=false)Long feedId,@RequestParam(required=false)String status,@RequestParam(required=false)LocalDate reportingPeriod,@RequestParam(defaultValue="0")@Min(0)int page,@RequestParam(defaultValue="20")@Min(1)@Max(100)int size,@RequestParam(defaultValue="id")String sortBy,@RequestParam(defaultValue="DESC")String sortDirection,@AuthenticationPrincipal GatewayPrincipal p){var data=service.listSubmissions(sourceSystemId,feedId,status,reportingPeriod,page,size,sortBy,sortDirection,banks(p));return ResponseUtil.ok(ApiResponse.ok("Submissions retrieved",null,data));}
 @DeleteMapping("/{submissionId}") public ResponseEntity<ApiResponse<?>> delete(@PathVariable @Positive Long submissionId,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){service.deleteSubmission(submissionId,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Submission deleted",trace,null));}
 @PostMapping("/{submissionId}/reprocess") public ResponseEntity<ApiResponse<?>> reprocess(@PathVariable @Positive Long submissionId,@RequestBody Map<String,Object> body,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){String reason=body==null||body.get("reprocessReason")==null?"":body.get("reprocessReason").toString();var data=service.reprocess(submissionId,reason,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Submission reprocessing completed",trace,data));}
 @PostMapping("/{submissionId}/submit") public ResponseEntity<ApiResponse<?>> submit(@PathVariable @Positive Long submissionId,@RequestBody(required=false)Map<String,Object> body,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){String remarks=body==null||body.get("remarks")==null?"":body.get("remarks").toString();var data=service.submitDq(submissionId,remarks,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Submission submitted for DQ",trace,data));}
 @GetMapping("/{submissionId}/download") public ResponseEntity<Resource> download(@PathVariable @Positive Long submissionId,@AuthenticationPrincipal GatewayPrincipal p){Resource r=service.downloadSubmission(submissionId,banks(p));return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"submission-"+submissionId+"\"").contentType(MediaType.APPLICATION_OCTET_STREAM).body(r);}
 @GetMapping("/{submissionId}/errors") public ResponseEntity<ApiResponse<?>> errors(@PathVariable @Positive Long submissionId,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size,@AuthenticationPrincipal GatewayPrincipal p){var data=service.submissionErrors(submissionId,page,size,banks(p));return ResponseUtil.ok(ApiResponse.ok("Submission errors retrieved",null,data));}
 @PostMapping(value="/bulk-upload",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public ResponseEntity<ApiResponse<?>> bulk(@RequestParam @Positive Long sourceSystemId,@RequestParam @Positive Long feedId,@RequestParam LocalDate reportingPeriod,@RequestParam("files")java.util.List<MultipartFile> files,@RequestParam(required=false)Map<String,Object> uploadFileMetadata,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){var r=new BulkUploadRequest(sourceSystemId,feedId,reportingPeriod,null,uploadFileMetadata);var data=service.bulkUpload(r,files,banks(p),trace);return ResponseUtil.success(ApiResponse.ok("Bulk upload accepted",trace,data));}
 @PostMapping("/{submissionId}/retry") public ResponseEntity<ApiResponse<?>> retry(@PathVariable @Positive Long submissionId,@RequestBody Map<String,Object> body,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){String reason=body==null||body.get("retryReason")==null?"":body.get("retryReason").toString();var data=service.retry(submissionId,reason,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Submission retry completed",trace,data));}
 @PostMapping("/{submissionId}/archive") public ResponseEntity<ApiResponse<?>> archive(@PathVariable @Positive Long submissionId,@RequestBody(required=false)Map<String,Object> body,@AuthenticationPrincipal GatewayPrincipal p,@RequestHeader(name="X-Correlation-Id",required=false)String trace){String remarks=body==null||body.get("archiveRemarks")==null?"":body.get("archiveRemarks").toString();var data=service.archive(submissionId,remarks,banks(p),trace);return ResponseUtil.ok(ApiResponse.ok("Submission archived",trace,data));}
 @GetMapping("/dashboard") public ResponseEntity<ApiResponse<?>> dashboard(@RequestParam(required=false)LocalDate reportingPeriod,@RequestParam(required=false)Long feedId,@AuthenticationPrincipal GatewayPrincipal p){var data=service.submissionDashboard(reportingPeriod,feedId,banks(p));return ResponseUtil.ok(ApiResponse.ok("Submission dashboard",null,data));}
}
