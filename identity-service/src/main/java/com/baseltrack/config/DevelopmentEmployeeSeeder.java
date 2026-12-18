package com.baseltrack.config;

import com.baseltrack.entity.Bank;
import com.baseltrack.entity.PasswordPolicy;
import com.baseltrack.entity.Permission;
import com.baseltrack.entity.Role;
import com.baseltrack.entity.RolePermission;
import com.baseltrack.entity.User;
import com.baseltrack.entity.UserBankAccess;
import com.baseltrack.entity.UserRole;
import com.baseltrack.repository.BankRepository;
import com.baseltrack.repository.PasswordPolicyRepository;
import com.baseltrack.repository.PermissionRepository;
import com.baseltrack.repository.RolePermissionRepository;
import com.baseltrack.repository.RoleRepository;
import com.baseltrack.repository.UserBankAccessRepository;
import com.baseltrack.repository.UserRepository;
import com.baseltrack.repository.UserRoleRepository;
import com.baseltrack.util.PasswordValidator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Configures development employee seeder runtime behavior and integrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Component
@Profile("local")
@ConditionalOnProperty(name = "app.development.user-seed.enabled", havingValue = "true")
@Slf4j
public class DevelopmentEmployeeSeeder implements ApplicationRunner {
    private static final String SUPER_ADMIN = "Super Admin";
    private static final Set<String> DEVELOPMENT_BANK_CODES = Set.of("DEMO001", "DEMO002");
    private static final List<EmployeeRole> EMPLOYEES = List.of(
            new EmployeeRole("EMP1001", SUPER_ADMIN),
            new EmployeeRole("EMP1002", "Regulatory Admin"),
            new EmployeeRole("EMP1003", "Data Operations Analyst"),
            new EmployeeRole("EMP1004", "Data Quality Analyst"),
            new EmployeeRole("EMP1005", "Regulatory Reporting Analyst"),
            new EmployeeRole("EMP1006", "Risk Analyst"),
            new EmployeeRole("EMP1007", "Finance Approver"),
            new EmployeeRole("EMP1008", "Compliance Officer"),
            new EmployeeRole("EMP1009", "Senior Manager"),
            new EmployeeRole("EMP1010", "Auditor"),
            new EmployeeRole("EMP1011", "Regulatory Reviewer"));

    private final ObjectMapper objectMapper;
    private final UserRepository users;
    private final RoleRepository roles;
    private final PermissionRepository permissions;
    private final UserRoleRepository userRoles;
    private final RolePermissionRepository rolePermissions;
    private final BankRepository banks;
    private final UserBankAccessRepository bankAccess;
    private final PasswordPolicyRepository passwordPolicies;
    private final PasswordEncoder passwordEncoder;
    private final String defaultPassword;
    private final String employeesJson;
    private final String rolePermissionsJson;
    private final String banksJson;
    private final boolean dryRun;

