# BaselTrack — Complete End-to-End Project Flow

**Workspace:** `C:\Users\hp\Downloads\merge-final\merge\backend-tested\backend-tested`  
**Repository:** `RangaRaju99/micro-basel`  
**Document scope:** Current source plus latest verified local runtime/database state.

This document describes every major application component, the paths that currently work,
the end-to-end regulatory workflow, and the dependencies that intentionally stop a workflow
from becoming a false success.

## 1. Executive summary

BaselTrack is a Java 17/Spring microservices application for a controlled Basel regulatory
workflow. It contains nine Maven modules:

| Module | Role | Local port |
|---|---|---:|
| Eureka Server | Service discovery | 8761 |
| API Gateway | Public edge, JWT/RBAC/bank scope, HMAC signing, Swagger | 8080 |
| Identity Service | Users, roles, banks, sessions, refresh/logout, JWT issuance | 8081 |
| Configuration Service | Modules, Code Masters, configurations, audit and lookups | 8082 |
| Ingestion Service | Sources, feeds, schedules, uploads and submission lifecycle | 8083 |
| Calculation Service | Calculation runs, summaries, locks, snapshots and approvals | 8084 |
| Reconciliation Service | DQ, validation, reconciliation, variance and investigations | 8085 |
| Reporting Service | Requests, templates, reports, workflows and supporting documents | 8086 |
| Notification Service | Notification and query records | 8087 |

The public application entry point is the API Gateway. Eureka is infrastructure. The seven
business services are not intended to receive external JWT or client identity headers directly.

At the latest verified campaign:

- All nine health endpoints were UP.
- All eight Eureka application clients were registered UP.
- Seven Gateway-proxied OpenAPI documents were available.
- 250 live operations were published.
- 245 operations were protected and five Identity authentication operations were public.
- All 245 protected operations rejected a missing JWT with HTTP 401.
- Eleven employee accounts, two banks and existing role/permission mappings worked.
- The two latest source fixes were rebuilt and restarted: Ingestion and Calculation.
- No synthetic source/feed record remained after campaign cleanup.

## 2. Technology stack

| Area | Technology |
|---|---|
| Language/runtime | Java 17 compilation/runtime |
| Build | Maven multi-module reactor |
| Framework | Spring Boot 4.0.1 |
| Cloud | Spring Cloud 2025.1.0 |
| Gateway | Spring Cloud Gateway WebFlux |
| Discovery | Netflix Eureka |
| Security | Spring Security |
| JWT | JJWT 0.13.0, HS256, HS256 symmetric key |
| Internal trust | HMAC-SHA256 target-specific signing keys |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL, one database with seven service schemas |
| API documentation | Springdoc/OpenAPI 3.2.1 |
| Validation | Jakarta Validation |
| Mapping | MapStruct |
| Resilience | Resilience4j/OpenFeign |
| Tests | JUnit 5, Mockito, Spring Security Test |
| Coverage | JaCoCo |
| Local operations | PowerShell startup/check scripts |
| Deployment metadata | Docker/Podman/Jenkins files, prepared but not the primary runtime |

No Docker container is required for the local application.

## 3. Repository layout

The root POM aggregates:

- `eureka-server/`
- `api-gateway/`
- `identity-service/`
- `configuration-service/`
- `ingestion-service/`
- `calculation-service/`
- `reconciliation-service/`
- `reporting-service/`
- `notification-service/`

Supporting locations:

- `database/` — PostgreSQL schema, migration and reference SQL
- `scripts/` — environment loading, startup, initialization and verification
- `docs/` — architecture, matrices, implementation reports and Swagger guides
- `docs/swagger-testing/fixtures/` — generic structural file fixtures
- `logs/runtime/` — per-service runtime and startup evidence
- `target/` and per-module `target/` — build artifacts

The service source layout is standard:

```text
src/main/java/com/baseltrack/
  application main class
  config/
  controller/
  dto/request/
  dto/response/
  entity/
  exception/
  filter/
  mapper/
  repository/
  service/
  security/
```

## 4. Request and authentication flow

### 4.1 Login

