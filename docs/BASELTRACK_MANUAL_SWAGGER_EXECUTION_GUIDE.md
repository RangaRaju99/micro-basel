# BaselTrack Manual Browser Swagger Execution Guide

This guide is a literal browser walkthrough for the current local BaselTrack application.
Use the centralized Gateway Swagger UI for every business API. Do not call a business-service
port directly.

Latest verified state:

- 250 published operations: 245 protected and five public.
- 245/245 unauthenticated protected checks returned 401.
- 95 read-only smoke checks passed; 25 remain fixture/provider-dependent.
- 79/79 employee and RBAC checks passed.
- All nine applications are healthy and all eight Eureka clients are registered.
- Browser Swagger authorization was not separately observed in the final automated campaign.

Classification meanings:

- **READY**: supported and executable.
- **CREATE DATA FIRST**: requires an earlier successful response ID.
- **NEGATIVE TEST**: expected 401, 403, 400, 404 or duplicate rejection.
- **BLOCKED**: external provider, approved dataset, snapshot, template or renderer unavailable.
- **NOT SUPPORTED**: route or contract is absent from the current application.

## 1. Open the application

Open:

- Eureka: <http://localhost:8761/>
- Centralized Swagger: <http://localhost:8080/swagger-ui/index.html>
- Swagger health/OpenAPI: <http://localhost:8080/v3/api-docs/swagger-config>

Verify Eureka lists one UP instance for:

```text
API-GATEWAY
IDENTITY-SERVICE
CONFIGURATION-SERVICE
INGESTION-SERVICE
CALCULATION-SERVICE
RECONCILIATION-SERVICE
REPORTING-SERVICE
NOTIFICATION-SERVICE
```

Do not restart healthy services. The private development employee password is:

```text
YOUR_DEVELOPMENT_PASSWORD
```

In Swagger, always enter the private password yourself. Do not paste it into documentation,
chat, browser local storage or log files.

## 2. Initial login and authorization

**Classification:** READY

**Employee:** EMP1001 / Super Admin

**Service:** `identity-service`

**API:** `POST /api/auth/login`

**Header:**

```text
X-Correlation-Id: swagger-demo-login-001
Content-Type: application/json
```

**Request body:**

```json
{
  "username": "EMP1001",
  "password": "YOUR_DEVELOPMENT_PASSWORD"
}
```

Browser actions:

1. Select `identity-service` in the Swagger definition selector.
2. Expand `POST /api/auth/login`.
3. Click **Try it out**.
4. Enter the header and request body.
5. Click **Execute**.
6. Verify HTTP 200 and `code: "LOGIN_SUCCESS"`.
7. Copy `data.accessToken` only.
8. Click **Authorize**.
9. Enter the raw access-token value, without quotes or a `Bearer ` prefix.
10. Click **Authorize**, then **Close**.

Save privately:

- `accessToken`
- `refreshToken`
- `userId`
- `bankAccess`
- session ID only if obtained from an authorized session-list API

The login response does not expose a session ID. Obtain one only from
`GET /api/sessions` after authorization.

**Verify generated cURL:** It must contain
`Authorization: Bearer <accessToken>`. It must not contain `X-User-Id`, `X-Bank-Ids`,
roles, permissions or internal-signing headers. `X-Correlation-Id` is allowed.

## 3. Phase A — Identity Service

All calls use the EMP1001 bearer token unless an employee switch is shown.

### Step A1 — Get profile

**Classification:** READY

**Service:** `identity-service`

**API:** `GET /api/profile`

**Parameters:** none

**Expected:** HTTP 200, `PROFILE_RETRIEVED`.

**Browser check:** The generated cURL must include the Authorization header.

### Step A2 — List banks

**API:** `GET /api/banks`

**Query parameters:**

| Name | Value |
|---|---|
| `status` | `ACTIVE` |
| `page` | `0` |
| `size` | `100` |
| `sortBy` | `name` |
| `sortDirection` | `ASC` |

Expected: HTTP 200. Save the numeric `bankId` for `DEMO001` and `DEMO002`.
Do not assume numeric IDs.