    public DevelopmentEmployeeSeeder(
            ObjectMapper objectMapper,
            UserRepository users,
            RoleRepository roles,
            PermissionRepository permissions,
            UserRoleRepository userRoles,
            RolePermissionRepository rolePermissions,
            BankRepository banks,
            UserBankAccessRepository bankAccess,
            PasswordPolicyRepository passwordPolicies,
            PasswordEncoder passwordEncoder,
            @Value("${app.development.user-seed.password:}") String defaultPassword,
            @Value("${app.development.user-seed.employees:}") String employeesJson,
            @Value("${app.development.user-seed.role-permissions:}") String rolePermissionsJson,
            @Value("${app.development.user-seed.banks:}") String banksJson,
            @Value("${app.development.user-seed.dry-run:false}") boolean dryRun) {
        this.objectMapper = objectMapper;
        this.users = users;
        this.roles = roles;
        this.permissions = permissions;
        this.userRoles = userRoles;
        this.rolePermissions = rolePermissions;
        this.banks = banks;
        this.bankAccess = bankAccess;
        this.passwordPolicies = passwordPolicies;
        this.passwordEncoder = passwordEncoder;
        this.defaultPassword = defaultPassword;
        this.employeesJson = employeesJson;
        this.rolePermissionsJson = rolePermissionsJson;
        this.banksJson = banksJson;
        this.dryRun = dryRun;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<EmployeeRole> missingEmployees = EMPLOYEES.stream()
                .filter(employee -> !users.existsByUsername(employee.employeeId()))
                .toList();
        if (missingEmployees.isEmpty()) {
            return;
        }
        if (!dryRun && (args == null || !args.containsOption("approved-development-bootstrap"))) {
            throw new IllegalStateException(
                    "Development access bootstrap requires the dedicated approved bootstrap command");
        }

        PasswordPolicy passwordPolicy = passwordPolicies.findById(1L)
                .orElseThrow(() -> new IllegalStateException("Identity password policy is not initialized"));
        validatePassword(defaultPassword, passwordPolicy);

        Map<String, EmployeeDetails> employeeDetails = parseEmployeeDetails(missingEmployees);
        Map<String, List<String>> permissionCodes = parseRolePermissions();
        Map<String, BankDetails> bankDetails = parseBankDetails();
        Map<String, Bank> bankEntities = validateBanks(bankDetails);
        Map<String, List<String>> employeeBankCodes =
                validateUsers(missingEmployees, employeeDetails, bankEntities);
        validateRoles(missingEmployees, permissionCodes);
        if (dryRun) {
            int assignmentCount = employeeBankCodes.values().stream().mapToInt(List::size).sum();
            int newBanks = (int) bankEntities.values().stream().filter(bank -> bank.getId() == null).count();
            int newRoles = (int) missingEmployees.stream().map(EmployeeRole::roleName).distinct()
                    .filter(name -> roles.findByName(name).isEmpty()).count();
            log.info("Development access bootstrap preflight passed: employees={}, banks={}, roles={}, bankAssignments={}",
                    missingEmployees.size(), newBanks, newRoles, assignmentCount);
            return;
        }

        bankEntities = persistBanks(bankEntities);
        Map<String, List<Long>> employeeBankIds = resolveBankIds(employeeBankCodes, bankEntities);
        Map<String, Role> roleEntities = prepareRoles(missingEmployees, permissionCodes);

        Instant now = Instant.now();
        for (EmployeeRole employee : missingEmployees) {
            EmployeeDetails details = employeeDetails.get(employee.employeeId());
            User user = new User();
            user.setUsername(employee.employeeId());
            user.setEmail(details.email());
            user.setPasswordHash(passwordEncoder.encode(defaultPassword));
            user.setStatus("ACTIVE");
            user.setPasswordChangedAt(now);
            user.setPasswordExpiresAt(now.plusSeconds(passwordPolicy.getExpiryDays() * 86_400L));
            user = users.save(user);

            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(roleEntities.get(employee.roleName()).getId());
            userRoles.save(userRole);

            for (Long bankId : employeeBankIds.get(employee.employeeId())) {
                UserBankAccess access = new UserBankAccess();
                access.setUserId(user.getId());
                access.setBankId(bankId);
                access.setStatus("ACTIVE");
                bankAccess.save(access);
            }
        }
    }

    private Map<String, EmployeeDetails> parseEmployeeDetails(List<EmployeeRole> employees) {
        JsonNode root = readObject(employeesJson, "DEVELOPMENT_EMPLOYEES_JSON");
        Map<String, EmployeeDetails> details = new HashMap<>();
        for (EmployeeRole employee : employees) {
            JsonNode item = root.get(employee.employeeId());
            if (item == null || !item.isObject()) {
                throw new IllegalStateException("Approved employee details are required for " + employee.employeeId());
            }
            JsonNode emailNode = item.get("email");
            if (emailNode == null || !emailNode.isTextual() || !isValidEmail(emailNode.asText())) {
                throw new IllegalStateException("A valid email is required for " + employee.employeeId());
            }
            JsonNode bankCodesNode = item.get("bankCodes");
            if (bankCodesNode == null || !bankCodesNode.isArray() || bankCodesNode.isEmpty()) {
                throw new IllegalStateException("Approved bank codes are required for " + employee.employeeId());
            }
            List<String> bankCodes = new ArrayList<>();
            for (JsonNode bankCodeNode : bankCodesNode) {
                if (!bankCodeNode.isTextual() || bankCodeNode.asText().isBlank()
                        || bankCodeNode.asText().length() > 30) {
                    throw new IllegalStateException("Bank codes must be non-empty and at most 30 characters");
                }
                String bankCode = bankCodeNode.asText();
                if (bankCodes.contains(bankCode)) {
                    throw new IllegalStateException("Duplicate bank assignment for " + employee.employeeId());
                }
                bankCodes.add(bankCode);
            }
            details.put(employee.employeeId(), new EmployeeDetails(emailNode.asText(), bankCodes));
        }
        return details;
    }