1. A Swagger or HTTP client calls `POST /api/auth/login` through the Gateway.
2. Login is one of five public Identity authentication routes.
3. The Gateway does not require a JWT for login.
4. Identity verifies the employee username and password.
5. Identity verifies:
   - active user status
   - account-lock state
   - password expiration
   - password policy
   - approved role
   - bank access
   - permissions
6. Identity creates a UUID session and refresh-token record.
7. Identity issues an HS256 JWT access token containing:
   - `userId`
   - `subject/username`
   - `roles`
   - `permissions`
   - `bankIds`
   - `sessionId`
   - issuer
   - audience
   - issued-at
   - expiration
   - token type and JWT ID
8. Identity returns the access token, refresh token, user ID, username, role and bank access.

The access token is not returned with a public session ID by the login response shape. The
session UUID is available through authenticated session APIs or maintained inside the JWT.

### 4.2 Protected request

1. The client sends `Authorization: Bearer <access-token>` to the Gateway.
2. The Gateway:
   - removes untrusted identity headers
   - validates HS256
   - validates issuer
   - validates audience
   - validates expiration
   - validates required claims
   - verifies the active session with Identity
   - derives Gateway permissions and bank scope
   - performs URL-level RBAC
   - identifies the matching downstream target
   - removes or replaces spoofable identity headers
3. The Gateway adds signed trusted context such as:
   - authenticated user ID
   - username
   - roles
   - permissions
   - bank IDs
   - session ID
   - correlation/trace ID
   - target-specific HMAC signature
4. Eureka/LoadBalancer routes the request to the target business service.
5. The business service verifies its separate caller-target HMAC key.
6. It constructs a `GatewayPrincipal`.
7. It creates the local `Authentication`/`SecurityContext`.
8. It applies method-level `@PreAuthorize` checks and bank/resource authorization.
9. It executes the domain service.
10. It returns the standard BaselTrack API envelope or a typed failure response.

Business services do not validate external JWTs again.

### 4.3 Public routes

The five public operations are:

1. `POST /api/auth/login`
2. `POST /api/auth/refresh-token`
3. `POST /api/auth/forgot-password`
4. `POST /api/auth/reset-password/validate`
5. `POST /api/auth/reset-password`

Actuator health/readiness and Swagger/OpenAPI routes are also public according to the local
runtime configuration.

### 4.4 Refresh and logout

Refresh tokens are rotated:

1. The client presents the current refresh token.
2. Identity validates its hash, expiry and family.
3. Identity revokes the old refresh token.
4. Identity creates a replacement refresh token and updates the session.
5. Identity issues a new access token.
6. Reusing the old refresh token revokes the replacement family/session.

Logout:

1. The client calls `POST /api/auth/logout`.
2. It provides the session UUID.
3. Identity checks that the session belongs to the authenticated principal.
4. Identity marks the session logged out.
5. Identity revokes its refresh tokens.
6. Subsequent requests using that session become unauthorized.

### 4.5 Password recovery

Password recovery uses hashed, single-use reset tokens. Delivery depends on the configured SMTP
provider. If email is disabled or misconfigured, the application responds safely and does not
disclose an account or token.

## 5. Eureka and Gateway routing

Eureka exposes the registry on port 8761.

The Gateway routes business API paths as follows:

| Gateway path | Target service |
|---|---|
| `/api/auth/**`, `/api/banks/**`, `/api/profile/**`, `/api/roles/**`, `/api/users/**`, `/api/sessions/**`, `/api/password-policy/**` | Identity |
| `/api/modules/**`, `/api/code-masters/**`, `/api/configurations/**`, `/api/lookups/**`, `/api/audit-trails/**` | Configuration |
| `/api/source-systems/**`, `/api/data-feeds/**`, `/api/ingestion-schedules/**`, `/api/data-submissions/**`, `/api/ingestion/**` | Ingestion |
| `/api/dq/**`, `/api/reconciliation/**`, `/api/variance-analysis/**`, `/api/exceptions/**`, `/api/investigations/**`, `/api/root-causes/**`, `/api/approval-cases/**` | Reconciliation |
| `/api/calculations/**` | Calculation |
| `/api/report-templates/**`, `/api/report-requests/**`, `/api/report-template-versions/**`, `/api/reports/**`, `/api/supporting-documents/**`, `/api/workflows/**`, `/api/workflow-stage-masters/**` | Reporting |
| `/api/queries/**`, `/api/notifications/**` | Notification |

