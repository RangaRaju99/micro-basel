package com.baseltrack.mapper;

import com.baseltrack.dto.request.CodeMasterUpdateRequest;
import com.baseltrack.dto.request.SystemConfigurationUpdateRequest;
import com.baseltrack.entity.CodeMaster;
import com.baseltrack.entity.ConfigurationHistory;
import com.baseltrack.entity.SystemConfiguration;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigurationMappersTest {
    private final CodeMasterMapper codeMasterMapper = new CodeMasterMapperImpl();
    private final ModuleMapper moduleMapper = new ModuleMapperImpl();
    private final ConfigurationMapper configurationMapper = new ConfigurationMapperImpl();
    private final ConfigurationHistoryMapper historyMapper = new ConfigurationHistoryMapperImpl();
    private final AuditTrailMapper auditTrailMapper = new AuditTrailMapperImpl();

    @Test
    void mapsCodeMasterFieldsAndProtectsImmutableValuesDuringUpdate() {
        CodeMaster entity = new CodeMaster();
        entity.setCodeType("COUNTRY");
        entity.setCodeValue("CA");
        entity.setDescription("Canada");
        Instant originalCreatedAt = entity.getCreatedAt();

        var response = codeMasterMapper.toResponse(entity);
        codeMasterMapper.update(new CodeMasterUpdateRequest("US", "United States", "ACTIVE"), entity);

        assertEquals("COUNTRY", response.codeType());
        assertEquals("Canada", response.codeDescription());
        assertEquals("COUNTRY", entity.getCodeType());
        assertEquals(originalCreatedAt, entity.getCreatedAt());
        assertEquals("US", entity.getCodeValue());
        assertEquals("United States", entity.getDescription());
    }

    @Test
    void mapsModuleAndKeepsItsCodeOutOfUpdateMapping() {
        var entity = moduleMapper.toEntity(
                new com.baseltrack.dto.request.ModuleRequest("RISK", "Risk", "Risk functions", "ACTIVE"));

        moduleMapper.update(
                new com.baseltrack.dto.request.ModuleUpdateRequest("Risk operations", "Updated", "INACTIVE"),
                entity);

        assertEquals("RISK", entity.getCode());
        assertEquals("Risk operations", entity.getName());
        assertEquals("INACTIVE", entity.getStatus());
        assertEquals("Risk operations", moduleMapper.toResponse(entity).moduleName());
    }

    @Test
    void configurationUpdateCannotChangeKeyModuleOrVersion() {
        SystemConfiguration entity = new SystemConfiguration();
        entity.setConfigKey("FILE_UPLOAD_MAX_SIZE");
        entity.setModuleId(7L);
        entity.setConfigValue("10");

        configurationMapper.update(new SystemConfigurationUpdateRequest("20", "Updated"), entity);

        assertEquals("FILE_UPLOAD_MAX_SIZE", entity.getConfigKey());
        assertEquals(7L, entity.getModuleId());
        assertEquals("20", entity.getConfigValue());
        assertEquals("Updated", entity.getDescription());
        assertEquals(1L, configurationMapper.toResponse(entity).version());
    }

    @Test
    void mapsHistoryAndAuditResponsesToPublicNames() {
        ConfigurationHistory history = new ConfigurationHistory();
        history.setConfigurationId(3L);
        history.setOldValue("old");
        history.setNewValue("new");
        history.setChangedBy("operator");

        var historyResponse = historyMapper.toResponse(history);

        assertEquals("old", historyResponse.previousValue());
        assertEquals("new", historyResponse.newValue());
        assertEquals("UPDATE", historyResponse.action());

        var auditResponse = auditTrailMapper.toResponse(new com.baseltrack.entity.AuditTrail());
        assertEquals(null, auditResponse.auditId());
        assertEquals(null, auditResponse.moduleName());
    }
}
