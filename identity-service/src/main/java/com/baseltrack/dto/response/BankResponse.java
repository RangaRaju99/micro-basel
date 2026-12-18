package com.baseltrack.dto.response;
/**
 * Models bank data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record BankResponse(Long bankId,String bankCode,String bankName,String country,String status) {}