The Gateway exposes seven `/{service}/v3/api-docs` routes and a centralized Swagger selector.
It does not expose internal Identity session-validation or audit receiver endpoints.

## 6. Identity Service

### Present implementation

- Authentication:
  - login
  - refresh
  - logout
  - forgot password
  - reset-token validation
  - reset password
  - change password
- Profile
- User CRUD and activation/deactivation/unlock
- Bank CRUD and user-bank access
- Role CRUD and role permissions
- Password policy
- Password history
- Session listing/read/termination
- User dashboard
- JWT creation
- Authorization context
- Audit outbox
- Optional email delivery
- Development employee seeding

### Database entities

Identity tables include users, profiles, roles, permissions, role permissions, banks,
user-bank access, user roles, sessions, refresh tokens, password history, password reset
tokens, password policies, audit outbox and supporting records.

### Current provisioned data

The local development database contains:

- 11 employee users
- 2 banks: DEMO001 and DEMO002
- 16 roles
- 108 permissions, 106 active
- 235 role-permission links
- 11 user-role links
- 14 bank-access links

The eleven employees are:

| Employee | Role | Bank scope |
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

### Working flow

1. Employee logs in.
2. Profile and role/bank scopes are loaded.
3. JWT and session are created.
4. Gateway derives authorization.
5. Refresh rotates the session refresh-token family.
6. Logout or session revocation closes the session.

### Remaining boundaries

- Employee-eligibility contracts for individual workflow assignment are incomplete.
- Password reset delivery is disabled unless SMTP is configured.
- Primary employee accounts/passwords must not be changed during ordinary testing.

## 7. Configuration Service

### Present implementation

- Module master CRUD/read
- Code Master CRUD/read/list/delete
- Code Master CSV upload/export
- System configuration CRUD/read/history/dashboard/health
- Lookup behavior
- Audit trail CRUD/read/dashboard/export
- Internal audit receipt

The Configuration API is repository-backed and uses typed DTOs, mappers, services and exceptions.

### Database entities

- `module_masters`
- `code_masters`
- `system_configurations`
- `configuration_history`
- `audit_trails`
- supporting regulatory/configuration records

### Working read flow

1. EMP1001 or an authorized employee selects `configuration-service`.
2. Read modules.
3. Read Code Masters.
4. Read configurations.
5. Read lookups.
6. Read audit trails.

### Safe creation flow

1. Obtain an actual active module ID.
2. Create a synthetic Code Master with a DEMO/SWAGGER naming convention.
3. Retrieve and update only that record.
4. Create a non-financial configuration.
5. Retrieve configuration history.

Code Master deletion is fail-closed if usage cannot be verified. Configuration deletion is also
fail-closed until dependencies can be verified.

### Boundaries

No approved project-wide Basel code-value catalog exists. Do not invent regulatory codes or
policies. No financial policy configuration should be treated as an eligibility change.

## 8. Ingestion Service

### Present implementation

- Source-system CRUD
- Data-feed CRUD
- Ingestion schedule CRUD
- Schedule execute/pause/resume
- Schedule-run read
- Submission upload/bulk-upload
- Submission read/list/delete
- Submission validation
- Submission submit/reprocess/retry/archive
- Submission download
- Submission errors
- Feed/submission dashboards
- Ingestion statistics
- Local secure file storage
- SHA-256 checksums
- CSV structural parser

### Database entities

- `source_systems`
- `data_feeds`
- `ingestion_schedules`
- `ingestion_schedule_runs`
- `data_submissions`
- `submission_errors`

### Working setup flow