### Step A3 — Get DEMO001

**API:** `GET /api/banks/{bankId}`

**Path parameter:** insert the numeric `bankId` returned for `DEMO001`.

Expected: HTTP 200, bank code `DEMO001`.

### Step A4 — Get DEMO002

Repeat with the numeric `bankId` returned for `DEMO002`.

Expected: HTTP 200, bank code `DEMO002`.

### Step A5 — List roles

**API:** `GET /api/roles`

**Query parameters:**

| Name | Value |
|---|---|
| `page` | `0` |
| `size` | `100` |
| `sortBy` | `name` |
| `sortDirection` | `ASC` |

Save each role's numeric `roleId`. You need role IDs for the remaining identity reference
tests but must not recreate or update the approved roles.

### Step A6 — Get a role

**API:** `GET /api/roles/{roleId}`

Use the role ID for:

- Super Admin
- Regulatory Admin
- Data Operations Analyst
- Data Quality Analyst
- Regulatory Reporting Analyst
- Risk Analyst
- Finance Approver
- Compliance Officer
- Senior Manager
- Auditor
- Regulatory Reviewer

Expected: HTTP 200 and the role's permission list.

### Step A7 — List users

**API:** `GET /api/users`

**Header:** `X-Correlation-Id: swagger-demo-users-001`

**Query parameters:** leave optional filters blank; use `page=0`, `size=100`,
`sortBy=username`, `sortDirection=ASC`.

Save the numeric `userId` values for EMP1001 through EMP1011.

### Step A8 — Get EMP1001

**API:** `GET /api/users/{userId}`

**Path parameter:** numeric `userId` for EMP1001.

**Header:** `X-Correlation-Id: swagger-demo-user-emp1001`

Expected: HTTP 200.

### Step A9 — Get EMP1001 bank access

**API:** `GET /api/users/{userId}/banks`

**Path parameter:** EMP1001 `userId`.

Expected: HTTP 200 and both DEMO001/DEMO002 access records.

### Step A10 — Password policy

**API:** `GET /api/password-policy`

Expected: HTTP 200. Do not update the password policy.

### Step A11 — Sessions

**API:** `GET /api/sessions`

EMP1001 is authorized for session reads if `SESSION_READ` is granted. Use query
`page=0`, `size=100`, leave `userId` and `status` blank.

Save the UUID `sessionId` for the most recent authorized login if you intend to test logout.

### Step A12 — Users dashboard

**API:** `GET /api/users/dashboard`

Leave `bankId` blank for the aggregate view.

Expected: HTTP 200.

### Identity negative test

Switch to EMP1010 / Auditor. Execute `GET /api/users`; it should return 403
because the Auditor does not have `USER_READ`. Switch to EMP1001 only if mutation testing is
authorized. Do not deactivate, unlock or change primary employee accounts.

## 4. Phase B — Configuration

Return to EMP1001, then select `configuration-service`.

### Step B1 — List modules

**API:** `GET /api/modules`

Leave filters blank or use `page=0`, `size=100`, `sortBy=name`, `sortDirection=ASC`.

Expected: HTTP 200. Save a module ID only from the response. There are seven modules.

### Step B2 — List Code Masters

**API:** `GET /api/code-masters`

Use `page=0`, `size=100`, `sortBy=codeType`, `sortDirection=ASC`.

Before creation, the result may be empty.

### Step B3 — Create a disposable Code Master

**Classification:** READY / persistent demonstration record

**API:** `POST /api/code-masters`

**Header:** `X-Correlation-Id: swagger-demo-code-master-001`

**Request body:**

```json
{
  "codeType": "SWAGGER_DEMO",
  "codeValue": "SWAGGER_DEMO_001",
  "codeDescription": "Disposable BaselTrack Swagger demonstration code",
  "status": "ACTIVE"
}
```

Expected: HTTP 201 or 200. Save `data.id` as `codeId`.
Do not use this code in financial, reconciliation or regulatory calculations.

### Step B4 — Retrieve Code Master

**API:** `GET /api/code-masters/{codeId}`

Use `codeId` from Step B3.

### Step B5 — Update disposable Code Master

