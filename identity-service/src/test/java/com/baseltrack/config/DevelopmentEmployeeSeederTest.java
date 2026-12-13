package com.baseltrack.config;

import static org.mockito.ArgumentMatchers.anyString;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import com.baseltrack.entity.UserRole;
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
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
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
                "", "", "", "", false);

        seeder.run(new DefaultApplicationArguments());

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
                "{\"EMP1002\":{\"email\":\"emp1002@example.invalid\",\"bankCodes\":[\"DEMO001\"]}}",
                approvedRolePermissions(),
                approvedBanks(),
                false);

        assertThrows(IllegalStateException.class, () -> seeder.run(approvedArguments()));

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
                "{\"EMP1002\":{\"email\":\"emp1002@example.invalid\",\"bankCodes\":[\"UNKNOWN\"]}}",
                approvedRolePermissions(),
                approvedBanks(),
                false);

        assertThrows(IllegalStateException.class, () -> seeder.run(approvedArguments()));

        verify(roles, never()).save(any(Role.class));
        verify(rolePermissions, never()).save(any(RolePermission.class));
        verify(users, never()).save(any());
        verify(userRoles, never()).save(any());
        verify(bankAccess, never()).save(any());
    }

    @Test
    void requiresDedicatedApprovalForAnyDatabaseMutation() {
        UserRepository users = org.mockito.Mockito.mock(UserRepository.class);
        when(users.existsByUsername(anyString())).thenReturn(false);
        DevelopmentEmployeeSeeder seeder = new DevelopmentEmployeeSeeder(
                new ObjectMapper(),
                users,
                org.mockito.Mockito.mock(RoleRepository.class),
                org.mockito.Mockito.mock(PermissionRepository.class),
                org.mockito.Mockito.mock(UserRoleRepository.class),
                org.mockito.Mockito.mock(RolePermissionRepository.class),
                org.mockito.Mockito.mock(BankRepository.class),
                org.mockito.Mockito.mock(UserBankAccessRepository.class),
                org.mockito.Mockito.mock(PasswordPolicyRepository.class),
                new BCryptPasswordEncoder(),
                "",
                "",
                "",
                "",
                false);

        IllegalStateException failure = assertThrows(
                IllegalStateException.class,
                () -> seeder.run(new DefaultApplicationArguments()));

        org.junit.jupiter.api.Assertions.assertTrue(
                failure.getMessage().contains("dedicated approved bootstrap command"));
        verify(users, never()).save(any());
    }

    @Test
    void validatesCompleteProposalWithoutWritingDatabaseRows() {
        UserRepository users = org.mockito.Mockito.mock(UserRepository.class);
        RoleRepository roles = org.mockito.Mockito.mock(RoleRepository.class);
        PermissionRepository permissions = org.mockito.Mockito.mock(PermissionRepository.class);
        UserRoleRepository userRoles = org.mockito.Mockito.mock(UserRoleRepository.class);
        RolePermissionRepository rolePermissions = org.mockito.Mockito.mock(RolePermissionRepository.class);
        BankRepository banks = org.mockito.Mockito.mock(BankRepository.class);
        UserBankAccessRepository bankAccess = org.mockito.Mockito.mock(UserBankAccessRepository.class);
        PasswordPolicyRepository policies = org.mockito.Mockito.mock(PasswordPolicyRepository.class);
        Permission permission = new Permission();
        permission.setCode("APPROVED_PERMISSION");
        when(users.existsByUsername(anyString())).thenReturn(false);
        when(users.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(policies.findById(1L)).thenReturn(Optional.of(new PasswordPolicy()));
        when(permissions.findByCode("APPROVED_PERMISSION")).thenReturn(Optional.of(permission));
        when(permissions.findAll()).thenReturn(List.of(permission));
        when(banks.findByCode(anyString())).thenReturn(Optional.empty());

        DevelopmentEmployeeSeeder seeder = new DevelopmentEmployeeSeeder(
                new ObjectMapper(), users, roles, permissions, userRoles, rolePermissions,
                banks, bankAccess, policies, new BCryptPasswordEncoder(),
                "Dev-Only-Password-123",
                allEmployees(),
                approvedRolePermissions(),
                approvedBanks(),
                true);

        seeder.run(new DefaultApplicationArguments());

        verify(banks, never()).save(any(Bank.class));
        verify(roles, never()).save(any(Role.class));
        verify(rolePermissions, never()).save(any(RolePermission.class));
        verify(users, never()).save(any());
        verify(userRoles, never()).save(any());
        verify(bankAccess, never()).save(any());
    }

    @Test
    void approvedBootstrapPersistsValidatedBanksRolesEmployeesAndAccessMappings() throws Exception {
        UserRepository users = org.mockito.Mockito.mock(UserRepository.class);
        RoleRepository roles = org.mockito.Mockito.mock(RoleRepository.class);
        PermissionRepository permissions = org.mockito.Mockito.mock(PermissionRepository.class);
        UserRoleRepository userRoles = org.mockito.Mockito.mock(UserRoleRepository.class);
        RolePermissionRepository rolePermissions = org.mockito.Mockito.mock(RolePermissionRepository.class);
        BankRepository banks = org.mockito.Mockito.mock(BankRepository.class);
        UserBankAccessRepository bankAccess = org.mockito.Mockito.mock(UserBankAccessRepository.class);
        PasswordPolicyRepository policies = org.mockito.Mockito.mock(PasswordPolicyRepository.class);
        AtomicLong ids = new AtomicLong();
        PasswordPolicy policy = new PasswordPolicy();
        Permission permission = new Permission();
        permission.setCode("APPROVED_PERMISSION");
        permission.setStatus("ACTIVE");
        ReflectionTestUtils.setField(permission, "id", 1L);

        when(policies.findById(1L)).thenReturn(Optional.of(policy));
        when(permissions.findByCode("APPROVED_PERMISSION")).thenReturn(Optional.of(permission));
        when(permissions.findAll()).thenReturn(List.of(permission));
        when(banks.findByCode(anyString())).thenReturn(Optional.empty());
        when(banks.save(any(Bank.class))).thenAnswer(invocation -> {
            Bank bank = invocation.getArgument(0);
            ReflectionTestUtils.setField(bank, "id", ids.incrementAndGet());
            return bank;
        });
        when(roles.save(any(Role.class))).thenAnswer(invocation -> {
            Role role = invocation.getArgument(0);
            ReflectionTestUtils.setField(role, "id", ids.incrementAndGet());
            return role;
        });
        when(users.save(any())).thenAnswer(invocation -> {
            com.baseltrack.entity.User user = invocation.getArgument(0);
            user.setId(ids.incrementAndGet());
            return user;
        });

        DevelopmentEmployeeSeeder seeder = new DevelopmentEmployeeSeeder(
                new ObjectMapper(), users, roles, permissions, userRoles, rolePermissions,
                banks, bankAccess, policies, new BCryptPasswordEncoder(),
                "Dev-Only-Password-123",
                allEmployees(),
                approvedRolePermissions(),
                approvedBanks(),
                false);

        seeder.run(approvedArguments());

        verify(banks, times(2)).save(any(Bank.class));
        verify(roles, times(11)).save(any(Role.class));
        verify(rolePermissions, times(11)).save(any(RolePermission.class));
        verify(users, times(11)).save(any(com.baseltrack.entity.User.class));
        verify(userRoles, times(11)).save(any(UserRole.class));
        verify(bankAccess, times(14)).save(any());

        org.mockito.ArgumentCaptor<com.baseltrack.entity.User> savedUsers =
                org.mockito.ArgumentCaptor.forClass(com.baseltrack.entity.User.class);
        verify(users, times(11)).save(savedUsers.capture());
        assertTrue(savedUsers.getAllValues().stream().allMatch(user ->
                new BCryptPasswordEncoder().matches("Dev-Only-Password-123", user.getPasswordHash())
                        && user.getPasswordExpiresAt().isAfter(user.getPasswordChangedAt())));
        assertEquals(11, savedUsers.getAllValues().stream()
                .map(com.baseltrack.entity.User::getUsername).distinct().count());
    }

    private static DefaultApplicationArguments approvedArguments() {
        return new DefaultApplicationArguments("--approved-development-bootstrap");
    }

    private static String approvedBanks() {
        return """
                {
                  "DEMO001":{"bankName":"BaselTrack Demo Bank","country":"India","status":"ACTIVE"},
                  "DEMO002":{"bankName":"BaselTrack Test Bank","country":"India","status":"ACTIVE"}
                }
                """;
    }

    private static String approvedRolePermissions() {
        return """
                {
                  "Regulatory Admin":["APPROVED_PERMISSION"],
                  "Data Operations Analyst":["APPROVED_PERMISSION"],
                  "Data Quality Analyst":["APPROVED_PERMISSION"],
                  "Regulatory Reporting Analyst":["APPROVED_PERMISSION"],
                  "Risk Analyst":["APPROVED_PERMISSION"],
                  "Finance Approver":["APPROVED_PERMISSION"],
                  "Compliance Officer":["APPROVED_PERMISSION"],
                  "Senior Manager":["APPROVED_PERMISSION"],
                  "Auditor":["APPROVED_PERMISSION"],
                  "Regulatory Reviewer":["APPROVED_PERMISSION"]
                }
                """;
    }

    private static String allEmployees() {
        StringBuilder json = new StringBuilder("{");
        for (int number = 1; number <= 11; number++) {
            if (number > 1) {
                json.append(',');
            }
            String employeeId = "EMP" + (1000 + number);
            String bankCodes = number == 1 || number == 2 || number == 10
                    ? "[\"DEMO001\",\"DEMO002\"]"
                    : "[\"DEMO001\"]";
            json.append('"').append(employeeId).append("\":{\"email\":\"")
                    .append(employeeId.toLowerCase())
                    .append("@example.invalid\",\"bankCodes\":")
                    .append(bankCodes).append('}');
        }
        return json.append('}').toString();
    }
}
