# BaselTrack — Complete Execution Guide & Commands Cheat Sheet

**Updated: 13 December 2026**  
**Scope:** Local Java/Maven development against local or company-hosted PostgreSQL, using Eclipse SQL Scrapbook, Windows PowerShell and Swagger.

> **Current important restriction:** The simplified remote employee bootstrap commands are now supported, but the pinned employee proposal is local-only. Remote apply is deliberately refused until a separately approved proposal names the exact `host:port/database` and a reviewed fingerprint update is made in both PowerShell and Java. Receiving database credentials or typing an approval reference alone does not enable remote apply.

## 1. Quick reference — where to run everything

| Location | What to do |
|---|---|
| VS Code terminal with PowerShell, or Windows PowerShell | Maven, `.ps1` scripts, Java, Git, service startup/restart, health checks and employee JDBC bootstrap |
| Eclipse SQL Scrapbook | `.sql` initialization, verification, read-only queries and approved migrations |
| VS Code or Eclipse text editor | Edit code, `application.properties`, private `.env` |
| Browser | Swagger, Eureka dashboard and Actuator endpoints |

Unless explicitly stated otherwise, execute **all PowerShell and Maven commands from the project root** (the directory containing the parent `pom.xml`, `.env`, `scripts/` and `database/`). Do not run the entire guide as a single script: choose the scenario that applies.

```powershell
Get-Location
Test-Path .\pom.xml
Test-Path .\scripts
Test-Path .\.env
```

Open the project folder in VS Code, select **Terminal → New Terminal**, and choose PowerShell. Change directory to your actual repository path if necessary:

```powershell
cd "C:\path\to\your\backend-tested"
```

### Service names and default ports

| Maven module | Port | Database schema |
|---|---:|---|
| `eureka-server` | 8761 | None |
| `api-gateway` | 8080 | None |
| `identity-service` | 8081 | `identity_schema` |
| `configuration-service` | 8082 | `configuration_schema` |
| `ingestion-service` | 8083 | `ingestion_schema` |
| `calculation-service` | 8084 | `calculation_schema` |
| `reconciliation-service` | 8085 | `reconciliation_schema` |
| `reporting-service` | 8086 | `reporting_schema` |
| `notification-service` | 8087 | `notification_schema` |
| PostgreSQL | Company-provided port (often 5432) | One database, seven schemas |

**Main URLs (local application, even when the database is remote)**

- Swagger: http://localhost:8080/swagger-ui/index.html
- Eureka: http://localhost:8761/
- Gateway health: http://localhost:8080/actuator/health
- Identity readiness: http://localhost:8081/actuator/health/readiness

---

# PART A — First-time remote PostgreSQL setup

## 2. Scenario: Switch from local PostgreSQL to company PostgreSQL

The company supplies five database connection details: **host, port, database name, username and password**. The database server is remote; Java uses JDBC to communicate with it. You do not need a local PostgreSQL server or `psql` for this remote workflow.

Database credentials are not application employee credentials and do not establish authorization to create schemas or demo accounts. Obtain the DBA-approved target, required grants, network/TLS settings and permission for the intended operations.

### Step 1 — Stop applications using the old database

**Location: PowerShell.** Stop the seven business services and Gateway if they are already running against the local database. See Section 9 for safe individual process shutdown. Eureka may remain running if its configuration is unchanged.

This matters because the normal startup scripts reuse healthy running processes; they will not necessarily replace a process still connected to the old database.

### Step 2 — Configure private `.env`

**Location: text editor, project root.** Replace only the applicable values with the company-provided details.

```dotenv
DB_HOST=COMPANY_HOST
DB_PORT=COMPANY_PORT
DB_NAME=COMPANY_DATABASE
DB_USERNAME=COMPANY_USERNAME
DB_PASSWORD=COMPANY_PASSWORD
```

The updated remote employee runner constructs `DB_URL` in its own process environment using these values. An existing PostgreSQL URL's query options are preserved; the `.env` file is not rewritten.

**For normal application startup, keep the existing `DB_URL` consistent as well**, unless the current common environment loader has been verified to construct it automatically. The reported change explicitly concerns the remote employee runner.

```dotenv
DB_URL=jdbc:postgresql://COMPANY_HOST:COMPANY_PORT/COMPANY_DATABASE
```

Preserve only the DBA-approved JDBC query options (including TLS/CA requirements). Do not blindly reuse local TLS settings for a company database.