1. EMP1003 logs in.
2. A source system is created or selected.
3. The source system ID is saved.
4. A data feed is created for that source.
5. The feed ID is saved.
6. An ingestion schedule may be created for an active feed.
7. The schedule ID is saved.
8. A CSV submission is uploaded with sourceSystemId, feedId and reportingPeriod.
9. The submission ID is saved.
10. Submission details and errors can be read.
11. Dashboards and statistics can be read.

The latest fixes added explicit `@PathVariable("sourceSystemId")`,
`@PathVariable("feedId")` and `@PathVariable("scheduleId")` bindings.

### Submission state

A valid upload creates:

- `malwareScanStatus=UNVERIFIED`
- `submissionStatus=RECEIVED`
- `processingStatus=PENDING`
- `validationStatus=PENDING`

Validation requires `CLEAN`, but no malware-scanning provider or clean-marking API is available.

Therefore, the normal terminal state for a manual upload is an accepted, UNVERIFIED submission.
Do not proceed to:

- validate
- DQ handoff
- reconciliation
- calculation
- reporting

using the upload as if it were scanned or approved.

### Upload and schedule boundaries

- CSV is limited by file and aggregate size rules.
- Structural-only CSV parsing is not Basel IV business validation.
- XML/JSON/XLSX parser integrations are unavailable.
- External source acquisition is unavailable.
- Scheduled execution is blocked/fail-closed without a source connector.

## 9. Reconciliation and Data Quality Service

### Present implementation

- DQ file create/read/list
- Validation-rule create/update/read/list
- Validation-run execution/read/list
- Validation results
- Validation failures
- Validation issues
- DQ reporting readiness
- Reconciliation run create/read/list/dashboard
- Reconciliation results
- Variance analysis
- Exception categories
- Exception records
- Root-cause categories
- Investigation create/read/update/list
- Maker-checker approval cases
- Audit and dashboard operations

### Database entities

- `data_quality_files`
- `validation_rules`
- `validation_runs`
- `validation_results`
- `validation_issues`
- `reconciliation_runs`
- `reconciliation_results`
- `variance_analysis`
- `exception_categories`
- `business_exception_records`
- `root_cause_categories`
- `investigation_cases`
- `investigation_findings`
- `approval_cases`

### Working read flow

1. EMP1004 logs in.
2. Read DQ rules/dashboard/files/issues.
3. Read reconciliation dashboard/runs.
4. Read variance and exception data.
5. Read investigation and root-cause data.

### DQ creation flow

1. Create a quarantined DQ file with a source filename and checksum.
2. Create and validate a safe rule expression.
3. Execute validation only if the file is CLEAN or ELIGIBLE.
4. A run is persisted with a BLOCKED status if approved source content is unavailable.

The safe rule engine does not execute arbitrary scripts or external rule engines.

### Validated-risk-input handoff

`GET /api/dq/validated-risk-inputs` remains BLOCKED until:

- the validated-input contract is approved
- reconciliation approval evidence exists
- eligible source data exists

It must not be called a successful financial handoff.

### Reconciliation and variance boundaries

- Matching policies are unavailable.
- Reconciliation tolerances are unavailable.
- Approved datasets are unavailable.
- A reconciliation execution is persisted as BLOCKED.
- Variance classification uses exact zero and explicit amount values only.
- Regulatory thresholds are not invented.
- Investigation assignment is restricted to available authenticated identity context.

## 10. Calculation Service

### Present implementation

The 31 live operations are split across typed controllers for:

- execution
- input validation
- dependencies
- dashboards
- capital
- RWA
- liquidity
- leverage
- results
- status
- history
- locks
- snapshots
- approvals
- comparisons
- statistics
- failed results
- export

### Database entities

- `calculation_batches`
- `calculation_batch_modules`
- `calculation_runs`
- `calculation_history`
- `calculation_results`
- `calculation_approvals`
- `calculation_snapshots`
- `rwa_results`
- `capital_results`
- `liquidity_results`
- `leverage_results`

### Working read flow

1. EMP1006 or an authorized employee logs in.
2. Call `GET /api/calculations/dependencies`.
3. Read dashboard, history, failed runs and statistics.
4. Call the statistics endpoint without a date range.

