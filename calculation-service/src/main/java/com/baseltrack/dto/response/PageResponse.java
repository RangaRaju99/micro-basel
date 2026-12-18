package com.baseltrack.dto.response;
import java.util.List;
/**
 * Models page data exchanged by the application.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record PageResponse<T>(List<T> content,int page,int size,long totalElements,int totalPages,boolean first,boolean last){}
