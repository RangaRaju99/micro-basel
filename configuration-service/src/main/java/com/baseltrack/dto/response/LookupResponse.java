package com.baseltrack.dto.response;
import java.util.List;
public record LookupResponse(String lookupType,List<LookupItemResponse> lookupData) {
 public record LookupItemResponse(String code,String name,String status) {}
}