The latest statistics fix avoids an unsupported PostgreSQL null-parameter JPA query. It now
loads authorized bank runs and filters with Java where appropriate.

### Execution flow

1. EMP1006 provides reportingPeriod, bankId and requested modules.
2. Calculation validates that bankId belongs to the principal.
3. It requires a real actor ID.
4. It rejects duplicate modules.
5. If upstream evidence is unavailable, it persists a BLOCKED batch and BLOCKED module outcomes.
6. It calls Reconciliation API 4.18 through typed Feign.
7. The provider's BLOCKED response is preserved.
8. No RWA, capital, liquidity or leverage result is invented.

### Approval boundaries

- Approval is not an automatic success for an eligible calculation.
- Locked state and approved evidence are required.
- Maker-checker and actor identity restrictions apply.
- Finance approval does not bypass upstream calculation eligibility.
- No eligible calculation exists in the current database.

## 11. Reporting Service

### Present implementation

- Report requests
- Report templates
- Report-template versions
- Template copies
- Report lifecycle
- Report details/audit/export/download
- Supporting-document metadata
- Workflow instances
- Workflow stages
- Workflow assignments
- Stage approvals/rejections
- Workflow dashboards
- Approval history
- Supporting-document metadata
- Reporting workflow queries
- Stage permissions

### Database entities

- `report_requests`
- `report_templates`
- `report_template_versions`
- `regulatory_reports`
- `supporting_documents`
- `workflow_instances`
- `workflow_stages`
- `workflow_assignments`
- `workflow_assignment_history`
- `workflow_approval_history`
- `workflow_queries`
- `workflow_query_history`

### Working metadata flow

1. EMP1005 reads existing report templates and requests.
2. An authorized employee creates a report request with:
   - `reportType`
   - `reportName`
   - `reportingPeriod`
   - optional priority and remarks
3. An approved template/owner creates a template.
4. A template version is created in DRAFT.
5. The approved version must be APPROVED.
6. A report-generation attempt requires:
   - approved templateVersionId
   - reportingPeriod
   - approved calculationResultId
   - real Regulatory Reporting Analyst identity
7. The current source persists the report with:
   - `generationStatus=BLOCKED`
   - `approvalStatus=PENDING`
   - `submissionStatus=NOT_SUBMITTED`
   - no file reference

Direct report approval is disabled. Stage-aware workflow approval must be used.

### Reporting workflow

The approved sequence is:

1. EMP1005 / Regulatory Reporting Analyst — report generation/request
2. EMP1006 / Risk Analyst — risk review
3. EMP1007 / Finance Approver — finance review
4. Internal regulatory-review gate — satisfied after risk and finance
5. EMP1008 / Compliance Officer — compliance clearance
6. EMP1009 / Senior Manager — management approval
7. EMP1005 / Regulatory Reporting Analyst — authorized internal submission
8. EMP1011 / Regulatory Reviewer — independent post-submission review

This sequence cannot execute without:

- a genuine approved calculation snapshot
- a genuine approved template version/content
- a configured renderer
- a Reporting workflow instance
- authenticated stage identities
- Independent roles and non-self-approval

Direct external filing is blocked.

### Reporting queries

Reporting workflow queries are stored in Reporting tables:

- `workflow_queries`
- `workflow_query_history`

They are tied to workflow and report state. They are not the same resources as Notification
Service queries.

### Boundaries

- No report/request/workflow fixtures exist.
- No renderer exists.
- No Calculation snapshot handoff contract exists.
- No Identity employee-eligibility contract exists for individual assignment.
- External filing is blocked.
- Supporting documents remain UNVERIFIED.

## 12. Notification Service

### Present implementation

- Regulatory/query retrieval
- Query create/update/status
- Query assignments
- Assignment history
- Query clarifications
- Query responses
- Attachments
- Attachment metadata
- Query status history
- Notifications
- Aging, dashboard and metrics
- Notification in-application record creation

### Database entities

- `regulatory_queries`
- `query_assignments`
- `query_responses`
- `query_clarifications`
- `query_status_history`
- `query_attachments`
- `notifications`

