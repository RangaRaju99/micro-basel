package com.baseltrack.config;

import static org.mockito.ArgumentMatchers.anyString;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

import com.baseltrack.entity.PasswordPolicy;
import com.baseltrack.entity.Bank;
import com.baseltrack.entity.Permission;
import com.baseltrack.entity.Role;
import com.baseltrack.entity.RolePermission;
import com.baseltrack.repository.BankRepository;
import com.baseltrack.repository.PasswordPolicyRepository;
import com.baseltrack.repository.PermissionRepository;
import com.baseltrack.repository.RolePermissionRepository;
import com.baseltrack.repository.RoleRepository;
import com.baseltrack.repository.UserBankAccessRepository;
import com.baseltrack.repository.UserRepository;
import com.baseltrack.repository.UserRoleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

class DevelopmentEmployeeSeederTest {
    @Test
    void doesNotChangeExistingEmployeeAccounts() throws Exception {
        UserRepository users = org.mockito.Mockito.mock(UserRepository.class);
        RoleRepository roles = org.mockito.Mockito.mock(RoleRepository.class);
        PermissionRepository permissions = org.mockito.Mockito.mock(PermissionRepository.class);
        UserRoleRepository userRoles = org.mockito.Mockito.mock(UserRoleRepository.class);
        RolePermissionRepository rolePermissions = org.mockito.Mockito.mock(RolePermissionRepository.class);
        BankRepository banks = org.mockito.Mockito.mock(BankRepository.class);
        UserBankAccessRepository bankAccess = org.mockito.Mockito.mock(UserBankAccessRepository.class);
        PasswordPolicyRepository policies = org.mockito.Mockito.mock(PasswordPolicyRepository.class);
        when(users.existsByUsername(anyString())).thenReturn(true);

        DevelopmentEmployeeSeeder seeder = new DevelopmentEmployeeSeeder(
                new ObjectMapper(), users, roles, permissions, userRoles, rolePermissions,
                banks, bankAccess, policies, new BCryptPasswordEncoder(),
                "", "", "");

        seeder.run(null);

        verify(users, times(11)).existsByUsername(anyString());
        verifyNoInteractions(roles, permissions, userRoles, rolePermissions, banks, bankAccess, policies);
    }

    @Test
    void doesNotModifyExistingRoleWhenPermissionsDifferFromApprovedMapping() {
        UserRepository users = org.mockito.Mockito.mock(UserRepository.class);
        RoleRepository roles = org.mockito.Mockito.mock(RoleRepository.class);
        PermissionRepository permissions = org.mockito.Mockito.mock(PermissionRepository.class);
        UserRoleRepository userRoles = org.mockito.Mockito.mock(UserRoleRepository.class);
        RolePermissionRepository rolePermissions = org.mockito.Mockito.mock(RolePermissionRepository.class);
        BankRepository banks = org.mockito.Mockito.mock(BankRepository.class);
        UserBankAccessRepository bankAccess = org.mockito.Mockito.mock(UserBankAccessRepository.class);
        PasswordPolicyRepository policies = org.mockito.Mockito.mock(PasswordPolicyRepository.class);
        when(users.existsByUsername(anyString())).thenAnswer(invocation ->
                !"EMP1002".equals(invocation.getArgument(0)));
        when(policies.findById(1L)).thenReturn(Optional.of(new PasswordPolicy()));

        Role existingRole = new Role();
        existingRole.setName("Regulatory Admin");
        when(roles.findByName("Regulatory Admin")).thenReturn(Optional.of(existingRole));

        Permission approvedPermission = new Permission();
        approvedPermission.setCode("APPROVED_PERMISSION");
        when(permissions.findByCode("APPROVED_PERMISSION")).thenReturn(Optional.of(approvedPermission));
        Bank approvedBank = new Bank();
        ReflectionTestUtils.setField(approvedBank, "id", 1L);
        when(banks.findByCode("DEMO001")).thenReturn(Optional.of(approvedBank));

        Permission assignedPermission = new Permission();
        assignedPermission.setCode("OTHER_PERMISSION");
        RolePermission existingMapping = new RolePermission();
        existingMapping.setPermissionId(42L);
        when(rolePermissions.findByRoleId(any())).thenReturn(List.of(existingMapping));
        when(permissions.findById(42L)).thenReturn(Optional.of(assignedPermission));

        DevelopmentEmployeeSeeder seeder = new DevelopmentEmployeeSeeder(
                new ObjectMapper(), users, roles, permissions, userRoles, rolePermissions,
                banks, bankAccess, policies, new BCryptPasswordEncoder(),
                "Dev-Only-Password-123",
                "{\"EMP1002\":{\"email\":\"employee@example.test\",\"bankCodes\":[\"DEMO001\"]}}",
                "{\"Regulatory Admin\":[\"APPROVED_PERMISSION\"]}");

        assertThrows(IllegalStateException.class, () -> seeder.run(null));

        verify(roles, never()).save(any(Role.class));
        verify(rolePermissions, never()).save(any(RolePermission.class));
        verify(users, never()).save(any());
        verify(userRoles, never()).save(any());
        verify(bankAccess, never()).save(any());
    }

    @Test
    void rejectsUnknownBankCodeBeforeCreatingRolesOrUsers() {
        UserRepository users = org.mockito.Mockito.mock(UserRepository.class);
        RoleRepository roles = org.mockito.Mockito.mock(RoleRepository.class);
        PermissionRepository permissions = org.mockito.Mockito.mock(PermissionRepository.class);
        UserRoleRepository userRoles = org.mockito.Mockito.mock(UserRoleRepository.class);
        RolePermissionRepository rolePermissions = org.mockito.Mockito.mock(RolePermissionRepository.class);
        BankRepository banks = org.mockito.Mockito.mock(BankRepository.class);
        UserBankAccessRepository bankAccess = org.mockito.Mockito.mock(UserBankAccessRepository.class);
        PasswordPolicyRepository policies = org.mockito.Mockito.mock(PasswordPolicyRepository.class);
        when(users.existsByUsername(anyString())).thenAnswer(invocation ->
                !"EMP1002".equals(invocation.getArgument(0)));
        when(policies.findById(1L)).thenReturn(Optional.of(new PasswordPolicy()));
        when(permissions.findByCode("APPROVED_PERMISSION")).thenReturn(Optional.of(new Permission()));
        when(banks.findByCode("UNKNOWN")).thenReturn(Optional.empty());

        DevelopmentEmployeeSeeder seeder = new DevelopmentEmployeeSeeder(
                new ObjectMapper(), users, roles, permissions, userRoles, rolePermissions,
                banks, bankAccess, policies, new BCryptPasswordEncoder(),
                "Dev-Only-Password-123",
                "{\"EMP1002\":{\"email\":\"employee@example.test\",\"bankCodes\":[\"UNKNOWN\"]}}",
                "{\"Regulatory Admin\":[\"APPROVED_PERMISSION\"]}");

        assertThrows(IllegalStateException.class, () -> seeder.run(null));

        verify(roles, never()).save(any(Role.class));
        verify(rolePermissions, never()).save(any(RolePermission.class));
        verify(users, never()).save(any());
        verify(userRoles, never()).save(any());
        verify(bankAccess, never()).save(any());
    }
}