For the approved development fixture, retain these private settings:

```dotenv
DEVELOPMENT_USER_SEED_ENABLED=false
DEFAULT_EMPLOYEE_PASSWORD=YOUR_APPROVED_APPLICATION_PASSWORD
```

The application password is chosen/configured under the approved development password process and must satisfy the database password policy. Keep existing required BaselTrack runtime secret configuration. Do not change unrelated JWT, HMAC, mail or Eureka settings.

Never commit `.env` or paste its contents into chat. The placeholders above are examples, not real credentials.

### Step 3 — Check connectivity and connect

**Location: PowerShell.** Substitute the actual host and port:

```powershell
Test-NetConnection -ComputerName COMPANY_HOST -Port COMPANY_PORT
```

`TcpTestSucceeded : True` confirms TCP connectivity only, not PostgreSQL authentication or privileges.

**Location: Eclipse SQL Scrapbook.**

1. Open **Window → Perspective → Open Perspective → Other → Database Development**.
2. In Data Source Explorer, create a PostgreSQL connection with the company-provided host, port, database, username and password. Use the approved JDBC driver/TLS settings.
3. Test the connection. Open the SQL editor/Scrapbook and select that remote connection.
4. Execute this read-only query:

```sql
SELECT current_database(), current_user,
       inet_server_addr(), inet_server_port();
```

Check the database name, connected role and server address/port against the approved target. Verify the configured hostname in the connection profile too.

### Step 4 — Initialize schemas and tables (only for an approved empty database)

**Location: Eclipse SQL Scrapbook.**

Open and execute the complete file:

```text
database/initialize-baseltrack-remote.sql
```

This is the consolidated SQL containing the 25 existing source sections, seven schemas, 83 application tables, current migrations, constraints, indexes and mandatory reference data. It includes the current Reporting workflow structures.

Execute as one script in one database session/transaction. The file uses `BEGIN`/`COMMIT`; ensure your SQL client supports multi-statement SQL and `DO` blocks and does not independently commit individual statements. Stop on the first error and roll back the failed transaction before retrying.

- If the database is already initialized, skip this file and verify compatibility instead.
- If the database is partially initialized, obtain the required reviewed migrations; do not blindly rerun the baseline.
- If the account cannot create schemas/tables, ask the DBA to initialize the database.
- PostgreSQL role creation and grants are separate DBA operations. The initializer does not create the target database itself.

### Step 5 — Verify the database

**Location: Eclipse SQL Scrapbook.**

```text
database/verify-baseltrack-remote.sql
```

The documented verifier checks seven schemas, 83 tables, per-table column counts, critical columns, 67 named indexes, required key constraints, 55 expected foreign-key relationships, effective privileges and the development access fixture.

It is read-only and does not retrieve password hashes. Missing employee/bank data is expected before provisioning. Not every column type, index expression or constraint definition is automatically compared: inspect the printed definitions where required. Check effective privileges while connected as the actual `DB_USERNAME`; a DBA connection alone cannot prove the application account has access.

### Step 6 — Run simplified employee dry-run

**Location: PowerShell, project root.** Run before starting Identity, and only against an approved remote development database.

```powershell
.\scripts\initialize-development-access-remote.ps1 -EnvFile .env
```

This is the updated supported syntax. You no longer pass `ExpectedHost`, `ExpectedDatabase`, `ConfirmTarget`, `AuthorizationReference` or `ApprovedProposalSha256` as command-line parameters for the normal workflow.

The runner:

- Reads the five database settings from `.env` and constructs the JDBC URL in the process environment.
- Validates the target and checks the actual connected database.
- Performs a read-only preflight of password policy, permissions, fixture and conflicts.
- Checks the pinned proposal fingerprint internally in PowerShell and Java.
- Builds the Identity JAR if missing/stale; refuses unsafe rebuild of a running JAR.
- Uses a dedicated non-web Spring profile with local seeding, Eureka, mail and outbox delivery disabled.
- Closes the dedicated context and exits, according to the updated guide.

No employee rows should be inserted in dry-run. Stop and resolve any reported issue; do not modify existing data to force a pass.

### Step 7 — Employee apply: currently BLOCKED

**Location: PowerShell, project root.**

The simplified apply command is implemented:

```powershell
.\scripts\initialize-development-access-remote.ps1 -EnvFile .env -ApplyApproved
```

**Do not expect this command to create accounts today.** The currently pinned proposal authorizes local-only use. Both PowerShell and Java refuse remote apply until:

1. A separately approved development proposal names the exact remote `DB_HOST:DB_PORT/DB_NAME`.
2. The application owner reviews the proposal and updates the pinned fingerprint in both implementations through the authorized code-review process.

Do not change the proposal/fingerprint merely to bypass this restriction.

Once those prerequisites are satisfied, apply mode runs another read-only preflight, displays the database target, asks you to type the exact displayed `host:port/database`, and prompts for the genuine company approval reference. The reference is not logged or passed on the command line. No hash needs to be copied from the terminal.

The bootstrap then validates the application password, hashes it with BCrypt, and uses parameterized JDBC statements to create the approved fixture in one transaction. It verifies the results before commit; conflicting/partial fixtures are rejected, and an already matching fixture is a no-op.

**If the company has already provisioned suitable application accounts:** skip the demo-account bootstrap entirely and use those approved accounts. If there are no accounts and remote apply is blocked, arrange authorized account provisioning with the application owner/DBA before expecting Swagger login to work.

### Step 8 — Verify employees

**Location: Eclipse SQL Scrapbook.**

After authorized provisioning, run:

```text
database/verify-baseltrack-remote.sql
```

For the reviewed eleven-employee demo fixture, the intended result is:

- 11 development employees and 2 demo banks.
- 11 employee-role mappings and 14 employee-bank mappings.
- Approved role-permission mappings and the exact intended bank scopes.

These are fixture expectations, not proof that they exist in the remote database.

### Step 9 — Build and start applications

**Location: PowerShell, project root.**

If executable JARs are missing or outdated, stop affected applications first and build:

```powershell
mvn clean package -DskipTests
```

Skip the full rebuild if the existing JARs are current and only database credentials changed. `-DskipTests` is a quick packaging option, not evidence that tests passed.

```powershell
.\scripts\start-eureka.ps1 -EnvFile .env
.\scripts\start-business-services.ps1 -EnvFile .env
```

Wait for Eureka and service health/registration checks to succeed. The normal startup scripts do not create database objects or seed employees.

### Step 10 — Swagger login

**Location: browser.** Open http://localhost:8080/swagger-ui/index.html

Select Identity, execute `POST /api/auth/login`, provide the required `X-Correlation-Id` header (for example, `manual-login-001`) and an approved application account:

```json
{
  "username": "APPROVED_EMPLOYEE_ID",
  "password": "APPROVED_APPLICATION_PASSWORD"
}
```

Copy the returned `data.accessToken` into Swagger **Authorize**. For a bearer security scheme, paste the raw token, not an extra `Bearer` prefix. Verify the generated request includes the Authorization header, then execute `GET /api/profile`. Keep access/refresh tokens private.

### Which SQL and scripts should I NOT run?

| File | Rule |
|---|---|
| `database/initialize-baseltrack.sql` | Original `psql` entrypoint; not directly executable in Eclipse. Use the remote consolidated SQL. |
| Individual 25 source SQL files | Do not execute separately after running the consolidated initializer. |
| `database/initialize-development-access-remote.sql` | Do not execute; intentional fail-closed notice. |
| `database/02-create-database-roles.sql` | DBA only; contains placeholder passwords. |
| `database/03-grant-schema-permissions.sql` | DBA only; adapt to approved account/database model. |
| `database/04-grant-local-shared-account.sql` | Local shared-account setup, not a default remote grant script. |
| `scripts/initialize-baseltrack.ps1` | Local-only `psql` initializer; not for remote use. |
| `scripts/initialize-development-access.ps1` | Local-only provisioning; not for remote use. |
| `scripts/check-db-readiness.ps1` | Documented version requires `psql`; use Eclipse verification on company laptop. |

---

# PART B — Daily startup and individual service updates

## 3. Scenario: Start everything after opening the laptop

**Location: PowerShell, project root.**

```powershell
.\scripts\start-eureka.ps1 -EnvFile .env
.\scripts\start-business-services.ps1 -EnvFile .env
```

Documented order: Eureka → Identity → Configuration → Ingestion → Reconciliation → Calculation → Reporting → Notification → Gateway.

Open Swagger. No daily SQL initialization, employee provisioning or full Maven rebuild is needed.

## 4. Scenario: Everything is already running

If code/configuration did not change, simply use Swagger. The startup scripts reuse healthy processes. Running them again is not a guaranteed restart or redeployment of modified source code.

