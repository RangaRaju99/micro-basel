package com.baseltrack.dto.response;
import java.util.List;
/**
 * Models page data exchanged by the application.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record PageResponse<T>(List<T> content,int page,int size,long totalElements,int totalPages,boolean first,boolean last){}
