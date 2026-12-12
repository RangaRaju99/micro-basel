package com.baseltrack.service.impl;
import com.baseltrack.client.ConfigurationAuditClient;
import com.baseltrack.dto.request.AuditTrailRequest;
import com.baseltrack.entity.AuditOutbox;
import com.baseltrack.repository.AuditOutboxRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Component
public class AuditOutboxDispatcher {
 private static final Logger log = LoggerFactory.getLogger(AuditOutboxDispatcher.class);
 private final AuditOutboxRepository repository;
 private final ConfigurationAuditClient client;
 private final boolean enabled;
 private final int batchSize;
 private final CircuitBreaker circuitBreaker;
 private final Retry retry;
 public AuditOutboxDispatcher(AuditOutboxRepository repository,ConfigurationAuditClient client,@Value("${app.outbox.enabled:false}")boolean enabled,@Value("${app.outbox.batch-size:50}")int batchSize,@Qualifier("identityConfigurationAuditCircuitBreaker")CircuitBreaker circuitBreaker,Retry retry){this.repository=repository;this.client=client;this.enabled=enabled;this.batchSize=batchSize;this.circuitBreaker=circuitBreaker;this.retry=retry;}
 @Scheduled(fixedDelayString="${app.outbox.poll-interval-ms:5000}")
 public void dispatch(){if(!enabled)return;List<AuditOutbox> events=repository.findTop50ByStatusInAndNextAttemptAtLessThanEqual(List.of("PENDING","RETRY_PENDING"),Instant.now()); for(AuditOutbox event:events.stream().limit(batchSize).toList()){if(event.getAttemptCount()>=5){event.setStatus("FAILED");event.setLastErrorCode("RETRY_LIMIT");repository.save(event);continue;}event.setStatus("PROCESSING");event.incrementAttempt();repository.saveAndFlush(event);try{AuditTrailRequest request=new AuditTrailRequest(event.getEntityName(),event.getAction(),event.getEntityName(),event.getEntityId(),Map.of(),Map.of());Supplier<com.baseltrack.response.ApiResponse<Object>> delivery=()->client.accept(event.getEventId().toString(),request);var ack=Retry.decorateSupplier(retry,CircuitBreaker.decorateSupplier(circuitBreaker,delivery)).get();if(ack==null||!ack.isSuccess())throw new IllegalStateException("Configuration audit receiver did not acknowledge");event.setStatus("DELIVERED");event.setDeliveredAt(Instant.now());event.setLastErrorCode(null);repository.save(event);}catch(RuntimeException e){event.setStatus("RETRY_PENDING");event.setLastErrorCode(e.getClass().getSimpleName());repository.save(event);log.warn("Audit outbox delivery failed for event {} ({})",event.getEventId(),e.getClass().getSimpleName());}}}
}