**API:** `PUT /api/code-masters/{codeId}`

**Header:** `X-Correlation-Id: swagger-demo-code-master-update-001`

**Request body:**

```json
{
  "codeValue": "SWAGGER_DEMO_001_UPDATED",
  "codeDescription": "Updated disposable BaselTrack Swagger demonstration code",
  "status": "ACTIVE"
}
```

### Step B6 — Lookups

**API:** `GET /api/lookups`

**Required query:** `lookupType=CODE_MASTER`

Optional: `moduleCode` may be left blank.

Expected: HTTP 200. The created Code Master should appear.

### Step B7 — List configurations

**API:** `GET /api/configurations`

Use `page=0`, `size=100`, `sortBy=configKey`, `sortDirection=ASC`.

### Step B8 — Create harmless configuration

**Classification:** READY / persistent demonstration record

**API:** `POST /api/configurations`

**Header:** `X-Correlation-Id: swagger-demo-config-001`

**Request body:**

```json
{
  "configKey": "SWAGGER_DEMO_001",
  "configValue": "SAFE_DEMONSTRATION_VALUE",
  "moduleId": 1,
  "description": "Disposable Swagger demonstration configuration"
}
```

Replace `moduleId` with an actual active module ID returned in Step B1. Do not use `1`
unless it is actually the module ID from this database.

Save `data.id` as `configId`.

### Step B9 — Retrieve configuration

**API:** `GET /api/configurations/{configId}`

Use the saved `configId`.

### Step B10 — Configuration history

**API:** `GET /api/configurations/{configId}/history`

Expected: HTTP 200 with the creation history record.

### Step B11 — Audit trail

**API:** `GET /api/audit-trails`

Use `page=0`, `size=100`, `sortBy=createdAt`, `sortDirection=DESC`.

Leave optional filters blank. Verify Configuration and Code Master audit entries if present.

## 5. Phase C — Regulatory administration

Switch to EMP1002 / Regulatory Admin.

**Login body:**

```json
{
  "username": "EMP1002",
  "password": "YOUR_DEVELOPMENT_PASSWORD"
}
```

Authorize the returned EMP1002 access token in the same Swagger tab.

**Supported EMP1002 operations:**

- `GET /api/report-templates`
- `GET /api/report-templates/{templateId}/versions`
- `GET /api/report-requests`

Template creation and template versions are mutation operations. Only execute them after
approved template content is available. Generic object-shaped Reporting schemas must not be
filled with empty JSON or invented regulatory fields.

**Classification:** READ READY when existing records exist; CREATE/BLOCKED otherwise.

## 6. Phase D — Ingestion

Switch to EMP1003 / Data Operations Analyst.

Login:

```json
{
  "username": "EMP1003",
  "password": "YOUR_DEVELOPMENT_PASSWORD"
}
```

Authorize the returned access token.

Select `ingestion-service`.

### Step D1 — List source systems

**API:** `GET /api/source-systems`

Use `status=ACTIVE`, `sourceType=API_TEST`, `page=0`, `size=100`,
`sortBy=code`, `sortDirection=ASC`.

### Step D2 — Create source system

**API:** `POST /api/source-systems`

**Header:** `X-Correlation-Id: swagger-demo-source-001`

**Request body:**

```json
{
  "sourceSystemCode": "SWAGGER_DEMO_SOURCE_001",
  "sourceSystemName": "Swagger Demo Source 001",
  "sourceType": "API_TEST",
  "description": "Disposable non-financial Swagger demonstration source",
  "status": "ACTIVE"
}
```

Save `data.id` as `sourceSystemId`.

### Step D3 — Retrieve source system

**API:** `GET /api/source-systems/{sourceSystemId}`

Use the saved sourceSystemId.

### Step D4 — Create data feed

**API:** `POST /api/data-feeds`

**Header:** `X-Correlation-Id: swagger-demo-feed-001`

**Request body:**

```json
{
  "feedCode": "SWAGGER_DEMO_FEED_001",
  "feedName": "Swagger Demo Feed 001",
  "sourceSystemId": 1,
  "feedType": "API_TEST",
  "fileFormat": "CSV",
  "status": "ACTIVE"
}
```

