package com.baseltrack.service.impl;

import com.baseltrack.dto.request.AuditExportRequest;
import com.baseltrack.dto.request.AuditTrailRequest;
import com.baseltrack.entity.AuditTrail;
import com.baseltrack.mapper.AuditTrailMapper;
import com.baseltrack.repository.AuditTrailRepository;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuditTrailServiceBehaviorTest {
    private final AuditTrailRepository repository = mock(AuditTrailRepository.class);
    private final AuditTrailMapper mapper = Mappers.getMapper(AuditTrailMapper.class);
    private final AuditTrailServiceImpl service = new AuditTrailServiceImpl(repository, mapper);

    @Test
    void createStoresActorValuesTraceAndNullableSnapshots() {
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.create(new AuditTrailRequest(
                "CONFIGURATION", "UPDATE", "SystemConfiguration", "17",
                Map.of("old", "value"), Map.of("new", "value")), 42L, "trace-audit");

        assertEquals("CONFIGURATION", result.moduleName());
        assertEquals(42L, result.actorUserId());
        var captor = org.mockito.ArgumentCaptor.forClass(AuditTrail.class);
        verify(repository).save(captor.capture());
        AuditTrail saved = captor.getValue();
        assertNotNull(saved.getEventId());
        assertEquals("{old=value}", saved.getOldValue());
        assertEquals("{new=value}", saved.getNewValue());
        assertEquals("trace-audit", saved.getTraceId());

        service.create(new AuditTrailRequest(
                "CONFIGURATION", "READ", "SystemConfiguration", "17", null, Map.of()), null, null);
        verify(repository, times(2)).save(any());
    }

    @Test
    void activityEndpointsApplyTheirOwnFiltersAndPaginate() {
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        AuditTrail matching = audit(1L, 42L, "7", "UPDATE", "SystemConfiguration", "17",
                start.plusSeconds(5));
        AuditTrail wrongUser = audit(2L, 43L, "7", "UPDATE", "SystemConfiguration", "17",
                start.plusSeconds(6));
        AuditTrail wrongModule = audit(3L, 42L, "8", "CREATE", "Role", "18",
                start.plusSeconds(7));
        when(repository.findAll(any(org.springframework.data.domain.Sort.class)))
                .thenReturn(List.of(matching, wrongUser, wrongModule));
        when(repository.findAll()).thenReturn(List.of(matching, wrongUser, wrongModule));

        var listed = service.list(42L, "7", "UPDATE", start, start.plusSeconds(10),
                0, 10, "createdAt", "DESC");
        var user = service.userActivity(42L, start, start.plusSeconds(10), 0, 10);
        var module = service.moduleActivity(7L, start, start.plusSeconds(10), 0, 10);
        var entity = service.entityActivity("SystemConfiguration", "17", 0, 1);
        var secondPage = service.entityActivity("SystemConfiguration", "17", 1, 1);

        assertEquals(1, listed.totalElements());
        assertEquals(2, user.totalElements());
        assertEquals(2, module.totalElements());
        assertEquals(2, entity.totalElements());
        assertEquals(1, entity.content().size());
        assertEquals(1, secondPage.content().size());
        assertFalse(secondPage.first());
        assertTrue(secondPage.last());
    }

    @Test
    void exportChoosesFileExtensionAndDashboardAggregatesActivity() {
        AuditTrail first = audit(1L, 42L, "CONFIGURATION", "UPDATE", "SystemConfiguration", "17",
                Instant.parse("2026-01-01T00:00:00Z"));
        AuditTrail second = audit(2L, 42L, "CONFIGURATION", "CREATE", "SystemConfiguration", "18",
                Instant.parse("2026-01-02T00:00:00Z"));
        AuditTrail third = audit(3L, 43L, "IDENTITY", "LOGIN", "User", "43",
                Instant.parse("2026-01-03T00:00:00Z"));
        when(repository.findAll()).thenReturn(List.of(first, second, third));

        assertTrue(service.export(new AuditExportRequest("EXCEL", null, null, null), "trace").fileName()
                .endsWith(".xlsx"));
        assertTrue(service.export(new AuditExportRequest("PDF", null, null, null), "trace").fileName()
                .endsWith(".pdf"));
        assertTrue(service.export(new AuditExportRequest("CSV", null, null, null), "trace").fileName()
                .endsWith(".csv"));

        var dashboard = service.dashboard(null, null);
        assertEquals(3, dashboard.totalEvents());
        assertEquals(2, dashboard.userActivities().stream()
                .filter(item -> "42".equals(item.actorUserId())).findFirst().orElseThrow().eventCount());
        assertEquals(2, dashboard.moduleActivities().stream()
                .filter(item -> "CONFIGURATION".equals(item.module())).findFirst().orElseThrow().eventCount());
        assertEquals(3, dashboard.recentEvents().size());
    }

    private static AuditTrail audit(
            Long id, Long actor, String module, String action, String entity, String entityId, Instant createdAt) {
        AuditTrail audit = new AuditTrail();
        ReflectionTestUtils.setField(audit, "id", id);
        audit.setActorUserId(actor);
        audit.setModule(module);
        audit.setAction(action);
        audit.setEntityName(entity);
        audit.setEntityId(entityId);
        ReflectionTestUtils.setField(audit, "createdAt", createdAt);
        return audit;
    }
}