## 5. Scenario: Change Java code in one microservice

**Location: PowerShell, project root.**

1. Stop only the affected service (Section 9).
2. Rebuild that module.
3. Start only that module using the existing environment-aware script.
4. Verify health/readiness and Eureka registration.
5. Refresh Swagger and test.

The conservative explicit build commands below prevent accidentally running an old JAR. If the latest `start-service.ps1` is verified to compile/rebuild automatically, the separate package step may be redundant. Its latest implementation was not supplied with this update.

### Identity Service — port 8081

```powershell
mvn -pl identity-service -am package -DskipTests
.\scripts\start-service.ps1 -Service identity-service -EnvFile .env
```

### Configuration Service — port 8082

```powershell
mvn -pl configuration-service -am package -DskipTests
.\scripts\start-service.ps1 -Service configuration-service -EnvFile .env
```

### Ingestion Service — port 8083

```powershell
mvn -pl ingestion-service -am package -DskipTests
.\scripts\start-service.ps1 -Service ingestion-service -EnvFile .env
```

### Calculation Service — port 8084

```powershell
mvn -pl calculation-service -am package -DskipTests
.\scripts\start-service.ps1 -Service calculation-service -EnvFile .env
```

### Reconciliation Service — port 8085

```powershell
mvn -pl reconciliation-service -am package -DskipTests
.\scripts\start-service.ps1 -Service reconciliation-service -EnvFile .env
```

### Reporting Service — port 8086

```powershell
mvn -pl reporting-service -am package -DskipTests
.\scripts\start-service.ps1 -Service reporting-service -EnvFile .env
```

### Notification Service — port 8087

```powershell
mvn -pl notification-service -am package -DskipTests
.\scripts\start-service.ps1 -Service notification-service -EnvFile .env
```

### API Gateway — port 8080

```powershell
mvn -pl api-gateway -am package -DskipTests
.\scripts\start-service.ps1 -Service api-gateway -EnvFile .env
```

Stop after a failed build; do not start an old artifact. When a startup command occupies its terminal, use a separate PowerShell tab for health checks. Other healthy services do not need restarting if their contracts and configuration remain compatible.

## 6. Scenario: Eureka code changed or Eureka went down

Stop the verified Eureka process if it is running. For code changes:

```powershell
mvn -pl eureka-server -am package -DskipTests
.\scripts\start-eureka.ps1 -EnvFile .env
```

If it went down without any code change and the artifact is current, only the start command is needed.

Open http://localhost:8761/ and verify all eight Eureka clients register again. Existing clients normally re-register; restart only clients that fail to recover. If Eureka address, port, authentication or protocol changes, update and restart affected clients as well.

## 7. Scenario: Change two services or inter-service API contracts

For example, Identity and Reporting changed. Stop both, then:

```powershell
mvn -pl identity-service,reporting-service -am package -DskipTests
```

Start in separate terminals as required:

```powershell
.\scripts\start-service.ps1 -Service identity-service -EnvFile .env
```

After Identity is ready:

```powershell
.\scripts\start-service.ps1 -Service reporting-service -EnvFile .env
```

If only a Feign caller changes, rebuild/restart that caller. If a provider contract changes, coordinate provider and consumers. Update Gateway only if its routes, authorization, contracts or configuration change. Prefer compatible API changes.

## 8. Scenario: Entire backend or parent POM changed

Stop all affected applications before cleaning their artifacts.

```powershell
mvn clean package -DskipTests
.\scripts\start-eureka.ps1 -EnvFile .env
.\scripts\start-business-services.ps1 -EnvFile .env
```

For a module-only clean rebuild, stop the module first:

```powershell
mvn -pl reporting-service -am clean package -DskipTests
```

Avoid a full `mvn clean` while services depend on their `target` artifacts. Confirm a successful build before startup.

## 9. Stop one service safely

**Location: the terminal running that service.** Press `Ctrl+C` if available, and confirm any termination prompt.

If running in the background or Ctrl+C is unavailable, use a separate PowerShell window to identify the listening process. Example: Identity port 8081.

```powershell
Get-NetTCPConnection -LocalPort 8081 -State Listen |
    Select-Object LocalPort, OwningProcess
```

Substitute the actual PID in the next command (12345 is an example):

```powershell
Get-CimInstance Win32_Process -Filter "ProcessId = 12345" |
    Select-Object ProcessId, Name, CommandLine
```