Replace `sourceSystemId` with the actual sourceSystemId from Step D2.

Save `data.id` as `feedId`.

### Step D5 — Retrieve data feed

**API:** `GET /api/data-feeds/{feedId}`

Use the saved feedId.

### Step D6 — Verify source/feed relationship

**API:** `GET /api/source-systems/{sourceSystemId}/feeds`

Use the saved sourceSystemId.

### Step D7 — Create controlled schedule

**API:** `POST /api/ingestion-schedules`

**Header:** `X-Correlation-Id: swagger-demo-schedule-001`

**Request body:**

```json
{
  "scheduleName": "Swagger Demo Daily Schedule 001",
  "feedId": 1,
  "frequency": "DAILY",
  "executionTime": "02:30",
  "status": "ACTIVE"
}
```

Replace `feedId` with the actual feedId.

Save `data.id` as `scheduleId`.

### Step D8 — Retrieve schedule

**API:** `GET /api/ingestion-schedules/{scheduleId}`

Use the saved scheduleId. It should return HTTP 200 after the path-binding fix.

### Step D9 — Upload synthetic CSV

**Classification:** READY transport test / STOP at UNVERIFIED

**API:** `POST /api/data-submissions`

**Consumes:** `multipart/form-data`

**Header:** `X-Correlation-Id: swagger-demo-upload-001`

| Form field | Exact value |
|---|---|
| `sourceSystemId` | saved sourceSystemId |
| `feedId` | saved feedId |
| `reportingPeriod` | `2026-12-31` |
| `fileMetadata` | leave blank or omit |
| `file` | `docs/swagger-testing/fixtures/structural-only-smoke.csv` |

Browser actions:

1. Click **Choose File**.
2. Select `structural-only-smoke.csv`.
3. Enter the numeric IDs.
4. Enter reportingPeriod `2026-12-31`.
5. Click **Execute**.

Expected: HTTP 201/200, `malwareScanStatus=UNVERIFIED`,
`submissionStatus=RECEIVED`, `processingStatus=PENDING`,
`validationStatus=PENDING`.

Save `data.id` as `submissionId`.

Stop here. Do not execute validate, submit or DQ handoff after UNVERIFIED.
No malware scanner is available to set `CLEAN`.

### Step D10 — Retrieve submission

**API:** `GET /api/data-submissions/{submissionId}`

Use the saved submissionId.

### Step D11 — Submission errors

**API:** `GET /api/data-submissions/{submissionId}/errors`

Use `page=0`, `size=100`.

### Step D12 — Ingestion dashboards

Run:

- `GET /api/ingestion/statistics`
- `GET /api/data-submissions/dashboard`
- `GET /api/data-feeds/dashboard`

Expected: HTTP 200 if data and bank scope are visible.

## 7. Phase E — Data Quality and Reconciliation

Switch to EMP1004 / Data Quality Analyst.

Login:

```json
{
  "username": "EMP1004",
  "password": "YOUR_DEVELOPMENT_PASSWORD"
}
```

Select `reconciliation-service`.

Read-only sequence:

1. `GET /api/dq/validation-rules`
2. `GET /api/dq/dashboard`
3. `GET /api/dq/issues`
4. `GET /api/dq/files`
5. `GET /api/reconciliation`
6. `GET /api/reconciliation/dashboard`
7. `GET /api/investigations`
8. `GET /api/exceptions`
9. `GET /api/exceptions/dashboard`
10. `GET /api/root-causes/master`
11. `GET /api/dq/validated-risk-inputs`

`GET /api/dq/validated-risk-inputs` is a controlled **BLOCKED** test until an approved
matching policy and eligible DQ evidence are available. Do not substitute the upload
submission ID as a DQ file ID.

## 8. Phase F — Calculation

Switch to EMP1006 / Risk Analyst.

Select `calculation-service`.

Run this read-only/controlled sequence:

1. `GET /api/calculations/dependencies`
2. `GET /api/calculations/dashboard`
3. `GET /api/calculations`
4. `GET /api/calculations/statistics`
5. `GET /api/calculations/failed`

