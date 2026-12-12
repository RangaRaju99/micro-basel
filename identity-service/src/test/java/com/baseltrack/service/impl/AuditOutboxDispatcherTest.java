package com.baseltrack.service.impl;
import com.baseltrack.client.ConfigurationAuditClient;
import com.baseltrack.entity.AuditOutbox;
import com.baseltrack.repository.AuditOutboxRepository;
import com.baseltrack.response.ApiResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.ArgumentMatchers.*;import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class AuditOutboxDispatcherTest {
 @Mock AuditOutboxRepository repository;@Mock ConfigurationAuditClient client;
 @Test void acknowledgesDeliveryAndMarksDelivered(){AuditOutbox event=new AuditOutbox(1L,"CREATE","USER","10","trace");when(repository.findTop50ByStatusInAndNextAttemptAtLessThanEqual(anyList(),any(Instant.class))).thenReturn(List.of(event));when(client.accept(anyString(),any())).thenReturn(ApiResponse.ok("accepted","trace",Map.of()));AuditOutboxDispatcher dispatcher=dispatcher(true);dispatcher.dispatch();assertEquals("DELIVERED",event.getStatus());assertNotNull(event.getDeliveredAt());verify(repository,atLeastOnce()).save(event);}
 @Test void disabledDispatcherDoesNothing(){AuditOutboxDispatcher dispatcher=dispatcher(false);dispatcher.dispatch();verify(repository,never()).findTop50ByStatusInAndNextAttemptAtLessThanEqual(anyList(),any(Instant.class));}
 @Test void retryFailureRemainsObservable(){AuditOutbox event=new AuditOutbox(1L,"CREATE","USER","10","trace");when(repository.findTop50ByStatusInAndNextAttemptAtLessThanEqual(anyList(),any(Instant.class))).thenReturn(List.of(event));when(client.accept(anyString(),any())).thenThrow(new IllegalStateException("offline"));AuditOutboxDispatcher dispatcher=dispatcher(true);dispatcher.dispatch();assertEquals("RETRY_PENDING",event.getStatus());assertNotNull(event.getLastErrorCode()); }
 private AuditOutboxDispatcher dispatcher(boolean enabled){return new AuditOutboxDispatcher(repository,client,enabled,50,CircuitBreaker.ofDefaults("test-audit"),Retry.ofDefaults("test-audit"));}
}
