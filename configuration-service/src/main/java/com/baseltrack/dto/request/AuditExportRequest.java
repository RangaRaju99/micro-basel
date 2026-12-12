package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.Map;
public record AuditExportRequest(@NotBlank @Pattern(regexp="CSV|EXCEL|PDF") String exportFormat,
 Instant fromDate,Instant toDate,Map<String,String> filters) {}