### Working read flow

Authorized employees can read notification/query dashboards and records only when records exist.
No seeded Notification records exist.

### External delivery boundaries

- Email, SMS, push, attachment malware scanning and external delivery providers are unavailable.
- `POST /api/notifications/send` is present in OpenAPI but is denied by Gateway default-deny
  because no Gateway permission mapping exists.
- Database notification records do not prove external delivery.

### Query distinction

The Notification `/api/queries/**` API is separate from Reporting
`/api/workflows/{workflowId}/queries/**`.

Do not combine records, IDs or workflow state between these services.

## 13. Database design

There is one local PostgreSQL database, `baseltrack`, with one schema per service:

| Service | Schema |
|---|---|
| Identity | `identity_schema` |
| Configuration | `configuration_schema` |
| Ingestion | `ingestion_schema` |
| Reconciliation | `reconciliation_schema` |
| Calculation | `calculation_schema` |
| Reporting | `reporting_schema` |
| Notification | `notification_schema` |

The services use scalar IDs across schemas rather than cross-schema JPA relationships.

At the latest applied migration state:

- 83 application tables
- 12 tables contain records
- 71 tables are empty
- 2 banks
- 11 users
- 16 roles
- 108 permission definitions
- 106 active permissions
- 235 role-permission links
- 11 user-role links
- 14 bank-access links

Business/workflow fixture tables remain empty unless the user creates explicitly authorized
synthetic records.

## 14. Swagger and API documentation

Centralized Swagger is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

The seven definitions are:

- `identity-service`
- `configuration-service`
- `ingestion-service`
- `reconciliation-service`
- `calculation-service`
- `reporting-service`
- `notification-service`

Protected operations have effective `bearerAuth` security requirements. Public Identity auth
operations are exempt.

After Authorize:

- paste only the raw access token
- Swagger adds the Bearer prefix
- the generated cURL must contain `Authorization: Bearer <token>`
- Swagger must not send internal identity or HMAC headers

Current operation counts:

| Service | Operations |
|---|---:|
| Identity | 35 |
| Configuration | 30 |
| Ingestion | 35 |
| Reconciliation | 38 |
| Calculation | 31 |
| Reporting | 49 |
| Notification | 32 |
| Total | 250 |

## 15. RBAC model

There are two separate authorization layers:

### Gateway

- JWT authentication
- URL-level permission mapping
- public-route exemption
- session verification
- bank scope
- route-to-service signing

### Business service

- HMAC/signature verification
- trusted internal principal
- `SecurityContext`
- `@PreAuthorize`
- resource/bank checks
- workflow/stage guards

An authenticated employee may hold a permission but still lack the required bank scope.
Conversely, bank scope alone is not permission.

Super Admin grants broad permissions locally but is not allowed to bypass:

- maker-checker
- report stage roles
- bank-level authorization
- resource ownership
- workflow separation

## 16. Feign and service-to-service communication

Service-to-service communication uses separate target-specific HMAC keys.

Known communication paths include:

- Gateway to each business service
- Identity to Configuration for audit delivery
- Calculation to Reconciliation for validated-risk inputs

Feign clients propagate:

- authenticated identity
- roles
- permissions
- bank access
- trace/correlation ID

Each service validates the caller/target key pair. `JWT_SECRET` is not reused for internal signing.

## 17. Complete business flow

The intended end-to-end architecture is:

```text
Employee
  -> Login
  -> Identity session/JWT
  -> Gateway JWT/HMAC/RBAC/bank validation
  -> Eureka service routing
  -> Configuration/reference setup
  -> Ingestion source/feed/upload
  -> Malware scan (currently unavailable)
  -> DQ validation (currently requires approved evidence)
  -> Reconciliation (currently BLOCKED)
  -> Calculation eligibility and execution (currently BLOCKED)
  -> Reporting request/template
  -> Report generation (currently BLOCKED)
  -> Risk approval
  -> Finance approval
  -> Compliance clearance
  -> Management approval
  -> Internal submission
  -> Independent regulatory review
  -> External filing (currently unavailable)
```

