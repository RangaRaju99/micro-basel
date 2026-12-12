package com.baseltrack.dto.response;
import java.time.Instant;
public record ExportResponse(String fileName,String contentType,long fileSize,
 String storageReference,Instant generatedAt) {}