    private Map<String, List<String>> parseRolePermissions() {
        Set<String> requiredRoles = new HashSet<>();
        for (EmployeeRole employee : EMPLOYEES) {
            if (!SUPER_ADMIN.equals(employee.roleName())) {
                requiredRoles.add(employee.roleName());
            }
        }
        JsonNode root = readObject(rolePermissionsJson, "DEVELOPMENT_ROLE_PERMISSIONS_JSON");
        Set<String> suppliedRoles = new HashSet<>();
        root.fieldNames().forEachRemaining(suppliedRoles::add);
        if (!suppliedRoles.equals(requiredRoles)) {
            throw new IllegalStateException(
                    "Role permission configuration must contain exactly the ten non-Super-Admin roles");
        }
        Map<String, List<String>> mappings = new HashMap<>();
        for (String roleName : requiredRoles) {
            if (SUPER_ADMIN.equals(roleName)) {
                continue;
            }
            JsonNode codesNode = root.get(roleName);
            if (codesNode == null || !codesNode.isArray() || codesNode.isEmpty()) {
                throw new IllegalStateException("Approved permission codes are required for role " + roleName);
            }
            List<String> codes = new ArrayList<>();
            for (JsonNode codeNode : codesNode) {
                if (!codeNode.isTextual() || codeNode.asText().isBlank()) {
                    throw new IllegalStateException("Role permissions must contain non-empty permission codes");
                }
                String code = codeNode.asText();
                Permission permission = permissions.findByCode(code)
                        .orElseThrow(() -> new IllegalStateException("Configured permission does not exist: " + code));
                if (!"ACTIVE".equals(permission.getStatus())) {
                    throw new IllegalStateException("Configured permission is inactive: " + code);
                }
                if (codes.contains(code)) {
                    throw new IllegalStateException("Duplicate permission configured for role " + roleName);
                }
                codes.add(code);
            }
            mappings.put(roleName, codes);
        }
        return mappings;
    }

    private Map<String, BankDetails> parseBankDetails() {
        JsonNode root = readObject(banksJson, "DEVELOPMENT_BANKS_JSON");
        Set<String> suppliedCodes = new HashSet<>();
        root.fieldNames().forEachRemaining(suppliedCodes::add);
        if (!suppliedCodes.equals(DEVELOPMENT_BANK_CODES)) {
            throw new IllegalStateException(
                    "Development bank configuration must contain exactly DEMO001 and DEMO002");
        }

        Map<String, BankDetails> details = new HashMap<>();
        for (String code : DEVELOPMENT_BANK_CODES) {
            JsonNode item = root.get(code);
            if (item == null || !item.isObject()) {
                throw new IllegalStateException("Development bank details are required for " + code);
            }
            String name = requiredText(item, "bankName", code);
            String country = requiredText(item, "country", code);
            String status = requiredText(item, "status", code);
            if (name.length() > 255 || country.length() > 100 || !"ACTIVE".equals(status)) {
                throw new IllegalStateException("Development bank details are invalid for " + code);
            }
            details.put(code, new BankDetails(name, country, status));
        }
        return details;
    }

    private String requiredText(JsonNode item, String property, String bankCode) {
        JsonNode value = item.get(property);
        if (value == null || !value.isTextual() || value.asText().isBlank()) {
            throw new IllegalStateException("A valid " + property + " is required for " + bankCode);
        }
        return value.asText().trim();
    }

