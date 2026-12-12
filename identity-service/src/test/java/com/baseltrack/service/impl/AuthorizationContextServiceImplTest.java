package com.baseltrack.service.impl;

import com.baseltrack.entity.Permission;
import com.baseltrack.entity.Role;
import com.baseltrack.entity.RolePermission;
import com.baseltrack.entity.UserRole;
import com.baseltrack.repository.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AuthorizationContextServiceImplTest {
    @Test
    void excludesInactivePermissionsFromIssuedAuthorizationContext() {
        UserRole assignment = new UserRole();
        assignment.setRoleId(7L);
        Role role = mock(Role.class);
        when(role.getId()).thenReturn(7L);
        when(role.getName()).thenReturn("Analyst");

        RolePermission activeMapping = mapping(101L);
        RolePermission inactiveMapping = mapping(102L);
        Permission active = new Permission();
        active.setCode("CALCULATION_READ");
        Permission inactive = new Permission();
        inactive.setCode("REPORT_UPDATE");
        inactive.setStatus("INACTIVE");

        UserRoleRepository userRoles = mock(UserRoleRepository.class);
        RoleRepository roles = mock(RoleRepository.class);
        RolePermissionRepository rolePermissions = mock(RolePermissionRepository.class);
        PermissionRepository permissions = mock(PermissionRepository.class);
        UserBankAccessRepository bankAccess = mock(UserBankAccessRepository.class);
        BankRepository banks = mock(BankRepository.class);
        when(userRoles.findByUserId(11L)).thenReturn(List.of(assignment));
        when(roles.findById(7L)).thenReturn(Optional.of(role));
        when(rolePermissions.findByRoleId(7L)).thenReturn(List.of(activeMapping, inactiveMapping));
        when(permissions.findById(101L)).thenReturn(Optional.of(active));
        when(permissions.findById(102L)).thenReturn(Optional.of(inactive));
        when(bankAccess.findByUserId(11L)).thenReturn(List.of());

        var context = new AuthorizationContextServiceImpl(
                userRoles, roles, rolePermissions, permissions, bankAccess, banks).forUser(11L);

        assertEquals(List.of("CALCULATION_READ"), context.permissions());
    }

    private RolePermission mapping(Long permissionId) {
        RolePermission mapping = new RolePermission();
        mapping.setPermissionId(permissionId);
        return mapping;
    }
}
