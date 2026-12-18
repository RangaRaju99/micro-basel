package com.baseltrack.dto.response;
/**
 * Models data feed data exchanged by the application.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record DataFeedResponse(Long id,String code,String name,Long sourceSystemId,String feedType,String fileFormat,String status){}
