package com.baseltrack.client;
import com.baseltrack.config.FeignConfig;
import com.baseltrack.dto.request.AuditTrailRequest;
import com.baseltrack.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
/**
 * Integrates with configuration audit service operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates the outbound service contract and request behavior.
 */
@FeignClient(name="configuration-service",configuration=FeignConfig.class)
public interface ConfigurationAuditClient {
 @PostMapping("/internal/audit/events/{eventId}")
 ApiResponse<Object> accept(@PathVariable("eventId") String eventId,@RequestBody AuditTrailRequest request);
}