The dependencies response reports `eligible=false`. Do not send fabricated RWA, capital,
liquidity or leverage inputs. The exact DTO fields must come from the live Swagger schema.
If an execution attempt is permitted, require an approved reporting period and bank ID,
and classify the result as `BLOCKED`, not successful calculation.

No calculation ID should be invented. Stop if no eligible calculation record exists.

## 9. Phase G — Finance approval

Switch to EMP1007 / Finance Approver.

Read available calculation records and details using:

- `GET /api/calculations`
- `GET /api/calculations/{calculationId}`
- `GET /api/calculations/{calculationId}/status`
- `GET /api/calculations/{calculationId}/audit`

Only approve or reject a calculation that has an actual eligible calculationId and the
required approved evidence. No eligible calculation exists in the current database.

## 10. Phase H — Reporting

Switch to EMP1005 / Regulatory Reporting Analyst.

Select `reporting-service`.

Run:

1. `GET /api/report-templates`
2. `GET /api/report-requests`
3. `GET /api/reports`
4. `GET /api/reporting/dashboard`
5. `GET /api/workflows`
6. `GET /api/workflow-stage-masters`

These should remain empty or fail closed until approved template/content, calculation
snapshot and renderer prerequisites exist.

Do not use empty JSON for Reporting generic object schemas. Do not treat report generation
as successful merely because HTTP 200 or an audit record is returned.

## 11. Phase I — Complete future approval sequence

The sequence is blocked until a genuine eligible report and workflow exist:

| Order | Employee | Stage |
|---:|---|---|
| 1 | EMP1005 | Report generation |
| 2 | EMP1006 | Risk review |
| 3 | EMP1007 | Finance review |
| 4 | SYSTEM | Internal regulatory gate |
| 5 | EMP1008 | Compliance clearance |
| 6 | EMP1009 | Management approval |
| 7 | EMP1005 | Authorized internal submission |
| 8 | EMP1011 | Independent post-submission review |

Use `POST /api/workflows/{workflowId}/approve` only for a real workflowId and
authenticated stage role. Use `POST /api/reports/{reportId}/submit` only after
all required approvals. Do not invent IDs or bypass maker-checker.

## 12. Phase J — Queries and notifications

Reporting workflow queries use:

```text
/api/workflows/{workflowId}/queries
/api/workflows/{workflowId}/queries/{queryId}/responses
/api/workflows/{workflowId}/queries/{queryId}/history
```

Notification queries use a separate:

```text
/api/queries/**
```

Do not interpret a Notification query as a Reporting workflow query.

EMP1011 / EMP1009 transitions are blocked by missing individual assignment eligibility
and existing workflow/query records. `POST /api/notifications/send` is default-denied by
the Gateway and must not be executed or bypassed.

## 13. Phase K — Auditor verification

Switch to EMP1010 / Auditor.

Select each service:

- Configuration: `/api/audit-trails`, `/api/audit-trails/dashboard`
- Ingestion: read submission and dashboard operations
- Reconciliation: read DQ, reconciliation and variance evidence
- Calculation: read calculation and audit evidence
- Reporting: read report, workflow and query history

Verify EMP1010 has DEMO001 and DEMO002 bank access through the login claim and bank APIs.

Negative test: execute `POST /api/users` or `POST /api/banks`; expect 403.

## 14. Authentication and security tests

For each test, capture only status/code/traceId:

| Test | Employee/token | Expected |
|---|---|---|
| Missing JWT | no Authorization header | 401 AUTHENTICATION_REQUIRED |
| Invalid JWT | `not-a-valid-jwt` | 401 |
| Expired JWT | correctly signed but expired token | 401 |
| Missing permission | EMP1010 calls `POST /api/users` | 403 |
| Cross-bank denial | use EMP1003 against DEMO002-only record | 403 if a scoped record exists |
| Refresh | call public refresh with refresh token | 200 and a different refresh token |
| Replay | reuse rotated refresh token | 401 INVALID_REFRESH_TOKEN |
| Logout | authorized session UUID | 200 LOGOUT_SUCCESS |
| Reuse revoked session | use token after logout | 401 |