Inspect privately; command-line arguments can contain sensitive data. Confirm this is the intended application/JAR. Prefer graceful shutdown; only if necessary, stop that verified process:

```powershell
Stop-Process -Id 12345
```

Recheck the port is free. Never stop every Java process or terminate an unrelated application just because its port is occupied.

## 10. Scenario: Run one service without the project script?

Generic Spring Boot commands (only when all required environment variables have been correctly prepared):

```powershell
mvn -f .\identity-service\pom.xml spring-boot:run
```

```powershell
java -jar .\identity-service\target\identity-service-1.0.0.jar
```

An IDE launch also requires the correct environment. BaselTrack startup scripts load private `.env` and derive the service-specific signing keys. Spring Boot does not automatically load an arbitrary root `.env`.

Prefer:

```powershell
.\scripts\start-service.ps1 -Service identity-service -EnvFile .env
```

---

# PART C — Configuration, SQL and access changes

## 11. Scenario matrix: what to rebuild and restart?

| Change | SQL? | Build? | Restart? |
|---|---|---|---|
| Controller, ServiceImpl, Repository | Only if schema changes | Yes | Affected service |
| DTO, Mapper, Enum | If stored values/schema change | Yes | Affected services/contract consumers |
| Entity field added/changed | Approved migration if required | Yes | Affected service |
| OpenFeign client | Usually no | Yes | Caller; provider if changed |
| Gateway filter or routes | Usually no | Yes | Gateway |
| Eureka Java code | No | Yes | Eureka |
| Module POM | No | Yes | Affected modules |
| Parent POM | No | Yes | Affected modules |
| Packaged `application.properties` | No | Yes | Affected service |
| External configuration / `.env` | No | No | Affected processes |
| Database hostname/port/account | Only if new target needs setup | No | All DB-connected services |
| JWT/HMAC/master secret | No | No | All affected signing/verification services |
| Gmail SMTP environment variables | No | No | Services using those settings |
| Database index only | Approved migration | No | Usually no |
| Database reference or business data | Authorized operation | No | Usually no; consider caches/tokens |
| Test code only | No | Not for running application | No |
| README / documentation | No | No | No |
| Jenkinsfile | No | Not for local app | No |
| Dockerfile / Containerfile | No | Image build for deployment | Container redeploy only |

## 12. Changed only database credentials

Stop the seven DB-connected services and Gateway for a clean transition. Update `.env` including consistent normal-runtime `DB_URL`, verify connectivity and schema/grants, then:

```powershell
.\scripts\start-business-services.ps1 -EnvFile .env
```

Eureka can stay running when unchanged. Login again through Swagger. No Java rebuild is needed solely for credential changes; no baseline SQL rerun if the target database is already ready.

## 13. Changed JWT/HMAC signing keys, SMTP or service properties

- **JWT/HMAC/master secret:** coordinate restart of all affected signing/verifying applications. A mismatch between caller and receiver can cause authentication errors. Obtain a fresh access token; do not regenerate keys casually.
- **SMTP:** restart only services actually consuming the changed mail settings, such as Identity or Notification when configured. Test only with an approved recipient.
- **Packaged properties/logging/Feign/retry/circuit-breaker settings:** rebuild/restart affected module.
- **External runtime properties:** restart affected process; no package build if source/artifact unchanged.
- **Port, route or Eureka discovery changes:** also update and restart any affected callers, Gateway or clients.

## 14. Added a column, table, constraint or index

