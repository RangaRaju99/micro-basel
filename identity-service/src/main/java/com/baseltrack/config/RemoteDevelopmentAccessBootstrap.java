package com.baseltrack.config;

import com.baseltrack.entity.PasswordPolicy;
import com.baseltrack.repository.PasswordPolicyRepository;
import com.baseltrack.util.PasswordValidator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URI;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HexFormat;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Configures remote development access bootstrap runtime behavior and integrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
@Component
@Profile("remote-development-bootstrap")
@ConditionalOnProperty(name = "app.remote-development.bootstrap.enabled", havingValue = "true")
@Slf4j
public class RemoteDevelopmentAccessBootstrap implements ApplicationRunner {
    private static final String SUPER_ADMIN = "Super Admin";
    private static final String EXPECTED_PROPOSAL_SHA256 =
            "FE2F7C25FD575983CD8DCC2131A9392BBCF18AF9A2306FCD4C3C3A432247297A";
    private static final long BOOTSTRAP_ADVISORY_LOCK_KEY = 0x424153454C54524BL;
    private static final List<EmployeeRole> EMPLOYEE_ROLES = List.of(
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
    private static final List<String> BANK_CODES = List.of("DEMO001", "DEMO002");

    private final JdbcTemplate jdbc;
    private final DataSource dataSource;
    private final TransactionTemplate readOnlyTransaction;
    private final TransactionTemplate writeTransaction;
    private final PasswordPolicyRepository passwordPolicies;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;
    private final String expectedHost;
    private final String expectedDatabase;
    private final String confirmedTarget;
    private final String configuredHost;
    private final String configuredPort;
    private final String configuredDatabase;
    private final String configuredJdbcUrl;
    private final String defaultPassword;
    private final String proposalJson;
    private final boolean dryRun;

    public RemoteDevelopmentAccessBootstrap(
            JdbcTemplate jdbc,
            DataSource dataSource,
            PlatformTransactionManager transactionManager,
            PasswordPolicyRepository passwordPolicies,
            PasswordEncoder passwordEncoder,
            ObjectMapper objectMapper,
            @Value("${app.remote-development.bootstrap.expected-host:}") String expectedHost,
            @Value("${app.remote-development.bootstrap.expected-database:}") String expectedDatabase,
            @Value("${app.remote-development.bootstrap.confirm-target:}") String confirmedTarget,
            @Value("${DB_HOST:}") String configuredHost,
            @Value("${DB_PORT:5432}") String configuredPort,
            @Value("${DB_NAME:}") String configuredDatabase,
            @Value("${DB_URL:}") String configuredJdbcUrl,
            @Value("${app.development.user-seed.password:}") String defaultPassword,
            @Value("${DEVELOPMENT_ACCESS_PROPOSAL_JSON:}") String proposalJson,
            @Value("${app.remote-development.bootstrap.dry-run:true}") boolean dryRun) {
        this.jdbc = jdbc;
        this.dataSource = dataSource;
        this.readOnlyTransaction = new TransactionTemplate(transactionManager);
        this.readOnlyTransaction.setReadOnly(true);
        this.readOnlyTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        this.writeTransaction = new TransactionTemplate(transactionManager);
        this.writeTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        this.passwordPolicies = passwordPolicies;
        this.passwordEncoder = passwordEncoder;
        this.objectMapper = objectMapper;
        this.expectedHost = expectedHost;
        this.expectedDatabase = expectedDatabase;
        this.confirmedTarget = confirmedTarget;
        this.configuredHost = configuredHost;
        this.configuredPort = configuredPort;
        this.configuredDatabase = configuredDatabase;
        this.configuredJdbcUrl = configuredJdbcUrl;
        this.defaultPassword = defaultPassword;
        this.proposalJson = proposalJson;
        this.dryRun = dryRun;
    }

    @Override
    public void run(ApplicationArguments args) {
        String targetConfirmation = expectedHost + ":" + parsePort(configuredPort) + "/" + expectedDatabase;
        boolean allowLocalTarget = args != null && args.containsOption("allow-local-development-database");
        validateApplyCommand(dryRun, args, targetConfirmation, confirmedTarget);

        Fixture fixture = parseFixture();
        if (defaultPassword == null || defaultPassword.isBlank()) {
            throw new IllegalStateException("DEFAULT_EMPLOYEE_PASSWORD is required for the development bootstrap");
        }

        if (dryRun) {
            Plan plan = readOnlyTransaction.execute(status -> {
                verifyTarget(allowLocalTarget);
                validatePassword();
                Plan readOnlyPlan = createPlan(fixture);
                status.setRollbackOnly();
                return readOnlyPlan;
            });
            log.info(
                    "Remote development preflight passed: newBanks={}, newRoles={}, newEmployees={}, alreadyComplete={}, no records changed",
                    plan.newBankCount(), plan.newRoleCount(), plan.newEmployeeCount(), plan.alreadyComplete());
            return;
        }

        Plan result = writeTransaction.execute(status -> {
            verifyTarget(allowLocalTarget);
            jdbc.execute("SELECT pg_advisory_xact_lock(" + BOOTSTRAP_ADVISORY_LOCK_KEY + ")");
            validatePassword();
            Plan before = createPlan(fixture);
            if (!before.alreadyComplete()) {
                applyPlan(before);
            }
            Plan after = createPlan(fixture);
            if (!after.alreadyComplete()) {
                throw new IllegalStateException("Post-bootstrap verification failed; transaction will roll back");
            }
            return before;
        });
        log.info(
                "Remote development bootstrap completed: newBanks={}, newRoles={}, newEmployees={}, alreadyComplete={}",
                result.newBankCount(), result.newRoleCount(), result.newEmployeeCount(), result.alreadyComplete());
    }

    static void validateApplyCommand(
            boolean dryRun,
            ApplicationArguments args,
            String expectedTarget,
            String confirmedTarget) {
        if (dryRun) {
            return;
        }
        if (args == null || !args.containsOption("remote-development-bootstrap-apply")) {
            throw new IllegalStateException("Apply mode requires the explicit remote development apply command");
        }
        if (expectedTarget == null || !expectedTarget.equals(confirmedTarget)) {
            throw new IllegalStateException("Apply mode requires exact host, port, and database confirmation");
        }
    }

    private void verifyTarget(boolean allowLocalTarget) {
        if (expectedHost == null || expectedHost.isBlank()
                || expectedDatabase == null || expectedDatabase.isBlank()) {
            throw new IllegalStateException("Explicit expected database host and name are required");
        }
        if (!sameHost(expectedHost, configuredHost)
                || !expectedDatabase.equals(configuredDatabase)
                || !sameHost(expectedHost, parseJdbcTarget(configuredJdbcUrl).host())
                || !expectedDatabase.equals(parseJdbcTarget(configuredJdbcUrl).database())
                || parseJdbcTarget(configuredJdbcUrl).port() != parsePort(configuredPort)) {
            throw new IllegalStateException("Configured DB_HOST, DB_PORT, DB_NAME, and DB_URL do not match the confirmed target");
        }
        requireTargetHost(expectedHost, allowLocalTarget);

        Connection connection = DataSourceUtils.getConnection(dataSource);
        DatabaseTarget dataSourceTarget;
        try {
            dataSourceTarget = parseJdbcTarget(connection.getMetaData().getURL());
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to verify the connected PostgreSQL target", exception);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
        String actualDatabase = jdbc.queryForObject("SELECT current_database()", String.class);
        if (!sameHost(expectedHost, dataSourceTarget.host())
                || !expectedDatabase.equals(dataSourceTarget.database())
                || !expectedDatabase.equals(actualDatabase)
                || dataSourceTarget.port() != parsePort(configuredPort)) {
            throw new IllegalStateException("Connected PostgreSQL host or database does not match the confirmed target");
        }
    }

    static DatabaseTarget parseJdbcTarget(String jdbcUrl) {
        if (jdbcUrl == null || !jdbcUrl.startsWith("jdbc:postgresql://")) {
            throw new IllegalStateException("DB_URL must be a single-host PostgreSQL JDBC URL");
        }
        try {
            URI uri = URI.create(jdbcUrl.substring("jdbc:".length()));
            String host = uri.getHost();
            String path = uri.getPath();
            if (!"postgresql".equals(uri.getScheme()) || host == null
                    || path == null || path.length() < 2 || path.indexOf('/', 1) >= 0) {
                throw new IllegalStateException("DB_URL must identify exactly one PostgreSQL host and database");
            }
            return new DatabaseTarget(host, uri.getPort() < 0 ? 5432 : uri.getPort(), path.substring(1));
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("DB_URL is not a valid single-host PostgreSQL JDBC URL", exception);
        }
    }

    static boolean sameHost(String left, String right) {
        return left != null && right != null
                && normalizeHost(left).equals(normalizeHost(right));
    }

    static void requireRemoteHost(String host) {
        String normalized = normalizeHost(host);
        if (normalized.isBlank() || normalized.equals("localhost")
                || normalized.equals("127.0.0.1") || normalized.equals("::1")) {
            throw new IllegalStateException("Remote development bootstrap refuses a local database host");
        }
        try {
            Set<InetAddress> localAddresses = new HashSet<>();
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces != null && interfaces.hasMoreElements()) {
                Enumeration<InetAddress> addresses = interfaces.nextElement().getInetAddresses();
                while (addresses.hasMoreElements()) {
                    localAddresses.add(addresses.nextElement());
                }
            }
            for (InetAddress address : InetAddress.getAllByName(normalized)) {
                if (address.isAnyLocalAddress() || address.isLoopbackAddress()
                        || localAddresses.contains(address)) {
                    throw new IllegalStateException("Remote development bootstrap refuses a local database host");
                }
            }
        } catch (UnknownHostException | SocketException exception) {
            throw new IllegalStateException("Expected database host could not be resolved", exception);
        }
    }

    static void requireTargetHost(String host, boolean allowLocalTarget) {
        if (allowLocalTarget && isLoopbackHost(host)) {
            return;
        }
        requireRemoteHost(host);
    }

    private static boolean isLoopbackHost(String host) {
        if (host == null || host.isBlank()) {
            return false;
        }
        try {
            InetAddress[] addresses = InetAddress.getAllByName(normalizeHost(host));
            if (addresses.length == 0) {
                return false;
            }
            for (InetAddress address : addresses) {
                if (!address.isLoopbackAddress()) {
                    return false;
                }
            }
            return true;
        } catch (UnknownHostException exception) {
            throw new IllegalStateException("Expected database host could not be resolved", exception);
        }
    }

    private static String normalizeHost(String host) {
        String value = host.trim().toLowerCase(Locale.ROOT);
        if (value.startsWith("[") && value.endsWith("]")) {
            value = value.substring(1, value.length() - 1);
        }
        while (value.endsWith(".")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    private static int parsePort(String port) {
        try {
            int value = Integer.parseInt(port);
            if (value < 1 || value > 65535) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("DB_PORT must be a valid TCP port", exception);
        }
    }

    private void validatePassword() {
        PasswordPolicy policy = passwordPolicies.findById(1L)
                .orElseThrow(() -> new IllegalStateException("Identity password policy is not initialized"));
        try {
            PasswordValidator.validate(defaultPassword, policy);
        } catch (RuntimeException exception) {
            throw new IllegalStateException(
                    "DEFAULT_EMPLOYEE_PASSWORD does not meet the configured password policy");
        }
    }

    private Fixture parseFixture() {
        JsonNode proposal = readObject(proposalJson, "DEVELOPMENT_ACCESS_PROPOSAL_JSON");
        verifyProposalFingerprint(proposalJson);
        Map<String, EmployeeDetails> employees = parseEmployees(proposal.path("employees"));
        Map<String, List<String>> rolePermissions = parseRolePermissions(proposal.path("rolePermissions"));
        Map<String, BankDetails> banks = parseBanks(proposal.path("banks"));
        return new Fixture(employees, rolePermissions, banks);
    }

    private void verifyProposalFingerprint(String proposal) {
        if (proposal == null || proposal.isBlank()) {
            throw new IllegalStateException("DEVELOPMENT_ACCESS_PROPOSAL_JSON is required for the development bootstrap");
        }
        String normalized = proposal.replace("\r\n", "\n").replace('\r', '\n');
        try {
            String actualHash = HexFormat.of().withUpperCase().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(normalized.getBytes(StandardCharsets.UTF_8)));
            if (!EXPECTED_PROPOSAL_SHA256.equals(actualHash)) {
                throw new IllegalStateException("The development fixture differs from the reviewed proposal");
            }
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable for proposal verification", exception);
        }
    }

    private Map<String, EmployeeDetails> parseEmployees(JsonNode employeeNodes) {
        if (employeeNodes == null || !employeeNodes.isArray()) {
            throw new IllegalStateException("The development proposal must contain an employee array");
        }
        Set<String> expectedIds = new LinkedHashSet<>();
        EMPLOYEE_ROLES.forEach(employee -> expectedIds.add(employee.employeeId()));
        Set<String> actualIds = new LinkedHashSet<>();
        for (JsonNode employeeNode : employeeNodes) {
            actualIds.add(requiredText(employeeNode, "employeeId", "employee"));
        }
        if (!actualIds.equals(expectedIds) || actualIds.size() != employeeNodes.size()) {
            throw new IllegalStateException("Development employee fixture must contain the eleven expected IDs exactly once");
        }

        Map<String, EmployeeDetails> result = new LinkedHashMap<>();
        Set<String> emails = new HashSet<>();
        for (EmployeeRole employee : EMPLOYEE_ROLES) {
            JsonNode item = null;
            for (JsonNode employeeNode : employeeNodes) {
                if (employee.employeeId().equals(employeeNode.path("employeeId").asText())) {
                    item = employeeNode;
                    break;
                }
            }
            if (!employee.roleName().equals(requiredText(item, "role", employee.employeeId()))) {
                throw new IllegalStateException("Development employee role does not match the pinned fixture");
            }
            String email = requiredText(item, "email", employee.employeeId());
            if (!email.matches("^[^@\\s]+@[^@\\s]+\\.invalid$")
                    || !emails.add(email.toLowerCase(Locale.ROOT))) {
                throw new IllegalStateException("Development employee emails must be unique non-deliverable addresses");
            }
            JsonNode bankNodes = item.get("bankCodes");
            if (bankNodes == null || !bankNodes.isArray() || bankNodes.isEmpty()) {
                throw new IllegalStateException("A non-empty bank scope is required for " + employee.employeeId());
            }
            List<String> bankCodes = new ArrayList<>();
            for (JsonNode bankNode : bankNodes) {
                if (!bankNode.isTextual() || !BANK_CODES.contains(bankNode.asText())
                        || bankCodes.contains(bankNode.asText())) {
                    throw new IllegalStateException("Employee bank scopes must use unique declared demo bank codes");
                }
                bankCodes.add(bankNode.asText());
            }
            result.put(employee.employeeId(), new EmployeeDetails(email, List.copyOf(bankCodes)));
        }
        return result;
    }

    private Map<String, List<String>> parseRolePermissions(JsonNode root) {
        Set<String> expectedRoles = new LinkedHashSet<>();
        EMPLOYEE_ROLES.stream().map(EmployeeRole::roleName)
                .filter(name -> !SUPER_ADMIN.equals(name)).forEach(expectedRoles::add);
        Set<String> actualRoles = new LinkedHashSet<>();
        root.fieldNames().forEachRemaining(actualRoles::add);
        if (!actualRoles.equals(expectedRoles)) {
            throw new IllegalStateException("Role permissions must contain exactly the ten expected non-Super-Admin roles");
        }

        Map<String, List<String>> result = new LinkedHashMap<>();
        for (String role : expectedRoles) {
            JsonNode codeNodes = root.get(role);
            if (codeNodes == null || !codeNodes.isArray() || codeNodes.isEmpty()) {
                throw new IllegalStateException("A non-empty permission set is required for " + role);
            }
            List<String> codes = new ArrayList<>();
            for (JsonNode codeNode : codeNodes) {
                if (!codeNode.isTextual() || !codeNode.asText().matches("^[A-Z][A-Z0-9_]{0,99}$")
                        || codes.contains(codeNode.asText())) {
                    throw new IllegalStateException("Role permission codes must be valid and unique");
                }
                codes.add(codeNode.asText());
            }
            result.put(role, List.copyOf(codes));
        }
        return result;
    }

    private Map<String, BankDetails> parseBanks(JsonNode bankNodes) {
        if (bankNodes == null || !bankNodes.isArray()) {
            throw new IllegalStateException("The development proposal must contain a bank array");
        }
        Set<String> actualCodes = new LinkedHashSet<>();
        Map<String, JsonNode> bankByCode = new LinkedHashMap<>();
        for (JsonNode bankNode : bankNodes) {
            String bankCode = requiredText(bankNode, "bankCode", "bank");
            actualCodes.add(bankCode);
            bankByCode.putIfAbsent(bankCode, bankNode);
        }
        if (!actualCodes.equals(new LinkedHashSet<>(BANK_CODES)) || actualCodes.size() != bankNodes.size()) {
            throw new IllegalStateException("Development bank fixture must contain exactly DEMO001 and DEMO002");
        }

        Map<String, BankDetails> result = new LinkedHashMap<>();
        for (String code : BANK_CODES) {
            JsonNode item = bankByCode.get(code);
            String name = requiredText(item, "bankName", code);
            String country = requiredText(item, "country", code);
            String status = requiredText(item, "status", code);
            if (name.length() > 255 || country.length() > 100 || !"ACTIVE".equals(status)) {
                throw new IllegalStateException("Development bank fixture is invalid for " + code);
            }
            result.put(code, new BankDetails(name, country, status));
        }
        return result;
    }

    private String requiredText(JsonNode item, String property, String subject) {
        if (item == null || !item.isObject()) {
            throw new IllegalStateException("Development fixture details are required for " + subject);
        }
        JsonNode value = item.get(property);
        if (value == null || !value.isTextual() || value.asText().isBlank()) {
            throw new IllegalStateException("A valid " + property + " is required for " + subject);
        }
        return value.asText().trim();
    }

    private JsonNode readObject(String json, String variableName) {
        if (json == null || json.isBlank()) {
            throw new IllegalStateException(variableName + " must be configured for the development bootstrap");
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

    private Plan createPlan(Fixture fixture) {
        Map<String, PermissionRow> activePermissions = new LinkedHashMap<>();
        jdbc.query("SELECT id, code, status FROM identity_schema.permissions ORDER BY code", resultSet -> {
            String code = resultSet.getString("code");
            if ("ACTIVE".equals(resultSet.getString("status"))) {
                activePermissions.put(code, new PermissionRow(resultSet.getLong("id"), code));
            }
        });
        if (activePermissions.isEmpty()) {
            throw new IllegalStateException("No active application permissions are available");
        }

        List<BankPlan> bankPlans = new ArrayList<>();
        for (String code : BANK_CODES) {
            BankDetails requested = fixture.banks().get(code);
            List<BankRow> existing = jdbc.query(
                    "SELECT id, name, country, status FROM identity_schema.banks WHERE code = ?",
                    (resultSet, rowNumber) -> new BankRow(
                            resultSet.getLong("id"),
                            resultSet.getString("name"),
                            resultSet.getString("country"),
                            resultSet.getString("status")),
                    code);
            if (existing.size() > 1) {
                throw new IllegalStateException("Duplicate development bank code found: " + code);
            }
            Long id = null;
            if (!existing.isEmpty()) {
                BankRow row = existing.get(0);
                if (!requested.name().equals(row.name())
                        || !requested.country().equals(row.country())
                        || !requested.status().equals(row.status())) {
                    throw new IllegalStateException("Existing bank conflicts with the pinned fixture: " + code);
                }
                id = row.id();
            }
            bankPlans.add(new BankPlan(code, requested, id));
        }

        Map<String, Set<String>> expectedRolePermissions = new LinkedHashMap<>();
        Set<String> allActiveCodes = Set.copyOf(activePermissions.keySet());
        for (EmployeeRole employee : EMPLOYEE_ROLES) {
            if (expectedRolePermissions.containsKey(employee.roleName())) {
                continue;
            }
            Set<String> expectedCodes = SUPER_ADMIN.equals(employee.roleName())
                    ? allActiveCodes
                    : Set.copyOf(fixture.rolePermissions().get(employee.roleName()));
            for (String code : expectedCodes) {
                if (!activePermissions.containsKey(code)) {
                    throw new IllegalStateException("Required permission is missing or inactive: " + code);
                }
            }
            expectedRolePermissions.put(employee.roleName(), expectedCodes);
        }

        List<RolePlan> rolePlans = new ArrayList<>();
        for (Map.Entry<String, Set<String>> expected : expectedRolePermissions.entrySet()) {
            List<RoleRow> existing = jdbc.query(
                    "SELECT id, status FROM identity_schema.roles WHERE name = ?",
                    (resultSet, rowNumber) -> new RoleRow(resultSet.getLong("id"), resultSet.getString("status")),
                    expected.getKey());
            if (existing.size() > 1) {
                throw new IllegalStateException("Duplicate development role found: " + expected.getKey());
            }
            Long id = null;
            if (!existing.isEmpty()) {
                RoleRow role = existing.get(0);
                if (!"ACTIVE".equals(role.status())) {
                    throw new IllegalStateException("Development role is inactive: " + expected.getKey());
                }
                Set<String> assigned = new LinkedHashSet<>();
                List<String> assignedStatuses = jdbc.query(
                        "SELECT p.code, p.status FROM identity_schema.role_permissions rp "
                                + "JOIN identity_schema.permissions p ON p.id = rp.permission_id "
                                + "WHERE rp.role_id = ? ORDER BY p.code",
                        (resultSet, rowNumber) -> {
                            assigned.add(resultSet.getString("code"));
                            return resultSet.getString("status");
                        },
                        role.id());
                if (assignedStatuses.stream().anyMatch(status -> !"ACTIVE".equals(status))
                        || assigned.isEmpty() || !assigned.equals(expected.getValue())) {
                    throw new IllegalStateException(
                            "Existing role permissions conflict with the pinned mapping: " + expected.getKey());
                }
                id = role.id();
            }
            rolePlans.add(new RolePlan(expected.getKey(), id, expected.getValue()));
        }

        List<UserPlan> userPlans = new ArrayList<>();
        int existingUsers = 0;
        for (EmployeeRole employee : EMPLOYEE_ROLES) {
            EmployeeDetails details = fixture.employees().get(employee.employeeId());
            List<UserRow> matches = jdbc.query(
                    "SELECT id, username, email, status, account_locked "
                            + "FROM identity_schema.users "
                            + "WHERE username = ? OR lower(email) = lower(?) ORDER BY id",
                    (resultSet, rowNumber) -> new UserRow(
                            resultSet.getLong("id"),
                            resultSet.getString("username"),
                            resultSet.getString("email"),
                            resultSet.getString("status"),
                            resultSet.getBoolean("account_locked")),
                    employee.employeeId(),
                    details.email());
            if (matches.size() > 1) {
                throw new IllegalStateException("Conflicting existing account matches: " + employee.employeeId());
            }
            Long id = null;
            if (!matches.isEmpty()) {
                UserRow user = matches.get(0);
                if (!employee.employeeId().equals(user.username())
                        || !details.email().equalsIgnoreCase(user.email())
                        || !"ACTIVE".equals(user.status())
                        || user.accountLocked()) {
                    throw new IllegalStateException("Existing account conflicts with the pinned fixture: "
                            + employee.employeeId());
                }
                id = user.id();
                existingUsers++;
            }
            userPlans.add(new UserPlan(employee, details, id));
        }
        if (existingUsers != 0 && existingUsers != EMPLOYEE_ROLES.size()) {
            throw new IllegalStateException(
                    "A partial development employee set exists; refusing to alter existing data");
        }

        boolean alreadyComplete = existingUsers == EMPLOYEE_ROLES.size();
        if (alreadyComplete) {
            verifyExistingMappings(userPlans);
        }
        return new Plan(bankPlans, rolePlans, userPlans, activePermissions, alreadyComplete);
    }

    private void verifyExistingMappings(List<UserPlan> userPlans) {
        for (UserPlan user : userPlans) {
            Set<String> assigned = new LinkedHashSet<>(jdbc.query(
                    "SELECT r.name FROM identity_schema.user_roles ur "
                            + "JOIN identity_schema.roles r ON r.id = ur.role_id "
                            + "WHERE ur.user_id = ? ORDER BY r.name",
                    (resultSet, rowNumber) -> resultSet.getString("name"),
                    user.id()));
            if (!assigned.equals(Set.of(user.employee().roleName()))) {
                throw new IllegalStateException("Existing employee role mapping conflicts with fixture: "
                        + user.employee().employeeId());
            }
            Map<String, String> assignedBanks = new LinkedHashMap<>();
            jdbc.query(
                    "SELECT b.code, uba.status FROM identity_schema.user_bank_access uba "
                            + "JOIN identity_schema.banks b ON b.id = uba.bank_id "
                            + "WHERE uba.user_id = ? ORDER BY b.code",
                    resultSet -> {
                        assignedBanks.put(resultSet.getString("code"), resultSet.getString("status"));
                    },
                    user.id());
            Set<String> expectedBanks = Set.copyOf(user.details().bankCodes());
            if (!assignedBanks.keySet().equals(expectedBanks)
                    || assignedBanks.values().stream().anyMatch(status -> !"ACTIVE".equals(status))) {
                throw new IllegalStateException("Existing employee bank access conflicts with fixture: "
                        + user.employee().employeeId());
            }
        }
    }

    private void applyPlan(Plan plan) {
        Map<String, Long> bankIds = new LinkedHashMap<>();
        for (BankPlan bank : plan.banks()) {
            long id = bank.id() == null
                    ? insertBank(bank.code(), bank.details())
                    : bank.id();
            bankIds.put(bank.code(), id);
        }

        Map<String, Long> roleIds = new LinkedHashMap<>();
        for (RolePlan role : plan.roles()) {
            long id = role.id() == null
                    ? insertRole(role.name())
                    : role.id();
            roleIds.put(role.name(), id);
            if (role.id() == null) {
                for (String code : role.permissionCodes()) {
                    PermissionRow permission = plan.activePermissions().get(code);
                    if (permission == null) {
                        throw new IllegalStateException("Permission disappeared during provisioning: " + code);
                    }
                    jdbc.update(
                            "INSERT INTO identity_schema.role_permissions(role_id, permission_id) VALUES (?, ?)",
                            id,
                            permission.id());
                }
            }
        }

        Instant now = Instant.now();
        PasswordPolicy policy = passwordPolicies.findById(1L)
                .orElseThrow(() -> new IllegalStateException("Identity password policy is not initialized"));
        for (UserPlan user : plan.users()) {
            long userId = insertUser(user.employee().employeeId(), user.details().email(), now, policy);
            jdbc.update(
                    "INSERT INTO identity_schema.user_roles(user_id, role_id) VALUES (?, ?)",
                    userId,
                    roleIds.get(user.employee().roleName()));
            for (String bankCode : user.details().bankCodes()) {
                jdbc.update(
                        "INSERT INTO identity_schema.user_bank_access(user_id, bank_id, status) "
                                + "VALUES (?, ?, 'ACTIVE')",
                        userId,
                        bankIds.get(bankCode));
            }
        }
    }

    private long insertBank(String code, BankDetails bank) {
        Long id = jdbc.queryForObject(
                "INSERT INTO identity_schema.banks(code, name, country, status) "
                        + "VALUES (?, ?, ?, ?) RETURNING id",
                Long.class,
                code,
                bank.name(),
                bank.country(),
                bank.status());
        return requiredId(id, "bank");
    }

    private long insertRole(String name) {
        Long id = jdbc.queryForObject(
                "INSERT INTO identity_schema.roles(name, status) VALUES (?, 'ACTIVE') RETURNING id",
                Long.class,
                name);
        return requiredId(id, "role");
    }

    private long insertUser(String username, String email, Instant now, PasswordPolicy policy) {
        String passwordHash = passwordEncoder.encode(defaultPassword);
        Long id = jdbc.queryForObject(
                "INSERT INTO identity_schema.users "
                        + "(username, email, password_hash, status, password_changed_at, password_expires_at) "
                        + "VALUES (?, ?, ?, 'ACTIVE', ?, ?) RETURNING id",
                Long.class,
                username,
                email,
                passwordHash,
                Timestamp.from(now),
                Timestamp.from(now.plusSeconds(policy.getExpiryDays() * 86_400L)));
        return requiredId(id, "employee");
    }

    private long requiredId(Long id, String type) {
        if (id == null) {
            throw new IllegalStateException("Database did not return the new " + type + " identifier");
        }
        return id;
    }

    private static int countNewBanks(Plan plan) {
        return (int) plan.banks().stream().filter(bank -> bank.id() == null).count();
    }

    private static int countNewRoles(Plan plan) {
        return (int) plan.roles().stream().filter(role -> role.id() == null).count();
    }

/**
 * Configures database target runtime behavior and integrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Declares the framework and integration components used by the module.
 */
    record DatabaseTarget(String host, int port, String database) {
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
    private record BankDetails(String name, String country, String status) {
    }

        /**
     * Configures fixture runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record Fixture(
            Map<String, EmployeeDetails> employees,
            Map<String, List<String>> rolePermissions,
            Map<String, BankDetails> banks) {
    }

        /**
     * Configures bank row runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record BankRow(long id, String name, String country, String status) {
    }

        /**
     * Configures role row runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record RoleRow(long id, String status) {
    }

        /**
     * Configures user row runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record UserRow(long id, String username, String email, String status, boolean accountLocked) {
    }

        /**
     * Configures bank plan runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record BankPlan(String code, BankDetails details, Long id) {
    }

        /**
     * Configures role plan runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record RolePlan(String name, Long id, Set<String> permissionCodes) {
    }

        /**
     * Configures user plan runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record UserPlan(EmployeeRole employee, EmployeeDetails details, Long id) {
    }

        /**
     * Configures plan runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record Plan(
            List<BankPlan> banks,
            List<RolePlan> roles,
            List<UserPlan> users,
            Map<String, PermissionRow> activePermissions,
            boolean alreadyComplete) {
        int newBankCount() {
            return alreadyComplete ? 0 : countNewBanks(this);
        }

        int newRoleCount() {
            return alreadyComplete ? 0 : countNewRoles(this);
        }

        int newEmployeeCount() {
            return alreadyComplete ? 0 : users.size();
        }
    }

        /**
     * Configures permission row runtime behavior and integrations.
     *
     * Module: Identity & Access Service
     *
     * Module Owner(s): Raju, Charan, Subiksha
     *
     * Responsibilities:
     * - Declares the framework and integration components used by the module.
     */
    private record PermissionRow(long id, String code) {
    }
}