Do not change employee passwords or lock primary accounts.

## 15. ID tracking sheet

| Identifier | Supplied by | Later use |
|---|---|---|
| DEMO001 bankId | `GET /api/banks` | Bank-scoped reads |
| DEMO002 bankId | `GET /api/banks` | Cross-bank negative test |
| EMP1001-EMP1011 userId | `GET /api/users` | Employee-specific reads |
| roleId | `GET /api/roles` | Role retrieval/negative role test |
| moduleId | `GET /api/modules` | Configuration creation |
| codeId | `POST /api/code-masters` | Code Master retrieval/update |
| configId | `POST /api/configurations` | Configuration history |
| sourceSystemId | `POST /api/source-systems` | Feed creation/retrieval |
| feedId | `POST /api/data-feeds` | Schedule/upload |
| scheduleId | `POST /api/ingestion-schedules` | Schedule retrieval/update |
| submissionId | `POST /api/data-submissions` | Submission retrieval/errors |
| dataQualityFileId | DQ handoff | DQ validation |
| validationRunId | DQ validation execution | Validation results |
| reconciliationId | Reconciliation execution | Reconciliation retrieval |
| calculationId | Calculation execution | Calculation retrieval |
| templateId | Template creation | Template versions |
| reportRequestId | Report request creation | Report generation |
| reportId | Report generation | Report retrieval/submission |
| workflowId | Workflow retrieval | Stage approval/query |
| queryId | Query creation | Response/history/resolution |

Do not assume IDs remain valid after database restoration or recreation.

## 16. Database verification

Run read-only SQL only:

```sql
BEGIN TRANSACTION READ ONLY;

SELECT b.bank_code, b.id, b.status
FROM identity_schema.banks b
ORDER BY b.id;

SELECT u.username, u.id, u.status
FROM identity_schema.users u
WHERE u.username LIKE 'EMP10%'
ORDER BY u.id;

SELECT code_type, code_value, id, status
FROM configuration_schema.code_masters
WHERE code_type = 'SWAGGER_DEMO';

SELECT config_key, id, module_id, status
FROM configuration_schema.system_configurations
WHERE config_key LIKE 'SWAGGER_DEMO%';

SELECT id, code, name, status
FROM ingestion_schema.source_systems
WHERE code LIKE 'SWAGGER_DEMO%';

SELECT id, code, name, source_system_id, status
FROM ingestion_schema.data_feeds
WHERE code LIKE 'SWAGGER_DEMO%';

SELECT id, data_feed_id, reporting_period, submission_status,
       processing_status, malware_scan_status
FROM ingestion_schema.data_submissions
WHERE original_file_name LIKE 'structural-only-smoke.csv';

ROLLBACK;
```

Do not display password hashes or signing material.

## 17. Part A / Part B API coverage

**Part A** above contains the primary sequential demonstration.

**Part B** is the complete live inventory of all 250 operations:

- [Complete 250-operation API reference](swagger-testing/05-COMPLETE-API-TESTING-REFERENCE.md)
- [OpenAPI/live reconciliation](OPENAPI_242_CONTRACT_MATRIX.md)
- [Gateway authorization matrix](GATEWAY_AUTHORIZATION_MATRIX.md)
- [RBAC permission matrix](RBAC_PERMISSION_MATRIX.md)

For every remaining operation:

1. Use the exact service definition and HTTP method.
2. Use the actual employee permission and bank scope.
3. Use response IDs from earlier operations.
4. Use live Swagger for the exact OpenAPI parameter names.
5. Classify mutation as READY, CREATE DATA FIRST, NEGATIVE TEST or BLOCKED.
6. Record HTTP status, domain code, trace ID and database effect.

The six historical routes absent from live OpenAPI must not be executed.

## 18. Browser local guide

Open the interactive copyable guide:

- [Manual Swagger execution guide](swagger-testing/manual-swagger-execution-guide.html)

It has generated-ID fields, copyable JSON, checkboxes, progress tracking and database
verification links. It does not store passwords or tokens.