    private Map<String, Bank> validateBanks(Map<String, BankDetails> details) {
        Map<String, Bank> result = new HashMap<>();
        for (Map.Entry<String, BankDetails> entry : details.entrySet()) {
            String code = entry.getKey();
            BankDetails requested = entry.getValue();
            Bank existing = banks.findByCode(code).orElse(null);
            if (existing != null) {
                if (!requested.bankName().equals(existing.getName())
                        || !requested.country().equals(existing.getCountry())
                        || !requested.status().equals(existing.getStatus())) {
                    throw new IllegalStateException(
                            "Existing bank conflicts with the approved development fixture: " + code);
                }
                result.put(code, existing);
            } else {
                Bank proposed = new Bank();
                proposed.setCode(code);
                proposed.setName(requested.bankName());
                proposed.setCountry(requested.country());
                proposed.setStatus(requested.status());
                result.put(code, proposed);
            }
        }
        return result;
    }

    private Map<String, Bank> persistBanks(Map<String, Bank> validatedBanks) {
        Map<String, Bank> persisted = new HashMap<>();
        validatedBanks.forEach((code, bank) -> persisted.put(
                code, bank.getId() == null ? banks.save(bank) : bank));
        return persisted;
    }

    private Map<String, List<Long>> resolveBankIds(
            Map<String, List<String>> employeeBankCodes, Map<String, Bank> bankEntities) {
        Map<String, List<Long>> result = new HashMap<>();
        employeeBankCodes.forEach((employeeId, codes) -> result.put(employeeId, codes.stream()
                .map(code -> bankEntities.get(code).getId())
                .toList()));
        return result;
    }

    private Map<String, Role> prepareRoles(
            List<EmployeeRole> employees, Map<String, List<String>> permissionCodes) {
        Map<String, Role> roleEntities = new HashMap<>();
        for (EmployeeRole employee : employees) {
            if (roleEntities.containsKey(employee.roleName())) {
                continue;
            }
            Role existing = roles.findByName(employee.roleName()).orElse(null);
            if (existing != null) {
                validateExistingRole(existing, permissionCodes.get(employee.roleName()));
                if (!"ACTIVE".equals(existing.getStatus())) {
                    throw new IllegalStateException("Employee role is inactive: " + employee.roleName());
                }
                roleEntities.put(employee.roleName(), existing);
            }
        }
        for (EmployeeRole employee : employees) {
            if (roleEntities.containsKey(employee.roleName())) {
                continue;
            }
            Role created = new Role();
            created.setName(employee.roleName());
            created.setStatus("ACTIVE");
            created = roles.save(created);
            List<Permission> assignedPermissions = SUPER_ADMIN.equals(employee.roleName())
                    ? permissions.findAll().stream()
                            .filter(permission -> "ACTIVE".equals(permission.getStatus()))
                            .toList()
                    : permissionCodes.getOrDefault(employee.roleName(), List.of()).stream()
                            .map(code -> permissions.findByCode(code).orElseThrow())
                            .toList();
            if (assignedPermissions.isEmpty()) {
                throw new IllegalStateException("No permissions are available for role " + employee.roleName());
            }
            for (Permission permission : assignedPermissions) {
                RolePermission mapping = new RolePermission();
                mapping.setRoleId(created.getId());
                mapping.setPermissionId(permission.getId());
                rolePermissions.save(mapping);
            }
            roleEntities.put(employee.roleName(), created);
        }
        return roleEntities;
    }

