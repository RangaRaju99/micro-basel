package com.baseltrack.service.impl;

import com.baseltrack.dto.request.RoleRequest;
import com.baseltrack.entity.Permission;
import com.baseltrack.entity.Role;
import com.baseltrack.exception.InvalidStateException;
import com.baseltrack.repository.*;
import com.baseltrack.service.AuditService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RoleServiceImplTest {
    @Test
    void cannotAssignInactiveLegacyPermission() {
        RoleRepository roles = mock(RoleRepository.class);
        PermissionRepository permissions = mock(PermissionRepository.class);
        RolePermissionRepository mappings = mock(RolePermissionRepository.class);
        Role mockRole = mock(Role.class);
        when(mockRole.getId()).thenReturn(7L);
        when(roles.findByName("Analyst")).thenReturn(Optional.empty());
        when(roles.save(any(Role.class))).thenReturn(mockRole);
        Permission inactive = new Permission();
        inactive.setCode("REPORT_UPDATE");
        inactive.setStatus("INACTIVE");
        when(permissions.findByCode("REPORT_UPDATE")).thenReturn(Optional.of(inactive));

        RoleServiceImpl service = new RoleServiceImpl(
                roles, permissions, mappings, mock(UserRoleRepository.class),
                mock(UserSessionRepository.class), mock(RefreshTokenRepository.class), mock(AuditService.class));

        assertThrows(InvalidStateException.class, () -> service.create(
                new RoleRequest("Analyst", null, List.of("REPORT_UPDATE")), "trace"));
        verify(mappings, never()).save(any());
    }
}
