package com.baseltrack.dto.response;
import java.util.List;
/**
 * Models lookup data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record LookupResponse(String lookupType,List<LookupItemResponse> lookupData) {
  /**
  * Models lookup item data exchanged by the application.
  *
  * Module: Configuration & Audit Service
  *
  * Module Owner(s): Lakshmi
  *
  * Responsibilities:
  * - Defines the data shape and validation boundary for this contract.
  */
 public record LookupItemResponse(String code,String name,String status) {}
}