The documented configuration uses:

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.sql.init.mode=never
```

Startup validates schema mappings; it does not create or migrate objects.

**Location: Eclipse SQL Scrapbook** for the approved SQL migration. Example only:

```sql
ALTER TABLE identity_schema.users
ADD COLUMN IF NOT EXISTS example_field VARCHAR(100);
```

For a new index, example only:

```sql
CREATE INDEX IF NOT EXISTS idx_example
ON identity_schema.users(status);
```

Do not execute these example statements as actual project changes. Apply only the reviewed migration, after checking the target, authorization and compatibility with running services. Coordinate locks/downtime and grants with the DBA. Verify the new structure, rebuild/restart affected Java modules when needed, and update the maintained baseline/verifier for future fresh databases.

For index-only changes, generally no Java rebuild/restart is necessary. Never rerun the entire initializer for one schema change. Never switch Hibernate to `create`, `create-drop` or `update` as a workaround for missing objects.

## 15. Inserted records, added employees, changed permissions

Prefer approved APIs/provisioning workflows for application data. Ordinary data updates do not require rebuild/restart, but caches and JWT claims may need refreshing.

Use authorized Identity-management APIs for adding individual employees where supported. Do not rerun the eleven-employee bootstrap merely to add one employee. Do not insert plaintext passwords or supplied hashes through SQL Scrapbook.

For a new application permission required by code, coordinate reference-data migration, Gateway and service authorization changes, rebuild affected modules, issue a fresh token and test both allowed and denied requests.

## 16. Added a new REST API

Implement controller/service/repository/DTO/validation/exception handling as required. Apply approved database changes only when needed. Configure authorization and Gateway routing if required. Rebuild/restart affected applications, refresh Swagger and verify its OpenAPI document. Swagger is generated by the running services; no separate Swagger server is necessary.

---

# PART D — Maven, tests and coverage

## 17. Verify installed tools

**Location: PowerShell.**

```powershell
java -version
mvn -version
$env:JAVA_HOME
Get-Command java
Get-Command mvn
```

Java 17 and Maven are the documented prerequisites for this remote setup. The optional coverage aggregation command also requires Node.js.

## 18. Maven commands

| Command | Purpose |
|---|---|
| `mvn clean` | Remove generated `target` artifacts |
| `mvn compile` | Compile main sources |
| `mvn test` | Execute configured unit tests |
| `mvn package` | Package artifacts, normally with tests |
| `mvn verify` | Run configured verification lifecycle |
| `mvn install` | Install artifacts in local Maven repository |
| `mvn clean package -DskipTests` | Clean package without executing tests |
| `mvn clean test` | Clean and run tests |
| `mvn clean verify` | Clean and run configured verification |

`-pl` selects module(s); `-am` adds required reactor dependencies. `-DskipTests` skips test execution, but normally still compiles test sources.

### Selected module build and tests

```powershell
mvn -pl identity-service -am package -DskipTests
mvn -pl identity-service test
mvn -pl identity-service,configuration-service test
```

### Specific test class or method (replace placeholders)

```powershell
mvn -pl identity-service "-Dtest=YourTestClass" test
mvn -pl identity-service "-Dtest=YourTestClass#yourTestMethod" test
```

### Entire project tests and coverage

Run only with mocks or an isolated, authorized test database. Do not run DB-mutating tests against the shared company database. Use a separate build workspace or stop applications before a clean build.

```powershell
mvn clean test
mvn jacoco:report
.\scripts\generate-jacoco-test-source-reports.ps1
node .\scripts\aggregate-jacoco-local.cjs
```

The last two commands require the documented scripts and Node.js. Keep production-source coverage separate from test-source coverage. Rebuild runnable JARs after a clean test lifecycle if needed. A successful skipped-test build is not a passing test suite.

---

# PART E — Health checks and troubleshooting

## 19. Check application ports and Java processes

**Location: PowerShell.**

```powershell
Get-NetTCPConnection -State Listen |
    Where-Object { $_.LocalPort -in @(8080,8081,8082,8083,8084,8085,8086,8087,8761) } |
    Select-Object LocalPort, OwningProcess |
    Sort-Object LocalPort
