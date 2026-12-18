package com.baseltrack.service.impl;
import com.baseltrack.client.ConfigurationAuditClient;
import com.baseltrack.dto.request.AuditTrailRequest;
import com.baseltrack.entity.AuditOutbox;
import com.baseltrack.repository.AuditOutboxRepository;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.springframework.beans.factory.annotation.Qualifier;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Defines or coordinates audit outbox dispatcher business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
@Component
@Slf4j
public class AuditOutboxDispatcher {
 private final AuditOutboxRepository repository;
 private final ConfigurationAuditClient client;
 private final boolean enabled;
 private final int batchSize;
 private final CircuitBreaker circuitBreaker;
 private final Retry retry;
 public AuditOutboxDispatcher(AuditOutboxRepository repository,ConfigurationAuditClient client,@Value("${app.outbox.enabled:false}")boolean enabled,@Value("${app.outbox.batch-size:50}")int batchSize,@Qualifier("identityConfigurationAuditCircuitBreaker")CircuitBreaker circuitBreaker,Retry retry){this.repository=repository;this.client=client;this.enabled=enabled;this.batchSize=batchSize;this.circuitBreaker=circuitBreaker;this.retry=retry;}
 @Scheduled(fixedDelayString="${app.outbox.poll-interval-ms:5000}")
 public void dispatch() {
  if (!enabled) return;
  Map<String, String> previousMdc = MDC.getCopyOfContextMap();
  String jobId = UUID.randomUUID().toString();
  MDC.put("traceId", jobId);
  MDC.put("jobId", jobId);
  MDC.put("employeeId", "SYSTEM");
  long startedAt = System.nanoTime();
  int processed = 0;
  int delivered = 0;
  int failed = 0;
  log.debug("SCHEDULED_JOB_STARTED job=audit-outbox");
  try {
   List<AuditOutbox> events = repository.findTop50ByStatusInAndNextAttemptAtLessThanEqual(
           List.of("PENDING", "RETRY_PENDING"), Instant.now());
   for (AuditOutbox event : events.stream().limit(batchSize).toList()) {
    processed++;
    if (event.getAttemptCount() >= 5) {
     event.setStatus("FAILED");
     event.setLastErrorCode("RETRY_LIMIT");
     repository.save(event);
     failed++;
     continue;
    }
    event.setStatus("PROCESSING");
    event.incrementAttempt();
    repository.saveAndFlush(event);
    try {
     AuditTrailRequest request = new AuditTrailRequest(event.getEntityName(), event.getAction(),
             event.getEntityName(), event.getEntityId(), Map.of(), Map.of());
     Supplier<com.baseltrack.response.ApiResponse<Object>> delivery =
             () -> client.accept(event.getEventId().toString(), request);
     var acknowledgement = Retry.decorateSupplier(
             retry, CircuitBreaker.decorateSupplier(circuitBreaker, delivery)).get();
     if (acknowledgement == null || !acknowledgement.isSuccess()) {
      throw new IllegalStateException("Configuration audit receiver did not acknowledge");
     }
     event.setStatus("DELIVERED");
     event.setDeliveredAt(Instant.now());
     event.setLastErrorCode(null);
     repository.save(event);
     delivered++;
    } catch (RuntimeException exception) {
     event.setStatus("RETRY_PENDING");
     event.setLastErrorCode(exception.getClass().getSimpleName());
     repository.save(event);
     failed++;
     log.warn("AUDIT_OUTBOX_DELIVERY_FAILED eventId={} errorType={}",
             event.getEventId(), exception.getClass().getSimpleName());
    }
   }
   if (processed > 0) {
    log.info("SCHEDULED_JOB_COMPLETED job=audit-outbox processed={} delivered={} failed={} durationMs={}",
            processed, delivered, failed, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
   } else {
    log.debug("SCHEDULED_JOB_COMPLETED job=audit-outbox processed=0 durationMs={}",
            TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
   }
  } catch (RuntimeException exception) {
   log.error("SCHEDULED_JOB_FAILED job=audit-outbox processed={} delivered={} failed={}",
           processed, delivered, failed, exception);
   throw exception;
  } finally {
   if (previousMdc == null) {
    MDC.clear();
   } else {
    MDC.setContextMap(previousMdc);
   }
  }
 }
}
