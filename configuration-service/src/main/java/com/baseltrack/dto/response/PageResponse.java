package com.baseltrack.dto.response;
import java.util.List;
/**
 * Models page data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record PageResponse<T>(List<T> content,int page,int size,long totalElements,int totalPages,
 boolean first,boolean last) {}
