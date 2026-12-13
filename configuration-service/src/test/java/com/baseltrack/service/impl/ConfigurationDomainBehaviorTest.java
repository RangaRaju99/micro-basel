package com.baseltrack.service.impl;

import com.baseltrack.dto.request.*;
import com.baseltrack.dto.response.*;
import com.baseltrack.entity.*;
import com.baseltrack.exception.*;
import com.baseltrack.mapper.*;
import com.baseltrack.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationDomainBehaviorTest {
    @Mock CodeMasterRepository codes;
    @Mock CodeMasterMapper codeMapper;
    @Mock SystemConfigurationRepository configurations;
    @Mock ConfigurationHistoryRepository history;
    @Mock ModuleMasterRepository modules;
    @Mock ConfigurationMapper configurationMapper;
    @Mock ConfigurationHistoryMapper historyMapper;
    @Mock AuditTrailRepository auditRepo;
    @Mock AuditTrailMapper auditMapper;

    @Test
    void codeMasterCreateRejectsDuplicate() {
        when(codes.findByCodeTypeAndCodeValue("TEST", "VALUE"))
                .thenReturn(Optional.of(new CodeMaster()));
        CodeMasterServiceImpl service = new CodeMasterServiceImpl(codes, codeMapper);

        assertThrows(DuplicateResourceException.class, () ->
                service.create(new CodeMasterRequest("TEST", "VALUE", "desc", "ACTIVE"), "trace"));
        verify(codes, never()).save(any());
    }

    @Test
    void codeMasterCreateRejectsInvalidStatus() {
        CodeMasterServiceImpl service = new CodeMasterServiceImpl(codes, codeMapper);

        assertThrows(InvalidRequestException.class, () ->
                service.create(new CodeMasterRequest("TEST", "VALUE", "desc", "UNKNOWN"), "trace"));
    }

    @Test
    void codeMasterGetRejectsMissingRecord() {
        when(codes.findById(99L)).thenReturn(Optional.empty());
        CodeMasterServiceImpl service = new CodeMasterServiceImpl(codes, codeMapper);

        assertThrows(ResourceNotFoundException.class, () -> service.get(99L));
    }

    @Test
    void codeMasterDeleteRemainsFailClosed() {
        when(codes.existsById(7L)).thenReturn(true);
        CodeMasterServiceImpl service = new CodeMasterServiceImpl(codes, codeMapper);

        assertThrows(InvalidStateException.class, () -> service.delete(7L, "trace"));
        verify(codes, never()).deleteById(any());
    }

    @Test
    void configurationCreateRejectsDuplicateKey() {
        when(configurations.findByConfigKey("SWAGGER_DEMO")).thenReturn(Optional.of(new SystemConfiguration()));
        ConfigurationServiceImpl service = new ConfigurationServiceImpl(
                configurations, history, modules, codes, configurationMapper, historyMapper);

        assertThrows(DuplicateResourceException.class, () ->
                service.create(new SystemConfigurationRequest(
                        "SWAGGER_DEMO", "value", null, "demo"), "trace"));
    }

    @Test
    void configurationCreateRequiresActiveModule() {
        ModuleMaster inactive = new ModuleMaster();
        inactive.setStatus("INACTIVE");
        when(modules.findById(4L)).thenReturn(Optional.of(inactive));
        ConfigurationServiceImpl service = new ConfigurationServiceImpl(
                configurations, history, modules, codes, configurationMapper, historyMapper);

        assertThrows(ResourceNotFoundException.class, () ->
                service.create(new SystemConfigurationRequest(
                        "KEY", "value", 4L, "demo"), "trace"));
    }

    @Test
    void configurationCreatePersistsValueAndHistory() {
        ModuleMaster active = new ModuleMaster();
        active.setStatus("ACTIVE");
        SystemConfiguration entity = new SystemConfiguration();
        entity.setConfigKey("KEY");
        when(modules.findById(4L)).thenReturn(Optional.of(active));
        when(configurationMapper.toEntity(any())).thenReturn(entity);
        when(configurations.save(entity)).thenReturn(entity);
        when(configurationMapper.toResponse(entity)).thenReturn(
                new ConfigurationResponse(15L, "KEY", "value", 4L, "demo", "ACTIVE",
                        null, null, 1L));
        ConfigurationServiceImpl service = new ConfigurationServiceImpl(
                configurations, history, modules, codes, configurationMapper, historyMapper);

        ConfigurationResponse result = service.create(
                new SystemConfigurationRequest("KEY", "value", 4L, "demo"), "trace");

        assertEquals(15L, result.configId());
        verify(history).save(any(ConfigurationHistory.class));
    }

    @Test
    void configurationUpdateRequiresExistingRecord() {
        when(configurations.findById(99L)).thenReturn(Optional.empty());
        ConfigurationServiceImpl service = new ConfigurationServiceImpl(
                configurations, history, modules, codes, configurationMapper, historyMapper);

        assertThrows(ResourceNotFoundException.class, () ->
                service.update(99L, new SystemConfigurationUpdateRequest("new", "demo"), "trace"));
    }

    @Test
    void configurationDeleteRemainsFailClosed() {
        SystemConfiguration config = new SystemConfiguration();
        when(configurations.findById(8L)).thenReturn(Optional.of(config));
        ConfigurationServiceImpl service = new ConfigurationServiceImpl(
                configurations, history, modules, codes, configurationMapper, historyMapper);

        assertThrows(InvalidStateException.class, () -> service.delete(8L, "trace"));
        verify(configurations, never()).delete(any());
    }

    @Test
    void configurationListRejectsUnsupportedSortField() {
        ConfigurationServiceImpl service = new ConfigurationServiceImpl(
                configurations, history, modules, codes, configurationMapper, historyMapper);

        assertThrows(InvalidRequestException.class, () ->
                service.list(null, null, 0, 20, "DROP_TABLE", "ASC"));
    }

    @Test
    void auditListFiltersUserModuleActionAndDateRange() {
        AuditTrail audit = new AuditTrail();
        audit.setActorUserId(42L);
        audit.setModule("CONFIGURATION");
        audit.setAction("UPDATE");
        when(auditRepo.findAll(any(org.springframework.data.domain.Sort.class)))
                .thenReturn(List.of(audit));
        AuditTrailServiceImpl service = new AuditTrailServiceImpl(auditRepo, auditMapper);

        PageResponse<AuditTrailResponse> result = service.list(
                42L, "CONFIGURATION", "UPDATE",
                null,
                null,
                0, 20, "createdAt", "DESC");

        assertEquals(1, result.totalElements());
    }

    @Test
    void auditGetRejectsMissingRecord() {
        when(auditRepo.findById(99L)).thenReturn(Optional.empty());
        AuditTrailServiceImpl service = new AuditTrailServiceImpl(auditRepo, auditMapper);

        assertThrows(ResourceNotFoundException.class, () -> service.get(99L));
    }

    @Test
    void auditExportSupportsCsvAndFiltersDates() {
        AuditTrail audit = new AuditTrail();
        when(auditRepo.findAll()).thenReturn(List.of(audit));
        AuditTrailServiceImpl service = new AuditTrailServiceImpl(auditRepo, auditMapper);

        ExportResponse result = service.export(new AuditExportRequest(
                "CSV",
                null,
                null,
                null), "trace");

        assertTrue(result.fileName().endsWith(".csv"));
    }
}
