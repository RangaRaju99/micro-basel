package com.baseltrack.service.impl;

import com.baseltrack.dto.request.RegulatoryCommandRequest;
import com.baseltrack.entity.RegulatoryRecord;
import com.baseltrack.repository.RegulatoryRecordRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Mockito unit tests for persistence, retrieval, deletion, and error behavior. */
@ExtendWith(MockitoExtension.class)
class RegulatoryOperationServiceImplTest {
    @Mock private RegulatoryRecordRepository repository;
    private RegulatoryOperationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new RegulatoryOperationServiceImpl(repository, new ObjectMapper());
    }

    @Test
    void stateChangingOperationPersistsAuditRecord() {
        when(repository.save(any())).thenAnswer(invocation -> {
            RegulatoryRecord record = invocation.getArgument(0);
            record.setId(101L);
            return record;
        });
        var result = service.execute("POST", "/api/resources", Map.of(), Map.of(),
                new RegulatoryCommandRequest("approved", Map.of("bankId", 1)),
                "admin", "correlation-1");
        assertTrue(result.isSuccess());
        ArgumentCaptor<RegulatoryRecord> captor = ArgumentCaptor.forClass(RegulatoryRecord.class);
        verify(repository).save(captor.capture());
        assertEquals("resources", captor.getValue().getResourceType());
        assertEquals("COMPLETED", captor.getValue().getStatus());
    }

    @Test
    void listOperationReturnsOwnedRecords() {
        when(repository.findByResourceTypeOrderByCreatedAtDesc("resources")).thenReturn(List.of());
        var result = service.execute("GET", "/api/resources", Map.of(), Map.of(), null,
                "auditor", "correlation-2");
        assertTrue(result.isSuccess());
        verify(repository).findByResourceTypeOrderByCreatedAtDesc("resources");
    }

    @Test
    void missingRecordProducesNotFoundException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () ->
                service.execute("GET", "/api/resources/{id}", Map.of("id", "99"),
                        Map.of(), null, "auditor", "correlation-3"));
    }

    @Test
    void deleteRemovesExistingRecord() {
        when(repository.existsById(9L)).thenReturn(true);
        service.execute("DELETE", "/api/resources/{id}", Map.of("id", "9"),
                Map.of(), null, "admin", "correlation-4");
        verify(repository).deleteById(9L);
    }

    @Test
    void deleteMissingRecordProducesNotFoundException() {
        when(repository.existsById(9L)).thenReturn(false);
        assertThrows(java.util.NoSuchElementException.class, () ->
                service.execute("DELETE", "/api/resources/{id}", Map.of("id", "9"),
                        Map.of(), null, "admin", "correlation-5"));
    }
}