```

```powershell
Get-Process java,javaw -ErrorAction SilentlyContinue
```

Listening ports alone do not establish application health.

## 20. Check individual and all application health

```powershell
Invoke-RestMethod http://localhost:8081/actuator/health
Invoke-RestMethod http://localhost:8081/actuator/health/readiness
```

```powershell
$ports = @(8761,8080,8081,8082,8083,8084,8085,8086,8087)
foreach ($port in $ports) {
    try {
        $health = Invoke-RestMethod -Uri "http://localhost:$port/actuator/health" -TimeoutSec 5
        Write-Host "${port} : $($health.status)"
    }
    catch {
        Write-Host "${port} : HEALTH CHECK FAILED"
    }
}
```

Expected for healthy applications: `UP`. If endpoints are secured/disabled, use approved access rather than disabling security.

```powershell
Invoke-RestMethod -Uri http://localhost:8761/eureka/apps
```

Expect eight registered client applications after startup. Verify readiness and actual API behavior as well.

## 21. Open Swagger and API documents

**Location: browser or PowerShell.**

```powershell
Start-Process "http://localhost:8080/swagger-ui/index.html"
Start-Process "http://localhost:8761/"
```

- Gateway OpenAPI: http://localhost:8080/v3/api-docs
- Identity through Gateway: http://localhost:8080/identity-service/v3/api-docs
- Replace `identity-service` with the appropriate business service for its proxied OpenAPI.

If Swagger shows old APIs, verify the running artifact, stop/rebuild/start affected service, confirm its OpenAPI document, refresh browser. Restart Gateway only if required by its changes or recovery.

## 22. Troubleshooting matrix

| Issue | What to check / do |
|---|---|
| Port already in use | Identify PID, verify it is the intended old process, stop safely and restart only that service. |
| Eureka DOWN | Start Eureka, verify clients re-register. Restart only failed clients as needed. |
| One service DOWN | Check that service's logs/readiness, fix cause, rebuild if code changed and start it individually. |
| `psql` not recognized | Expected on company laptop; use Eclipse consolidated/verification SQL and JDBC runner. |
| Network timeout/refused | VPN, firewall, hostname, port, database availability; `Test-NetConnection`. |
| Unknown host | Verify company DNS/hostname. |
| Password authentication failed | Confirm private DB credentials and target; never print passwords. |
| Database does not exist | Check database name; DBA creates approved target database. |
| Permission denied (schema/table/sequence) | Ask DBA to verify effective grants for actual application account. |
| Hibernate missing table/column | Check target and approved migration; do not change `ddl-auto` to create/update. |
| Employee dry-run conflict | Stop; review with owner/DBA; no destructive edits to force provisioning. |
| Remote apply rejected due to local-only proposal | Expected current safety restriction; use dry-run only until separately approved target proposal and reviewed fingerprint update. |
| Bootstrap JAR in use | Stop verified Identity process before provisioning/build; do not terminate all Java processes. |
| Stale code after startup | Old process may have been reused; stop, rebuild and start selected service. |
| Swagger login 401 | Confirm approved user/password; for protected requests obtain fresh token and ensure Authorization header is sent. |
| Swagger 403 | Check role, permission, bank scope and workflow authorization. |
| Swagger 503/504 | Check provider readiness, Eureka registration, Gateway route and timeouts. |

Common status codes: `400` invalid request, `401` authentication failure, `403` forbidden, `404` route/resource missing, `409` conflict, `500` internal error, `502` bad upstream response, `503` unavailable, `504` gateway timeout.

---

# PART F — Development fixture and Git/deployment

## 23. Development employee reference (not automatic remote authorization)

| Employee | Role | Intended demo bank access |
|---|---|---|
| EMP1001 | Super Admin | DEMO001, DEMO002 |
| EMP1002 | Regulatory Admin | DEMO001, DEMO002 |
| EMP1003 | Data Operations Analyst | DEMO001 |
| EMP1004 | Data Quality Analyst | DEMO001 |
| EMP1005 | Regulatory Reporting Analyst | DEMO001 |
| EMP1006 | Risk Analyst | DEMO001 |
| EMP1007 | Finance Approver | DEMO001 |
| EMP1008 | Compliance Officer | DEMO001 |
| EMP1009 | Senior Manager | DEMO001 |
| EMP1010 | Auditor | DEMO001, DEMO002 |
| EMP1011 | Regulatory Reviewer | DEMO001 |

The current proposal for these synthetic employees is local-only. Never use demo credentials in production. For a company database, use already approved accounts or complete the separate target-specific authorization process.

## 24. Git commands

**Location: PowerShell, project root.**

```powershell
git branch --show-current
git status
git diff
git fetch origin
git pull --no-rebase
```

`fetch` downloads remote information without merging. `pull --no-rebase` merges from the configured upstream; preserve or commit intended local changes first. After a pull, rebuild/restart only changed applications and coordinate any migrations.

Example: commit intended Identity changes.

```powershell
git add identity-service/
git diff --cached
git commit -m "Update identity service"
git push
```

New branch without upstream:

```powershell
git push -u origin HEAD
```

Never commit `.env`, passwords, tokens, signing keys, generated artifacts or sensitive runtime logs. Review staged changes before committing.

## 25. Jenkins and Podman

Not required for current local Swagger testing. Local application startup is PowerShell → Java/Maven → Spring Boot → remote PostgreSQL.

For future deployment, use the approved Jenkins pipeline and Podman build/registry/deploy workflow for DEV or STAGE. A local build or Swagger test does not deploy to a company server. Do not execute deployment or database migration against company environments without authorization. Deployment scripts/agent labels/credentials are not verified in this update.

---

# PART G — Final cheat sheet

## 26. What runs automatically and what is manual?

| File | Execution |
|---|---|
| `scripts/load-env.ps1` | Called by startup/bootstrap scripts |
| `scripts/start-service.ps1` | Called by startup scripts or manually for one service |
| `scripts/start-eureka.ps1` | Manually in PowerShell |
| `scripts/start-business-services.ps1` | Manually in PowerShell |
| `database/initialize-baseltrack-remote.sql` | Manually in Eclipse, approved new database only |
| `database/verify-baseltrack-remote.sql` | Manually in Eclipse, read-only |
| `scripts/initialize-development-access-remote.ps1` | Manually in PowerShell; dry-run supported, remote apply currently blocked |
| `database/initialize-development-access-remote.sql` | Intentionally blocked; do not run |
| `RemoteDevelopmentAccessBootstrap.java` | Invoked by the dedicated runner; do not run manually |
| Original local-only initializer / access bootstrap | Local workflow only |
| Coverage and API test scripts | Manual, isolated authorized test environment |

## 27. Commands to memorize

**Daily startup — PowerShell, project root**

```powershell
.\scripts\start-eureka.ps1 -EnvFile .env
.\scripts\start-business-services.ps1 -EnvFile .env
```

**Individual service update — stop it first, then PowerShell**

```powershell
mvn -pl identity-service -am package -DskipTests
.\scripts\start-service.ps1 -Service identity-service -EnvFile .env
```

Replace `identity-service` with the desired business service or Gateway. For Eureka, use `start-eureka.ps1`.

**New remote DB — Eclipse SQL Scrapbook**

```text
database/initialize-baseltrack-remote.sql
database/verify-baseltrack-remote.sql
```

**Employee read-only preflight — PowerShell, project root**

```powershell
.\scripts\initialize-development-access-remote.ps1 -EnvFile .env
```

**Employee apply — future approved target only; currently refused**

```powershell
.\scripts\initialize-development-access-remote.ps1 -EnvFile .env -ApplyApproved
```

**Full rebuild — stop affected applications first**

```powershell
mvn clean package -DskipTests
```

**Identify old process / check health**

```powershell
Get-NetTCPConnection -LocalPort 8081 -State Listen
Invoke-RestMethod http://localhost:8081/actuator/health
```

**Swagger:** http://localhost:8080/swagger-ui/index.html  
**Eureka:** http://localhost:8761/

## 28. Remember the correct sequence for each situation

| Situation | Sequence |
|---|---|
| New authorized empty remote DB | Credentials/grants → configure `.env` → Eclipse initialize → Eclipse verify → optional JDBC dry-run → authorized provisioning when permitted → verify → start apps → Swagger |
| Existing compatible remote DB | Configure `.env` → verify connection/schema/grants/accounts → start apps → Swagger |
| No approved employees | Dry-run if authorized; arrange approved provisioning. Current local-only proposal blocks remote apply. |
| Daily startup | Eureka → business services/Gateway → Swagger |
| Single service change | Stop service → rebuild service → start service → verify health/registration → Swagger |
| Eureka change | Stop Eureka → rebuild Eureka → start Eureka → verify clients |
| Only `.env` changed | Stop/restart affected services with updated environment; no rebuild |
| New DB column/table | Approved migration → verify → rebuild/restart affected Java services |
| Index or data change | Approved SQL/API operation → verify; usually no rebuild/restart |
| Only Swagger testing | No rebuild, no restart, no schema initialization |

## 29. Verification status and source notes

This cheat sheet incorporates the updated **BaselTrack Remote Database Setup Guide** (`database/REMOTE_DATABASE_SETUP_GUIDE.md`), the older **BaselTrack Remote PostgreSQL Setup and Swagger Guide** (which now points to the newer guide), the supplied implementation update, and the previously documented service startup workflow.

Reported checks: Identity compilation, PowerShell syntax, URL construction and whitespace checks passed. No tests, SQL execution, live database connection, `.env` changes or application startup were performed for that update. The current remote apply restriction is intentional.

The actual remote database state, privileges, employee provisioning, Eclipse execution behavior and live bootstrap lifecycle remain to be verified in the authorized environment. The individual-service commands are from earlier project documentation; the explicit package step is a conservative recommendation because the latest automatic stale-artifact behavior of the normal startup script was not independently verified here.

**Final rule:** database initialization is one-time, daily startup is two commands, and a single service change normally requires only that service's rebuild and restart.
