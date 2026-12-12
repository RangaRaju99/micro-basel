package com.baseltrack.dto.response;
import java.time.Instant;
public record CodeMasterResponse(Long codeId,String codeType,String codeValue,String codeDescription,String status,Instant createdAt,Instant updatedAt) {}