The implemented chain stops at each unavailable or unapproved provider. It does not fabricate
financial data or a successful downstream status.

## 18. What is fully working

The latest runtime evidence shows these areas are working:

- Maven source compilation and module builds
- Eureka service discovery
- API Gateway startup
- Gateway routes
- Centralized Swagger/OpenAPI
- HS256 JWT validation
- Login for eleven employees
- Profile access
- Refresh rotation
- Refresh replay revocation
- Logout
- Bank/role retrieval
- Permission and bank-scope claims
- RBAC denials
- URL-level Gateway authorization
- Internal HMAC verification
- Bank-scoped reads
- Configuration read APIs
- Ingestion source/feed/schedule route binding
- Ingestion upload storage and lifecycle
- Ingestion dashboards
- Calculation statistics
- Reconciliation and Calculation read APIs
- Controlled BLOCKED DQ/calculation outcomes
- Reporting state guards and workflow authorization
- Notification query read structure

## 19. What is implemented but not end-to-end working

| Area | Working portion | Missing |
|---|---|---|
| Password recovery | Token lifecycle and reset implementation | Active SMTP delivery |
| Ingestion | Local upload, CSV structural parser, lifecycle | Malware scanner and external source connector |
| DQ | Rules, file state, runs and reports | Approved datasets and matching policy |
| Reconciliation | Repository and state transitions | Approved matching/tolerance evidence |
| Calculation | Typed execution, state and statistics | Approved validated inputs/policy versions |
| Reporting | Requests, templates, reports and workflow entities | Calculation snapshot, template content and renderer |
| Workflow approval | Stage guard, role/actor and maker-checker logic | Genuine report/workflow fixtures |
| Notifications | Persisted query/notification models | External mail/SMS/push provider |
| External filing | Submission-status fail-closed response | Approved filing provider |
| Frontend | None in repository | UI application |

## 20. What is not present

Not found in the repository or runtime:

- No Basel IV financial data
- No approved matching rules
- No approved reconciliation tolerances
- No approved calculation policy/version catalog
- No Calculation snapshot-to-Reporting handoff implementation
- No identity eligibility contract for individual workflow assignment
- No approved report template content
- No report renderer
- No binary report files
- No external regulatory filing provider
- No malware scanner
- No ingestion source connector
- No configured external notification provider
- No frontend package or application
- No Docker/Postgres runtime dependency required for local startup

## 21. Build and test state

The latest known full-reactor verification in the Phase 22 report passed 2,414 tests with zero
failures, errors or skips. It also reported JaCoCo below the project's 95% line / 90% branch
targets.

The latest focused package builds after the route/statistics fixes passed:

- Ingestion: 344 tests
- Calculation: 312 tests

The latest API campaign summary:

- 250 operations published
- 245 protected and five public
- 245/245 unauthorized protected-route checks passed
- 95 read-only smoke checks passed
- 25 blocked/fixture-dependent checks
- 0 read-only smoke failures
- 79/79 identity/RBAC checks passed
- No secrets or tokens written into reports

Coverage remains below project targets. It is not evidence that every unseeded business flow
works.

## 22. Local startup

Safe startup scripts:

```powershell
.\scripts\start-eureka.ps1 -EnvFile .env
.\scripts\start-business-services.ps1 -EnvFile .env
```

Individual service startup:

```powershell
.\scripts\start-service.ps1 -Service api-gateway -EnvFile .env
.\scripts\start-service.ps1 -Service identity-service -EnvFile .env
```

Health checks:

```text
http://localhost:8761/actuator/health
http://localhost:8080/actuator/health/readiness
http://localhost:8081/actuator/health/readiness
http://localhost:8082/actuator/health/readiness
http://localhost:8083/actuator/health/readiness
http://localhost:8084/actuator/health/readiness
http://localhost:8085/actuator/health/readiness
http://localhost:8086/actuator/health/readiness
http://localhost:8087/actuator/health/readiness
```

Do not restart healthy services unnecessarily.

## 23. Safe operational sequence

The safest coherent manual sequence is:

1. Verify Eureka and health.
2. Open centralized Swagger.
3. Login EMP1001.
4. Authorize the access token.
5. Verify profile/banks/roles/users.
6. Switch to EMP1003.
7. Create one source and one feed.
8. Create one schedule.
9. Upload structural-only CSV.
10. Verify UNVERIFIED state.
11. Stop ingestion progression.
12. Switch to EMP1004 and read DQ/Reconciliation.
13. Switch to EMP1006 and read/verify calculation blockers.
14. Switch to EMP1005 and read Reporting metadata.
15. Switch to EMP1010 and verify Auditor read-only access.
16. Test 401/403/refresh/logout separately.

Do not proceed to report generation or workflow approval unless all prerequisites exist.

## 24. Key source locations

Architecture and security:

- `api-gateway/src/main/java/com/baseltrack/security/JwtAuthenticationFilter.java`
- `api-gateway/src/main/java/com/baseltrack/security/GatewayAuthorizationManager.java`
- `api-gateway/src/main/java/com/baseltrack/security/TargetedInternalRequestSigner.java`
- `api-gateway/src/main/resources/application.properties`

Identity:

- `identity-service/src/main/java/com/baseltrack/service/impl/AuthServiceImpl.java`
- `identity-service/src/main/java/com/baseltrack/security/JwtTokenService.java`
- `identity-service/src/main/java/com/baseltrack/security/GatewayHeaderAuthenticationFilter.java`

Ingestion:

- `ingestion-service/src/main/java/com/baseltrack/service/impl/IngestionServiceImpl.java`
- `ingestion-service/src/main/java/com/baseltrack/controller/`

Reconciliation:

- `reconciliation-service/src/main/java/com/baseltrack/service/impl/DqValidationServiceImpl.java`
- `reconciliation-service/src/main/java/com/baseltrack/controller/`

Calculation:

- `calculation-service/src/main/java/com/baseltrack/service/impl/CalculationExecutionServiceImpl.java`
- `calculation-service/src/main/java/com/baseltrack/service/impl/CalculationStatisticsServiceImpl.java`
- `calculation-service/src/main/java/com/baseltrack/repository/CalculationRunRepository.java`

Reporting:

- `reporting-service/src/main/java/com/baseltrack/service/impl/ReportServiceImpl.java`
- `reporting-service/src/main/java/com/baseltrack/service/impl/ReportWorkflowServiceImpl.java`
- `reporting-service/src/main/java/com/baseltrack/controller/`

Notification:

- `notification-service/src/main/java/com/baseltrack/controller/QueryController.java`
- `notification-service/src/main/java/com/baseltrack/service/NotificationService.java`

## 25. Manual Swagger documents

- [Manual Swagger execution guide](BASELTRACK_MANUAL_SWAGGER_EXECUTION_GUIDE.md)
- [Interactive Swagger guide](swagger-testing/manual-swagger-execution-guide.html)
- [Complete 250-operation reference](swagger-testing/05-COMPLETE-API-TESTING-REFERENCE.md)
- [Database readiness report](DATABASE_READINESS_REPORT.md)
- [Phase 22 implementation report](PHASE_22_IMPLEMENTATION_REPORT.md)
- [Gateway authorization matrix](GATEWAY_AUTHORIZATION_MATRIX.md)
- [RBAC permission matrix](RBAC_PERMISSION_MATRIX.md)

## 26. Final project conclusion

BaselTrack is a functioning local microservice/security platform with working discovery,
Gateway routing, JWT authentication, refresh/logout, RBAC, bank scope, Swagger, persistence,
typed service implementations and controlled blocker states.

It is not yet a complete working Basel IV regulatory calculation and filing system. The remaining
missing dependencies are not cosmetic:

- approved source and financial datasets
- approved matching and calculation policies
- malware verification
- calculation snapshot provenance
- report template content and renderer
- employee-eligibility contract
- external filing and notification providers

The correct implementation behavior is fail-closed. HTTP success envelopes or persisted
records must not be interpreted as approved regulatory success until the corresponding
business prerequisite and domain status are verified.