    private void validateExistingRole(Role role, List<String> expectedCodes) {
        List<RolePermission> assigned = rolePermissions.findByRoleId(role.getId());
        if (assigned.isEmpty()) {
            throw new IllegalStateException("Employee role has no configured permissions: " + role.getName());
        }
        Set<String> assignedCodes = new HashSet<>();
        for (RolePermission mapping : assigned) {
            Permission permission = permissions.findById(mapping.getPermissionId())
                    .orElseThrow(() -> new IllegalStateException("Employee role references a missing permission"));
            if (!"ACTIVE".equals(permission.getStatus())) {
                throw new IllegalStateException("Employee role includes an inactive permission: " + permission.getCode());
            }
            assignedCodes.add(permission.getCode());
        }
        if (SUPER_ADMIN.equals(role.getName())) {
            Set<Long> assignedIds = assigned.stream().map(RolePermission::getPermissionId).collect(
                    java.util.stream.Collectors.toSet());
            boolean allPermissionsAssigned = permissions.findAll().stream()
                    .filter(permission -> "ACTIVE".equals(permission.getStatus()))
                    .allMatch(permission -> assignedIds.contains(permission.getId()));
            if (!allPermissionsAssigned) {
                throw new IllegalStateException("Super Admin must have all active permissions assigned");
            }
        } else if (expectedCodes == null || !assignedCodes.equals(Set.copyOf(expectedCodes))) {
            throw new IllegalStateException("Existing employee role permissions do not match approved configuration: "
                    + role.getName());
        }
    }

    private Map<String, List<String>> validateUsers(
            List<EmployeeRole> employees,
            Map<String, EmployeeDetails> employeeDetails,
            Map<String, Bank> bankEntities) {
        Set<String> emails = new HashSet<>();
        Map<String, List<String>> employeeBankCodes = new HashMap<>();
        for (EmployeeRole employee : employees) {
            EmployeeDetails details = employeeDetails.get(employee.employeeId());
            if (users.existsByEmailIgnoreCase(details.email()) || !emails.add(details.email().toLowerCase())) {
                throw new IllegalStateException("Employee email is already assigned: " + employee.employeeId());
            }
            List<String> bankCodes = new ArrayList<>();
            for (String bankCode : details.bankCodes()) {
                Bank bank = bankEntities.get(bankCode);
                if (bank == null) {
                    throw new IllegalStateException("Configured bank does not exist: " + bankCode);
                }
                if (!"ACTIVE".equals(bank.getStatus())) {
                    throw new IllegalStateException("Configured bank is inactive: " + bankCode);
                }
                bankCodes.add(bankCode);
            }
            employeeBankCodes.put(employee.employeeId(), List.copyOf(bankCodes));
        }
        return employeeBankCodes;
    }

    private void validateRoles(
            List<EmployeeRole> employees, Map<String, List<String>> permissionCodes) {
        Set<String> checked = new HashSet<>();
        for (EmployeeRole employee : employees) {
            if (!checked.add(employee.roleName())) {
                continue;
            }
            Role existing = roles.findByName(employee.roleName()).orElse(null);
            if (existing != null) {
                validateExistingRole(existing, permissionCodes.get(employee.roleName()));
                if (!"ACTIVE".equals(existing.getStatus())) {
                    throw new IllegalStateException("Employee role is inactive: " + employee.roleName());
                }
            } else if (SUPER_ADMIN.equals(employee.roleName())) {
                if (permissions.findAll().stream().noneMatch(p -> "ACTIVE".equals(p.getStatus()))) {
                    throw new IllegalStateException("No active permissions are available for Super Admin");
                }
            } else if (permissionCodes.get(employee.roleName()).isEmpty()) {
                throw new IllegalStateException("No permissions are available for role " + employee.roleName());
            }
        }
    }

    private JsonNode readObject(String json, String variableName) {
        if (json == null || json.isBlank()) {
            throw new IllegalStateException(variableName + " must be configured before development seeding");
        }
        try {
            JsonNode root = objectMapper.readTree(json);
            if (root == null || !root.isObject()) {
                throw new IllegalStateException(variableName + " must contain a JSON object");
            }
            return root;
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(variableName + " must contain valid JSON");
        }
    }

    private void validatePassword(String password, PasswordPolicy policy) {
        try {
            PasswordValidator.validate(password, policy);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("DEFAULT_EMPLOYEE_PASSWORD does not meet the configured password policy");
        }
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

        /**
     * Configures employee role runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record EmployeeRole(String employeeId, String roleName) {
    }

        /**
     * Configures employee details runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record EmployeeDetails(String email, List<String> bankCodes) {
    }

        /**
     * Configures bank details runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record BankDetails(String bankName, String country, String status) {
    }
}
