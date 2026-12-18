# BaselTrack — Detailed Swagger API Execution Guide

**Setup and startup:** [development runbook](../runbooks/DEVELOPMENT_DATABASE_AND_STARTUP.md)
**Scope:** browser testing after the services have started; all seven business-service API definitions, in dependency order.
**Reference state:** repository documentation supplied on 13 December 2026; not a new live API test or remote database certification.

## Quick start — read this first

The database and Java applications must already be running correctly. Use the [development runbook](../runbooks/DEVELOPMENT_DATABASE_AND_STARTUP.md) for first-time setup, localhost/remote database selection, and startup/restart commands. When the application runs on a remote host, replace localhost in the Swagger URL with that host's approved address. Run API calls in the **browser**, through Gateway Swagger, not in SQL Scrapbook. Run only the optional verification SELECT statements in Eclipse; PowerShell is for application startup/health, not needed for ordinary Swagger execution.

- Swagger: http://localhost:8020/swagger-ui/index.html
- Eureka: http://localhost:8021/
- Swagger config: http://localhost:8020/v3/api-docs/swagger-config
- Each service's live OpenAPI: `http://localhost:8020/{service-name}/v3/api-docs`

**Local/remote setup:** follow the matching runbook under `docs/runbooks/`. For a remote development database, the optional development fixture requires an approved target, a successful dry-run, and exact-target confirmation. The EMP100x accounts and demo banks are synthetic development fixtures; they are not assumed to exist in any database and must never be created in production.

For the current password-login, administrator OTP, OTP-login, and password-reset request bodies, see [`AUTHENTICATION_AND_OTP.md`](AUTHENTICATION_AND_OTP.md). That concise guide reflects the current controllers; live Gateway Swagger remains authoritative.

### Master sequence — which service first, second and next?

| Order | Swagger definition | Login employee (approved development fixture) | What to do | Save / expected result |
|---:|---|---|---|---|
| 1 | identity-service | EMP1001 — Super Admin | Login → Authorize → profile → banks → roles → users → policy/session reads | Real bankId, roleId, userId; profile 200 |
| 2 | configuration-service | EMP1001 | Modules → code masters → configurations → history → audit | Actual moduleId; optional test codeId/configId |
| 3 | reporting-service | EMP1002 — Regulatory Admin | Read templates, versions if present | Real templateId if available |
| 4 | ingestion-service | EMP1003 — Data Operations Analyst | Source list → optional source create → feed create → verify → optional upload | sourceSystemId, feedId, submissionId; stop at UNVERIFIED |
| 5 | reconciliation-service | EMP1004 — Data Quality Analyst | Rules → DQ files/issues/dashboard → reconciliation/investigation/exception reads → validated-risk-inputs | Controlled BLOCKED; no eligible financial data |
| 6 | calculation-service | EMP1006 — Risk Analyst | Dependencies → dashboard → runs → statistics → failed | eligible=false; do not execute financial calculations |
| 7 | calculation-service | EMP1007 — Finance Approver | Read actual calculation records and status | No approval unless real eligible calculation exists |
| 8 | reporting-service | EMP1005 — Regulatory Reporting Analyst | Templates → requests → reports → workflows → stage masters | Empty lists or visible existing records; generation blocked |
| 9 | reporting-service | EMP1006/1007/1008/1009/1005/1011 in stage order | Future genuine approval and submission only | Blocked until approved report/workflow exists |
| 10 | notification-service | EMP1009 — Senior Manager | Queries → dashboard → metrics → aging → history if IDs exist | Read-only output; external delivery not proven |
| 11 | configuration/reconciliation/calculation/reporting | EMP1010 — Auditor | Permitted audit and read-only evidence | RBAC checks; no primary-data changes |
| 12 | identity-service | Dedicated authorized test account/session | Optional invalid token, refresh, replay and logout tests | 401/403/200 as described; run last |

The table is the testing order, not a claim that the full business workflow currently works. The intended dependency chain is Configuration → clean and validated Ingestion → approved DQ → Reconciliation → eligible Calculation and approved snapshot → Reporting renderer → maker-checker workflow → submission → independent review → notifications. Several of these gates are deliberately blocked or have no configured provider in the current code. See [Workflow and E2E status](WORKFLOW_AND_E2E_STATUS.md) before attempting mutations; do not treat a read-only smoke sequence as a completed business process.

### Test modes

- **READ READY:** start with these GET calls and use only your authorized scope. Empty lists are normal on a new database. Login is required and creates a session.
- **OPTIONAL WRITE / CREATE DATA FIRST:** only run on an explicitly approved isolated development database, using unique disposable test records. Skip the POST/PUT steps on a shared database unless specifically authorized. A read-only run can skip dependent GET-by-ID calls if no record exists.
- **NEGATIVE TEST:** deliberately verify the specified denial without altering primary records or disrupting other users.
- **BLOCKED:** do not execute business mutations when prerequisite/provider evidence is absent.
- **NOT SUPPORTED:** historical/unpublished API; do not call it.

### Source evidence and limitations

The supplied local test report documents 250 published operations (245 protected, five public), 245/245 missing-JWT checks passed, 95 read-only smoke passes with 25 blocked, and 79/79 employee/RBAC checks passed. All nine apps were reported healthy and eight Eureka clients registered. These historical figures are not a full business E2E result; the repository smoke test checks health/readiness, database health, Eureka registration, and Gateway-to-Identity request routing only. The repository has no cross-service business E2E suite. Browser authorization itself was not separately observed in the reported campaign. The remote DB and later application changes have not been independently tested here. Live Swagger takes precedence if contracts changed.

The operation appendix is a historical OpenAPI snapshot, not a live contract. It preserves the schema summaries available at the time rather than inventing request fields; the current Gateway Swagger definition is authoritative. Internal eligibility, snapshot, and notification event contracts are not public Swagger routes.

### Input and output conventions

1. At every step select the specified service in Swagger, expand the HTTP operation, click **Try it out**, enter the indicated input, click **Execute**, and read **Server response**, not the example schema.
2. `X-Correlation-Id` is required on certain Identity routes and optional on many others. Supply a unique harmless value where Swagger exposes it, e.g. `swagger-demo-a1-001`; do not add internal identity/signature headers. Never expose raw credentials or tokens.
3. All GET calls in this guide have no JSON body unless live Swagger explicitly specifies one. Leave unspecified optional parameters empty. `page=0` means first page, `size=100` is the requested page length. Only enter query fields offered by that endpoint.
4. Any dummy numeric `0` in a request must be replaced with the actual positive numeric ID from the previous response. Braces in paths are placeholders, not literal path text. IDs from different tables are not interchangeable. Use actual response field names; `data.id` is the documented common example, not a universal guarantee.
5. JSON examples are **request templates**, not real credentials or already verified data. The `2026-12-31` date is the documented synthetic test reporting period; replace it with an approved reporting period if needed. Unique codes/names may need a fresh run suffix. Do not retry non-idempotent creates blindly.
6. Expected HTTP statuses describe a valid authorized request or the documented blocked case, not a new test result. Some creates declare 200 in OpenAPI but the earlier test runner accepted 200/201. Read the returned domain code/status, not just HTTP success. When a schema is generic `object`, no exact JSON field contract can safely be inferred from that schema alone. Review the current controller/DTO/service validation before using that mutation.

Typical response envelope (illustrative; not a literal response):

```json
{
  "success": true,
  "message": "<actual response message>",
  "code": "<actual domain code>",
  "data": {},
  "errors": null,
  "status": 200,
  "path": "/api/example",
  "method": "GET",
  "traceId": "<actual trace ID>",
  "timestamp": "<actual timestamp>"
}
```

Use the real response; data can be a list, a page, a DTO, or null. Error bodies and exports may differ. The example path `/api/example` is not a BaselTrack endpoint.

### Employee reference and bank scope

| Employee | Role | Expected demo bank scope |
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

These are the reviewed fixture mappings, not proof of current remote authorization. Check the actual returned scope and permissions each time.

---

# PART A — PRIMARY BROWSER WALKTHROUGH

## 1. Open the application

Open:

- Eureka: <http://localhost:8021/>
- Centralized Swagger: <http://localhost:8020/swagger-ui/index.html>
- Swagger health/OpenAPI: <http://localhost:8020/v3/api-docs/swagger-config>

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

Do not restart healthy services. The following is a placeholder for the approved application login password (not the PostgreSQL password):

```text
YOUR_DEVELOPMENT_PASSWORD
```

In Swagger, enter the approved password privately. Never record credentials or JWTs in this guide, screenshots, browser storage, tickets or logs.

## 2. Initial login and authorization

**Classification:** READY only when the account is provisioned and authorized (login creates a session).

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

Keep access and refresh tokens only in the active test session; do not copy them into the ID tracking sheet. Record the returned non-secret user ID and bank scope privately if needed. Obtain a session ID only through an authorized session-list API.

### OTP login and password recovery

Use the current, code-verified request sequence in
[`AUTHENTICATION_AND_OTP.md`](AUTHENTICATION_AND_OTP.md).
It covers administrator issuance, single-use OTP login, and the separate
administrator-issued password-reset flow. Do not rely on old inline payloads
for these routes.

The login response does not expose a session ID. Obtain one only from
`GET /api/sessions` after authorization.

When changing employee: return to Identity, clear the previous authorization, log in with the next approved employee, authorize using the new access token, then select the target service. Verify the authenticated profile again. Some Swagger definitions may require reauthorization. Clearing Swagger authorization does not revoke the server-side session.

**Verify generated cURL:** It must contain
`Authorization: Bearer <accessToken>`. It must not contain `X-User-Id`, `X-Bank-Ids`,
roles, permissions or internal-signing headers. `X-Correlation-Id` is allowed.

### Example login response (illustrative, values not real)

```json
{
  "success": true,
  "code": "LOGIN_SUCCESS",
  "data": {
    "accessToken": "<private token returned by the application>",
    "refreshToken": "<private refresh token>"
  },
  "status": 200
}
```

This is a partial example showing only fields needed for the next step. The complete response includes the standard envelope and other actual login fields. Never use the placeholder tokens in a real request.

### Example protected request

`GET /api/profile` requires no request body. The generated request must contain `Authorization: Bearer <actual token>`. Expected HTTP 200 with `code=PROFILE_RETRIEVED` and the correct employee profile. If the cURL preview has no Authorization header, do not keep retrying the API: verify the Swagger security scheme and operation security requirement, then reauthorize. If the header is present but the request returns 401, inspect the returned code/trace ID and verify token/session validity.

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

**Classification:** OPTIONAL WRITE — approved isolated development database only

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

Use `codeId` from Step B3. Expected HTTP 200; verify the returned code type, value and status.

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

Expected HTTP 200 for an accepted update; verify by repeating GET with the same ID.

### Step B6 — Lookups

**API:** `GET /api/lookups`

**Required query:** `lookupType=CODE_MASTER`

Optional: `moduleCode` may be left blank.

Expected: HTTP 200. The created Code Master should appear.

### Step B7 — List configurations

**API:** `GET /api/configurations`

Use `page=0`, `size=100`, `sortBy=configKey`, `sortDirection=ASC`.

### Step B8 — Create harmless configuration

**Classification:** OPTIONAL WRITE — approved isolated development database only

**API:** `POST /api/configurations`

**Header:** `X-Correlation-Id: swagger-demo-config-001`

**Request body:**

```json
{
  "configKey": "SWAGGER_DEMO_001",
  "configValue": "SAFE_DEMONSTRATION_VALUE",
  "moduleId": 0,
  "description": "Disposable Swagger demonstration configuration"
}
```

Replace the dummy numeric `0` with the actual active module ID returned in Step B1. Do not execute with a placeholder.

Expected HTTP 200/201 and a created configuration record. Save the actual `data.id` as `configId`. Verify the key, value and module association before continuing.

### Step B9 — Retrieve configuration

**API:** `GET /api/configurations/{configId}`

Use the saved `configId`. Expected HTTP 200 with the matching configuration record.

### Step B10 — Configuration history

**API:** `GET /api/configurations/{configId}/history`

Expected: HTTP 200. Inspect the actual history records; confirm creation history if the implementation records creation events. An empty history is not proof that an audit event was delivered.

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

**Supported EMP1002 operations (select reporting-service):**

- `GET /api/report-templates` — no required input; expected 200 with visible templates, possibly empty.
- `GET /api/report-templates/{templateId}/versions` — actual template ID, only if one exists; expected 200 with available versions.

`GET /api/report-requests` requires REPORT_REQUEST_READ, which is not in the reviewed EMP1002 permission set. Use EMP1005 for that read in Phase H. Do not grant extra permission merely to make a demonstration pass.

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

### Step D2 — Create source system (optional authorized write)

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

Expected HTTP 200/201 with the created source. Save the actual `data.id` as `sourceSystemId`. If the code already exists, use an approved unique run suffix or retrieve the exact authorized test record; do not blindly repeat POST.

### Step D3 — Retrieve source system

**API:** `GET /api/source-systems/{sourceSystemId}`

Use the saved sourceSystemId. Expected HTTP 200 with the matching source or its feed list, as applicable.

### Step D4 — Create data feed

**API:** `POST /api/data-feeds`

**Header:** `X-Correlation-Id: swagger-demo-feed-001`

**Request body:**

```json
{
  "feedCode": "SWAGGER_DEMO_FEED_001",
  "feedName": "Swagger Demo Feed 001",
  "sourceSystemId": 0,
  "feedType": "API_TEST",
  "fileFormat": "CSV",
  "status": "ACTIVE"
}
```

Replace dummy numeric `0` with the actual sourceSystemId from Step D2. Expected HTTP 200/201 and a feed linked to that source.

Save `data.id` as `feedId`.

### Step D5 — Retrieve data feed

**API:** `GET /api/data-feeds/{feedId}`

Use the saved feedId. Expected HTTP 200 with the expected feed and source relationship.

### Step D6 — Verify source/feed relationship

**API:** `GET /api/source-systems/{sourceSystemId}/feeds`

Use the saved sourceSystemId. Expected HTTP 200 with the matching source or its feed list, as applicable.

### Step D7 — Optional controlled schedule (skip for ordinary EMP1003 testing)

EMP1003 has INGESTION_SCHEDULE_READ, not INGESTION_SCHEDULE_CREATE. The create route requires INGESTION_SCHEDULE_CREATE. Use GET /api/ingestion-schedules as EMP1003, optionally filtering by the saved feedId; expect 200 with visible schedules (possibly empty).

Only create a schedule if explicitly authorized, an employee has the required permission and bank scope, and scheduling side effects are controlled. EMP1001 has the catalog permissions in the reviewed fixture, but multi-bank scope may still require a valid supported selection. Do not assume it bypasses scope checks. Skip schedule creation when those conditions are not met. Upload testing does not require a schedule.

Conditional request, not part of the default run:

**API:** `POST /api/ingestion-schedules`

**Header:** `X-Correlation-Id: swagger-demo-schedule-001`

**Request body:**

```json
{
  "scheduleName": "Swagger Demo Daily Schedule 001",
  "feedId": 0,
  "frequency": "DAILY",
  "executionTime": "02:30",
  "status": "ACTIVE"
}
```

Replace dummy numeric `0` with the actual feedId. An ACTIVE schedule may trigger scheduled work. Do not activate it unless this is approved and controlled. Expected HTTP 200/201 only if permission, scope and validation pass.

Save `data.id` as `scheduleId`.

### Step D8 — Retrieve schedule

**API:** `GET /api/ingestion-schedules/{scheduleId}`

Only execute if an authorized schedule exists. Use the saved scheduleId. Expect HTTP 200 for a visible record. Return to EMP1003 before testing the upload.

### Step D9 — Upload synthetic CSV

**Classification:** READY transport test / STOP at UNVERIFIED

**API:** `POST /api/data-submissions`

**Consumes:** `multipart/form-data`

**Header:** `X-Correlation-Id: swagger-demo-upload-001`

| Swagger input | Location | Value |
|---|---|---|
| `sourceSystemId` | Query | Actual saved sourceSystemId |
| `feedId` | Query | Actual saved feedId |
| `reportingPeriod` | Query | `2026-12-31` (example approved test period) |
| `file` | Multipart file | A small, non-empty synthetic CSV file (`text/csv`; do not use real financial or customer data) |
| `fileMetadata` | Only if the current Swagger exposes it | Omit optional metadata |

The earlier exported contract puts the three scalar inputs in the query, and the file in the multipart body. Follow the current Swagger UI fields if the controller has since changed. No CSV fixture file is checked into the repository.

Browser actions:

1. Prepare a small, non-empty synthetic CSV file named `swagger-demo.csv`.
   The upload test checks storage only; use no real customer or financial data.
2. Click **Choose File** and select `swagger-demo.csv`.
3. Enter the numeric IDs.
4. Enter reportingPeriod `2026-12-31`.
5. Click **Execute**.

For this storage-only check, the file can contain harmless placeholder CSV
content such as:

```csv
field,value
test,synthetic
```

Expected from the documented local build: HTTP 201/200, `malwareScanStatus=UNVERIFIED`,
`submissionStatus=RECEIVED`, `processingStatus=PENDING`,
`validationStatus=PENDING`.

Save `data.id` as `submissionId`.

Illustrative partial response (ID deliberately omitted):

```json
{
  "success": true,
  "data": {
    "malwareScanStatus": "UNVERIFIED",
    "submissionStatus": "RECEIVED",
    "processingStatus": "PENDING",
    "validationStatus": "PENDING"
  }
}
```

This is successful transport/storage, not approved financial ingestion.

Stop the mutation chain here. Do not execute validate, submit or DQ handoff after UNVERIFIED.
No malware scanner is available to set `CLEAN`.

### Step D10 — Retrieve submission

**API:** `GET /api/data-submissions/{submissionId}`

Use the saved submissionId. Expect HTTP 200 with the actual persisted status; it must not be treated as validated merely because the request succeeded.

### Step D11 — Submission errors

**API:** `GET /api/data-submissions/{submissionId}/errors`

Use `page=0`, `size=100`. Expected HTTP 200, possibly an empty error list.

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

Read-only sequence (use `X-Correlation-Id: swagger-dq-001` where exposed; unique suffix per request):

| Order | Method / endpoint | Input | Expected output |
|---:|---|---|---|
| E1 | GET /api/dq/validation-rules | None | 200, visible rules or empty list |
| E2 | GET /api/dq/dashboard | None | 200, DQ summary; may be zero |
| E3 | GET /api/dq/issues | None | 200, visible issues or empty list |
| E4 | GET /api/dq/files | None | 200, visible DQ files or empty list |
| E5 | GET /api/reconciliation | page=0, size=100, reportingPeriod=2026-12-31 if desired | 200, visible runs or empty list |
| E6 | GET /api/reconciliation/dashboard | Leave optional filters blank | 200, reconciliation summary |
| E7 | GET /api/investigations | page=0, size=100 | 200, visible investigations or empty list |
| E8 | GET /api/exceptions | page=0, size=100 | 200, visible exceptions or empty list |
| E9 | GET /api/exceptions/dashboard | Leave optional filters blank | 200, exception summary |
| E10 | GET /api/root-causes/master | None | 200, master records or empty list |
| E11 | GET /api/dq/validated-risk-inputs | None declared in earlier OpenAPI | Controlled blocked eligibility result; no usable financial inputs |

These are expected checks for authorized reads, not freshly observed responses. If a read fails, record the actual code and trace ID; do not bypass bank scope.

`GET /api/dq/validated-risk-inputs` is a controlled **BLOCKED** test until an approved
matching policy and eligible DQ evidence are available. Do not substitute the upload
submission ID as a DQ file ID.

## 8. Phase F — Calculation

Switch to EMP1006 / Risk Analyst.

Select `calculation-service`.

Run this read-only/controlled sequence:

| Order | API | Input | Expected output |
|---:|---|---|---|
| F1 | GET /api/calculations/dependencies | Required `reportingPeriod=2026-12-31` | HTTP 200, `eligible=false` in documented state |
| F2 | GET /api/calculations/dashboard | None | 200, dashboard counts |
| F3 | GET /api/calculations | page=0, size=100, reportingPeriod=2026-12-31 | 200, visible runs or empty list |
| F4 | GET /api/calculations/statistics | Optional fromDate/toDate (ISO date); omit initially | 200, statistics |
| F5 | GET /api/calculations/failed | page=0, size=100 | 200, visible failed runs or empty list |

Use EMP1006, not a two-bank administrator, for the dependency check: the documented operation requires a single bank scope.

Expected partial dependency response: `data.eligible=false`. The earlier verified dependency report identified Reconciliation as BLOCKED and Ingestion/Policy as UNAVAILABLE. Do not invent exact JSON nesting for the provider details. Read the actual response.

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

For the list use page=0, size=100; for each detail, status and audit call use the actual numeric calculationId. Expect 200 for visible records. Skip ID-based calls if the list is empty.

Only approve or reject a calculation that has an actual eligible calculationId and the required approved evidence. No eligible calculation exists in the documented local database. Do not execute approval now. The conditional approval contract is `POST /api/calculations/{calculationId}/approve`, body `{"approvalRemarks":"<approved evidence-based remarks>"}`. Finance approval requires CALCULATION_APPROVE and downstream state/role checks.

## 10. Phase H — Reporting

Switch to EMP1005 / Regulatory Reporting Analyst.

Select `reporting-service`.

Run:

| Order | API | Input | Expected output |
|---:|---|---|---|
| H1 | GET /api/report-templates | No required query/body | 200, visible templates or empty list |
| H2 | GET /api/report-requests | No required query/body | 200, visible requests or empty list |
| H3 | GET /api/reports | No required query/body | 200, visible reports or empty list |
| H4 | GET /api/reporting/dashboard | No required query/body | 200, report summary |
| H5 | GET /api/workflows | No required query/body | 200, visible workflows or empty list |
| H6 | GET /api/workflow-stage-masters | No required query/body | 200, available stage definitions |

For these reads supply X-Correlation-Id if shown. For detail routes, use actual IDs from the lists.

Report/request/workflow lists may be empty in the documented database. Reference stage definitions may still be available. Generation remains blocked until approved template/content, calculation snapshot and renderer prerequisites exist.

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

### Notification service read-only smoke sequence

Log in as EMP1009 / Senior Manager, authorize, and select notification-service.

| Order | API | Input | Expected output |
|---:|---|---|---|
| J1 | GET /api/queries/dashboard | Optional correlation header | 200, query counts (documented total=0) |
| J2 | GET /api/queries | Optional correlation header | 200, visible queries or empty list |
| J3 | GET /api/queries/assigned | Optional correlation header | 200, assigned query list |
| J4 | GET /api/queries/overdue | Optional correlation header | 200, overdue query list |
| J5 | GET /api/queries/metrics | Optional correlation header | 200, metrics |
| J6 | GET /api/queries/aging | Optional correlation header | 200, aging information |
| J7 | GET /api/queries/search | Optional term/status; omit initially | 200, visible matches |
| J8 | GET /api/queries/{queryId}/history | Actual Notification query ID | 200 for visible record; skip if no query exists |

A later code report describes typed employee eligibility and internal notification/snapshot metadata contracts, but their successful live provider interactions were not established in the available evidence. Do not fabricate workflow/query records or claim that assignment/notification delivery is complete. Reporting query transitions require genuine workflow records and verified assignee eligibility. `POST /api/notifications/send` was default-denied by Gateway in the documented build; do not bypass it. A stored notification is not evidence of email, SMS or external delivery.

## 13. Phase K — Auditor verification

Switch to EMP1010 / Auditor.

Select each service:

- Configuration: `/api/audit-trails`, `/api/audit-trails/dashboard`
- Ingestion: skip for EMP1010 unless the current approved permission mapping explicitly grants the required ingestion read permissions. The reviewed Auditor mapping does not grant them.
- Reconciliation: read DQ, reconciliation and variance evidence
- Calculation: read calculation and audit evidence
- Reporting: read report, workflow and query history

Verify EMP1010 has DEMO001 and DEMO002 through the authorized login/profile scope. Bank list endpoints require BANK_READ, which the reviewed Auditor mapping does not grant; use EMP1001 to verify bank assignments if authorized.

Preferred read-only negative test: EMP1010 calls `GET /api/users`, expect 403. Do not use a mutation route to test denial on shared data; an unexpected permission grant could create a record.

## 14. Authentication and security tests

For each test, capture only status/code/traceId:

| Test | Employee/token | Expected |
|---|---|---|
| Missing JWT | no Authorization header | 401 AUTHENTICATION_REQUIRED |
| Invalid JWT | `not-a-valid-jwt` | 401 |
| Expired JWT | correctly signed but expired token | 401 |
| Missing permission | EMP1010 calls `GET /api/users` | 403 |
| Cross-bank denial | use EMP1003 against DEMO002-only record | 403 if a scoped record exists |
| Refresh | call public refresh with refresh token | 200 and a different refresh token |
| Replay | reuse rotated refresh token | 401 INVALID_REFRESH_TOKEN |
| Logout | authorized session UUID | 200 LOGOUT_SUCCESS |
| Reuse revoked session | use token after logout | 401 |

Do not change employee passwords or lock primary accounts. Run refresh, replay and logout tests only in a dedicated authorized test session; replay can revoke a token family. Obtain the current session ID using the authorized session-list API, not by guessing a UUID. A deliberate invalid-token test must not replace another employee’s active session.

### Refresh and logout inputs (optional, dedicated test session)

Select identity-service. For `POST /api/auth/refresh-token` enter a unique X-Correlation-Id and:

```json
{"refreshToken":"<actual current refresh token>"}
```

Expected 200 with replacement access/refresh tokens. Replace the Swagger bearer token. Replaying the old refresh token is a separate negative test and may revoke the family. Re-login before further tests if necessary.

For `POST /api/auth/logout`, authorize with the permitted employee's current access token and enter a unique X-Correlation-Id:

```json
{"sessionId":"<actual authorized session UUID>"}
```

Expected HTTP 200 / LOGOUT_SUCCESS. A subsequent protected call using the revoked session's access token should be rejected with 401. Never terminate another employee's session as part of this demonstration.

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

Run read-only SQL only in Eclipse SQL Scrapbook, against the same approved database used by the services. The bank column `code` matches the supplied consolidated DDL (the older walkthrough used `bank_code`).

```sql
BEGIN TRANSACTION READ ONLY;

SELECT b.code, b.id, b.status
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
WHERE original_file_name = 'swagger-demo.csv';

ROLLBACK;
```

Do not display password hashes or signing material.

---

## 17. Future business workflow — do not execute until prerequisites are met

The following is a dependency-aware **conditional** sequence, not an executable success script for the documented empty/unverified database. It uses the supplied OpenAPI inventory. Generic request schemas must be resolved from the current source and approved business data before executing. Do not fill them with `{}` to force a response.

| Stage | Service / actor | API or action | Required evidence / input | Expected result before next step |
|---|---|---|---|---|
| 1 | Ingestion / EMP1003 | POST /api/data-submissions/{submissionId}/validate | Actual submissionId, CLEAN scan; ValidateSubmissionRequest.validationType = approved supported value | Approved validation outcome |
| 2 | Ingestion / EMP1003 | POST /api/data-submissions/{submissionId}/submit | Actual accepted and validated submission; exact current request contract | Genuine handoff evidence |
| 3 | Reconciliation / EMP1004 | POST /api/dq/validation-runs | Actual dataQualityFileId from approved handoff, approved ruleVersion | Valid validation run; inspect GET /api/dq/validation-runs/{runId} |
| 4 | Reconciliation / EMP1004 | Approved reconciliation execution (see Part B route and DTO) | Real approved matching policy, period, eligible input | Validated risk input, not BLOCKED |
| 5 | Calculation / EMP1006 | GET /api/calculations/dependencies | Approved reportingPeriod, single bank scope | eligible=true required |
| 6 | Calculation / EMP1006 | POST /api/calculations/validate-inputs | reportingPeriod, actual bankId, approved moduleType | Validated input |
| 7 | Calculation / EMP1006 | POST /api/calculations/execute | reportingPeriod, actual bankId, approved modules array | Real calculation run and outputs |
| 8 | Calculation / EMP1007 | POST /api/calculations/{calculationId}/approve | Actual eligible run, approved approvalRemarks/reason | Authorized approval |
| 9 | Calculation / authorized executor | POST /api/calculations/snapshot | Actual eligible calculationId and approved moduleType/period | Approved immutable snapshot evidence |
| 10 | Reporting / EMP1002 | POST /api/report-templates and POST /api/report-template-versions, only if approved templates do not exist | Approved template definition/version; current schema/source contract | Approved template ID/version and renderer prerequisites |
| 11 | Reporting / EMP1005 | POST /api/report-requests | Actual approved bank, reporting period, report type and current DTO | Real report request ID |
| 12 | Reporting / EMP1005 | POST /api/reports/generate | Actual approved request, snapshot, template version, renderer | Real report ID and generated evidence |
| 13 | Reporting / authorized workflow actor | Read/create workflow only when required by current implementation | Real reportId/version, actual workflow contract; WORKFLOW_CREATE if explicit create needed | Real workflowId and current stage |
| 14 | Reporting / EMP1006 | POST /api/workflows/{workflowId}/approve | Risk review evidence, valid stage, current request body | Risk approved |
| 15 | Reporting / EMP1007 | Same stage approval route | Finance review evidence | Finance approved |
| 16 | Reporting / SYSTEM | Automatic internal gate | All required policy/evidence checks | Gate completed; no fabricated human call |
| 17 | Reporting / EMP1008 | Same stage approval route | Compliance evidence | Compliance approved |
| 18 | Reporting / EMP1009 | Same stage approval route | Management authorization | Approved for internal submission |
| 19 | Reporting / EMP1005 | POST /api/reports/{reportId}/submit | Actual approved report/version, authorized submitter and current body | Internal submission; external filing not implied |
| 20 | Reporting / EMP1011 | Authorized independent review / query flow | Submitted report/version and independent reviewer eligibility | Actual review outcome |
| 21 | Reporting / EMP1011 then EMP1009 and delegated employee | Raise query → assign → respond → resolve → accept/reopen | Actual workflowId/queryId, eligible assignee, evidence of correction | Accepted resolution or required reapproval of revised version |
| 22 | Notification / authorized actor | Query reads and approved internal delivery integration | Real event/query records, approved provider | Persistence and delivery are separate outcomes |

For each workflow stage read `GET /api/workflows/{workflowId}` and `GET /api/workflows/{workflowId}/approval-history` before and after. Do not reuse an approval body from one stage unless the current source contract explicitly supports it. Do not call the old `/approvals` route. If a correction changes the report, follow the applicable version-bound reapproval workflow; no approval bypass.

### Conditional typed request examples (reference only)

The earlier OpenAPI inventory gives the following exact field names. These are **not** runnable until approved data and the correct enum values are available:

```json
{"dataQualityFileId":0,"ruleVersion":"<approved rule version>"}
```

For `POST /api/dq/validation-runs`, replace 0 with an actual DQ file ID. Never substitute submissionId.

```json
{"reportingPeriod":"2026-12-31","bankId":0,"moduleType":"<approved module type>"}
```

For `POST /api/calculations/validate-inputs`, replace 0 with the actual authorized bank ID and provide the approved module value from live Swagger/source. Do not guess enum values.

```json
{"reportingPeriod":"2026-12-31","bankId":0,"modules":["<approved module value>"]}
```

For `POST /api/calculations/execute`, use only the exact currently supported modules and actual bankId. If eligibility is false, do not send this request. The 250-operation appendix includes other module-specific calculation DTOs. No fabricated RWA, capital, liquidity or leverage results belong in a test guide.

## 18. Run log — copy this table for each authorized test run

Do not store passwords, tokens or confidential financial inputs. Track only authorized identifiers and sanitized outcome details.

| Step | Service | Employee | Method / path | Input ID(s) | Expected HTTP / domain status | Actual HTTP / code | Trace ID | Result (PASS / FAIL / BLOCKED / SKIP) |
|---|---|---|---|---|---|---|---|---|
| A1 | Identity | EMP1001 | GET /api/profile | — | 200 / PROFILE_RETRIEVED | | | |
| B1 | Configuration | EMP1001 | GET /api/modules | — | 200 | | | |
| D9 | Ingestion | EMP1003 | POST /api/data-submissions | sourceSystemId, feedId | 200/201 / UNVERIFIED; optional write | | | |
| E11 | Reconciliation | EMP1004 | GET /api/dq/validated-risk-inputs | — | BLOCKED in documented state | | | |
| F1 | Calculation | EMP1006 | GET /api/calculations/dependencies | reportingPeriod | 200 / eligible=false | | | |
| H3 | Reporting | EMP1005 | GET /api/reports | — | 200 / empty possible | | | |
| J1 | Notification | EMP1009 | GET /api/queries/dashboard | — | 200 / counts | | | |

Record whether optional test data was created. Keep a cleanup plan approved by the application owner; do not delete banks, primary employees, financial history, or regulated audit data. Use only supported authorized cleanup APIs. If no appropriate cleanup operation exists, stop and arrange approved cleanup rather than arbitrary SQL DELETE/TRUNCATE.

## 19. Troubleshooting and final status

| Symptom | What to check |
|---|---|
| Swagger selector unavailable | Gateway health, Eureka registrations and `/v3/api-docs/swagger-config` |
| Login returns 401 | Correct approved application employee/password, target database, account status and lockout; DB password is not employee password |
| Profile 401 after login | Generated Authorization header, correct raw access token, active session and effective OpenAPI security requirement |
| 403 | Required Gateway permission, downstream employee role, single/multiple bank scope, ownership, approval stage |
| 400 | Request DTO, required header, path/query value, enum, date format, and actual response errors |
| 404 | Actual saved ID, correct service selector, current route, visibility/scope |
| 409 | Duplicate test key or incompatible resource state; inspect before retrying |
| 500/502/503/504 | Affected service logs, readiness, Eureka, database connectivity, downstream service; use trace ID |
| 200 with BLOCKED/UNVERIFIED/eligible=false | Expected controlled outcome when prerequisites unavailable; do not report successful processing |
| New API not shown | Rebuild/restart the affected service using the environment runbook, verify its proxied OpenAPI, refresh browser |

Readiness checks (PowerShell, project root):

```powershell
Invoke-RestMethod http://localhost:8020/actuator/health/readiness
Invoke-RestMethod http://localhost:8022/actuator/health/readiness
```

**Final acceptance:** authenticated reads and explicitly authorized disposable writes may be demonstrated; genuine financial/reporting workflow completion remains conditional on approved datasets, scan, policy, snapshot, renderer and provider evidence. No tests, SQL mutations, app restarts or remote calls were performed to prepare this document.

---

# PART B — HISTORICAL 250-OPERATION OPENAPI REFERENCE

This contract table is a dated snapshot and predates the current OTP-management
routes. Use live Swagger for current operation lists and schemas.

Use this appendix for API-by-API exploration after Part A. It is a repository-generated earlier same-day inventory, not a command sequence and not new live verification. It gives method, path, Gateway permission, declared inputs and response type for every published operation in that snapshot. The response envelope is repeated to preserve the original contract. For generic object schemas, consult live Swagger and current source before executing. A path variable can still be required even if a historical OpenAPI export omitted its declaration (notably sourceSystemId, feedId, scheduleId in Ingestion; the manual guide documents later binding fixes). Never submit a guessed ID. Mutation rows require explicit authorization and prerequisites, even if declared HTTP 200. The earlier reference's Notification send matcher was later verified as default-denied; do not execute it. Internal APIs are intentionally outside this public inventory.

Generated from the seven live Gateway OpenAPI documents and compared to `API_TRACEABILITY_MATRIX.md`. Inputs and response types below are compressed schema summaries; use live Swagger for the full schema. Permission is the Gateway-level matcher result; downstream service checks may be stricter. Internal `X-User-Id` and `X-Bank-Ids` parameters shown by some OpenAPI operations are omitted here: Gateway creates trusted identity headers, so callers must not send them. GET is marked read; all other methods may mutate state.

## Inventory reconciliation

| Service | Live operations | Historical IDs still live | Live-only operations |
|---|---:|---:|---:|
| identity-service | 35 | 35 | 0 |
| configuration-service | 30 | 30 | 0 |
| ingestion-service | 35 | 35 | 0 |
| reconciliation-service | 38 | 38 | 0 |
| calculation-service | 31 | 31 | 0 |
| reporting-service | 49 | 37 | 12 |
| notification-service | 32 | 30 | 2 |
| **Total** | **250** | **236** | **14** |

The historical matrix has 242 route positions. 236 match current OpenAPI exactly; six are absent. Current OpenAPI has 14 live-only operations, not only the eight Reporting workflow-query operations. See the repository document `docs/OPENAPI_242_CONTRACT_MATRIX.md`. Added labels are guide-only, not application API IDs.

For workflow approval, Gateway permits the stage-specific `REPORT_*` set while Reporting verifies the exact stage and role. Query response and delegation paths have additional Reporting eligibility checks.

## identity-service

| API ID | Method and path | OpenAPI summary | Gateway permission | Inputs | Declared responses | State / blocker note |
|---|---|---|---|---|---|---|
| IDENTITY-07 | `POST /api/auth/change-password` | change | PASSWORD_CHANGE | X-Correlation-Id (header required): string<br>application/json: ChangePasswordRequest {oldPassword: string required, newPassword: string required, confirmPassword: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-04 | `POST /api/auth/forgot-password` | forgot | Public (no bearer token) | X-Correlation-Id (header required): string<br>application/json: ForgotPasswordRequest {employeeId: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Tells employee to use an administrator-issued PASSWORD_RESET OTP; does not issue or deliver a code |
| OTP-LOGIN | `POST /api/auth/login/otp` | login with one-time code | Public (no bearer token) | X-Correlation-Id (header required): string<br>application/json: AccessCodeLoginRequest {employeeId: string required, otp: string required} | Current response: LoginResponse inside ApiResponse | Single-use LOGIN code; see current OTP guide |
| OTP-RESET-VERIFY | `POST /api/auth/forgot-password/verify` | verify reset OTP | Public (no bearer token) | X-Correlation-Id (header required): string<br>application/json: VerifyPasswordResetOtpRequest {employeeId: string required, otp: string required} | Current response: PasswordResetAuthorizationResponse inside ApiResponse | Returns a short-lived, single-use authorization token for reset-password |
| OTP-ADMIN-GENERATE | `POST /api/auth/admin/otp/generate` | generate OTP batch | USER_ACCESS_CODE_MANAGE | X-Correlation-Id (header required): string<br>application/json: GenerateAccessCodeBatchRequest {employeeId: string, purpose: LOGIN or PASSWORD_RESET, count: 1-100, revokePreviousUnused: boolean} | Current response: GeneratedAccessCodeBatchResponse inside ApiResponse | Plaintext codes returned once; send only through approved private channel |
| OTP-ADMIN-STATUS | `GET /api/auth/admin/otp/status/{employeeId}` | get OTP status | USER_ACCESS_CODE_MANAGE | employeeId (path required): string<br>purpose (query required): LOGIN or PASSWORD_RESET<br>X-Correlation-Id (header required): string | Current response: AccessCodeStatusResponse inside ApiResponse | Metadata/counts only; does not return code values |
| OTP-ADMIN-REVOKE | `POST /api/auth/admin/otp/revoke` | revoke unused OTPs | USER_ACCESS_CODE_MANAGE | X-Correlation-Id (header required): string<br>application/json: RevokeAccessCodesRequest {employeeId: string, purpose: LOGIN or PASSWORD_RESET} | Current response: revoked count inside ApiResponse | Revokes unused codes for that employee and purpose |
| IDENTITY-01 | `POST /api/auth/login` | login | Public (no bearer token) | X-Correlation-Id (header required): string<br>application/json: LoginRequest {username: string required, password: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-02 | `POST /api/auth/logout` | logout | SESSION_TERMINATE | X-Correlation-Id (header required): string<br>application/json: LogoutRequest {sessionId: string/uuid required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-03 | `POST /api/auth/refresh-token` | refresh | Public (no bearer token) | X-Correlation-Id (header required): string<br>application/json: RefreshTokenRequest {refreshToken: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-06 | `POST /api/auth/reset-password` | reset | Public (no bearer token) | X-Correlation-Id (header required): string<br>application/json: ResetPasswordRequest {token: string required, newPassword: string required, confirmPassword: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-05 | `POST /api/auth/reset-password/validate` | validate | Public (no bearer token) | X-Correlation-Id (header required): string<br>application/json: ResetTokenRequest {token: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-23 | `GET /api/banks` | list_2 | BANK_READ | status (query): string<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-25 | `POST /api/banks` | create_2 | BANK_CREATE | X-Correlation-Id (header required): string<br>application/json: BankRequest {bankCode: string required, bankName: string required, country: string required, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-24 | `GET /api/banks/{bankId}` | get_5 | BANK_READ | bankId (path required): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-26 | `PUT /api/banks/{bankId}` | update_4 | BANK_UPDATE | bankId (path required): integer/int64<br>X-Correlation-Id (header required): string<br>application/json: BankRequest {bankCode: string required, bankName: string required, country: string required, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-27 | `GET /api/password-policy` | get_4 | PASSWORD_POLICY_READ | No declared path/query/body input | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-28 | `PUT /api/password-policy` | update_3 | PASSWORD_POLICY_UPDATE | X-Correlation-Id (header required): string<br>application/json: PasswordPolicyRequest {minLength: integer/int32, maxLength: integer/int32, passwordExpiryDays: integer/int32, lockoutAttempts: integer/int32, complexityRules: object required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-33 | `GET /api/profile` | get_3 | PROFILE_READ | No declared path/query/body input | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-34 | `PUT /api/profile` | update_2 | PROFILE_UPDATE | X-Correlation-Id (header required): string<br>application/json: ProfileRequest {firstName: string, lastName: string, email: string/email, mobileNumber: string} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-18 | `GET /api/roles` | list_1 | ROLE_READ | page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-15 | `POST /api/roles` | create_1 | ROLE_CREATE | X-Correlation-Id (header required): string<br>application/json: RoleRequest {roleName: string required, roleDescription: string, permissions: array required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-19 | `DELETE /api/roles/{roleId}` | delete | ROLE_DELETE | roleId (path required): integer/int64<br>X-Correlation-Id (header required): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-17 | `GET /api/roles/{roleId}` | get_2 | ROLE_READ | roleId (path required): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-16 | `PUT /api/roles/{roleId}` | update_1 | ROLE_UPDATE | roleId (path required): integer/int64<br>X-Correlation-Id (header required): string<br>application/json: RoleRequest {roleName: string required, roleDescription: string, permissions: array required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-30 | `GET /api/sessions` | list_3 | SESSION_READ | userId (query): integer/int64<br>status (query): string<br>page (query): integer/int32<br>size (query): integer/int32 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-31 | `GET /api/sessions/{sessionId}` | get_7 | SESSION_READ | sessionId (path required): string/uuid | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-32 | `PATCH /api/sessions/{sessionId}/terminate` | terminate | SESSION_TERMINATE | sessionId (path required): string/uuid<br>X-Correlation-Id (header required): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-11 | `GET /api/users` | list | USER_READ | roleId (query): integer/int64<br>bankId (query): integer/int64<br>status (query): string<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string<br>X-Correlation-Id (header required): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-08 | `POST /api/users` | create | USER_CREATE | X-Correlation-Id (header required): string<br>application/json: CreateUserRequest {username: string required, firstName: string required, lastName: string required, email: string/email required, mobileNumber: string, roleId: integer/int64 required, bankIds: array required, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-10 | `GET /api/users/{userId}` | get | USER_READ | userId (path required): integer/int64<br>X-Correlation-Id (header required): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-09 | `PUT /api/users/{userId}` | update | USER_UPDATE | userId (path required): integer/int64<br>X-Correlation-Id (header required): string<br>application/json: UpdateUserRequest {firstName: string, lastName: string, email: string/email, mobileNumber: string, roleId: integer/int64, bankIds: array, status: string} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-12 | `PATCH /api/users/{userId}/activate` | activate | USER_UPDATE | userId (path required): integer/int64<br>X-Correlation-Id (header required): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-22 | `GET /api/users/{userId}/banks` | get_1 | BANK_ACCESS_READ | userId (path required): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-20 | `POST /api/users/{userId}/banks` | assign | BANK_ACCESS_UPDATE | userId (path required): integer/int64<br>X-Correlation-Id (header required): string<br>application/json: BankAccessRequest {bankIds: array required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-21 | `PUT /api/users/{userId}/banks` | replace | BANK_ACCESS_UPDATE | userId (path required): integer/int64<br>X-Correlation-Id (header required): string<br>application/json: BankAccessRequest {bankIds: array required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-13 | `PATCH /api/users/{userId}/deactivate` | deactivate | USER_UPDATE | userId (path required): integer/int64<br>X-Correlation-Id (header required): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-29 | `GET /api/users/{userId}/password-history` | history | PASSWORD_HISTORY_READ | userId (path required): integer/int64<br>page (query): integer/int32<br>size (query): integer/int32 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| IDENTITY-14 | `PATCH /api/users/{userId}/unlock` | unlock | USER_UNLOCK | userId (path required): integer/int64<br>X-Correlation-Id (header required): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| IDENTITY-35 | `GET /api/users/dashboard` | get_6 | USER_READ | bankId (query): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |

## configuration-service

| API ID | Method and path | OpenAPI summary | Gateway permission | Inputs | Declared responses | State / blocker note |
|---|---|---|---|---|---|---|
| CONFIGURATION-19 | `GET /api/audit-trails` | list_3 | AUDIT_READ | userId (query): integer/int64<br>module (query): string<br>action (query): string<br>from (query): string/date-time<br>to (query): string/date-time<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-17 | `POST /api/audit-trails` | create_3 | AUDIT_CREATE | X-Correlation-Id (header): string<br>application/json: AuditTrailRequest {moduleName: string required, action: string required, entityName: string required, entityId: string required, oldValue: object, newValue: object} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| CONFIGURATION-18 | `GET /api/audit-trails/{auditId}` | get_3 | AUDIT_READ | auditId (path required): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-24 | `GET /api/audit-trails/dashboard` | dashboard_1 | AUDIT_READ | from (query): string/date-time<br>to (query): string/date-time | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-22 | `GET /api/audit-trails/entities/{entityName}/{entityId}` | entityActivity | AUDIT_READ | entityName (path required): string<br>entityId (path required): string<br>page (query): integer/int32<br>size (query): integer/int32 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-23 | `POST /api/audit-trails/export` | export | AUDIT_EXPORT | X-Correlation-Id (header): string<br>application/json: AuditExportRequest {exportFormat: string required, fromDate: string/date-time, toDate: string/date-time, filters: object} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| CONFIGURATION-21 | `GET /api/audit-trails/modules/{moduleId}` | moduleActivity | AUDIT_READ | moduleId (path required): integer/int64<br>from (query): string/date-time<br>to (query): string/date-time<br>page (query): integer/int32<br>size (query): integer/int32 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-20 | `GET /api/audit-trails/users/{userId}` | userActivity | AUDIT_READ | userId (path required): integer/int64<br>from (query): string/date-time<br>to (query): string/date-time<br>page (query): integer/int32<br>size (query): integer/int32 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-04 | `GET /api/code-masters` | list_2 | CODE_MASTER_READ | codeType (query): string<br>status (query): string<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-01 | `POST /api/code-masters` | create_2 | CODE_MASTER_CREATE | X-Correlation-Id (header): string<br>application/json: CodeMasterRequest {codeType: string required, codeValue: string required, codeDescription: string, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| CONFIGURATION-05 | `DELETE /api/code-masters/{codeId}` | delete_2 | CODE_MASTER_DELETE | codeId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| CONFIGURATION-03 | `GET /api/code-masters/{codeId}` | get_2 | CODE_MASTER_READ | codeId (path required): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-02 | `PUT /api/code-masters/{codeId}` | update_2 | CODE_MASTER_UPDATE | codeId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: CodeMasterUpdateRequest {codeValue: string required, codeDescription: string, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| CONFIGURATION-28 | `GET /api/code-masters/export` | export_1 | CODE_MASTER_READ | codeType (query): string<br>status (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-27 | `POST /api/code-masters/upload` | upload | CODE_MASTER_UPLOAD | X-Correlation-Id (header): string<br>application/json: object {file: string/binary required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| CONFIGURATION-14 | `GET /api/configurations` | list_1 | CONFIGURATION_READ | moduleId (query): integer/int64<br>status (query): string<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-11 | `POST /api/configurations` | create_1 | CONFIGURATION_CREATE | X-Correlation-Id (header): string<br>application/json: SystemConfigurationRequest {configKey: string required, configValue: string required, moduleId: integer/int64, description: string} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| CONFIGURATION-16 | `DELETE /api/configurations/{configId}` | delete_1 | CONFIGURATION_DELETE | configId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| CONFIGURATION-13 | `GET /api/configurations/{configId}` | get_1 | CONFIGURATION_READ | configId (path required): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-12 | `PUT /api/configurations/{configId}` | update_1 | CONFIGURATION_UPDATE | configId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: SystemConfigurationUpdateRequest {configValue: string required, description: string} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| CONFIGURATION-26 | `GET /api/configurations/{configId}/history` | history | CONFIGURATION_READ | configId (path required): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-25 | `GET /api/configurations/dashboard` | dashboard | CONFIGURATION_READ | moduleId (query): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-29 | `GET /api/configurations/health-check` | health | CONFIGURATION_READ | No declared path/query/body input | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-15 | `GET /api/configurations/key/{configKey}` | getByKey | CONFIGURATION_READ | configKey (path required): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-30 | `GET /api/lookups` | lookups | LOOKUP_READ | lookupType (query): string<br>moduleCode (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-09 | `GET /api/modules` | list | MODULE_READ | status (query): string<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-06 | `POST /api/modules` | create | MODULE_CREATE | X-Correlation-Id (header): string<br>application/json: ModuleRequest {moduleCode: string required, moduleName: string required, moduleDescription: string, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| CONFIGURATION-10 | `DELETE /api/modules/{moduleId}` | delete | MODULE_DELETE | moduleId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| CONFIGURATION-08 | `GET /api/modules/{moduleId}` | get | MODULE_READ | moduleId (path required): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| CONFIGURATION-07 | `PUT /api/modules/{moduleId}` | update | MODULE_UPDATE | moduleId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: ModuleUpdateRequest {moduleName: string required, moduleDescription: string, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |

## ingestion-service

| API ID | Method and path | OpenAPI summary | Gateway permission | Inputs | Declared responses | State / blocker note |
|---|---|---|---|---|---|---|
| INGESTION-09 | `GET /api/data-feeds` | list_3 | DATA_FEED_READ | sourceSystemId (query): integer/int64<br>status (query): string<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| INGESTION-06 | `POST /api/data-feeds` | create_2 | DATA_FEED_CREATE | X-Correlation-Id (header): string<br>application/json: DataFeedRequest {feedCode: string required, feedName: string required, sourceSystemId: integer/int64, feedType: string, fileFormat: string, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| INGESTION-10 | `DELETE /api/data-feeds/{feedId}` | delete_1 | DATA_FEED_DELETE | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| INGESTION-08 | `GET /api/data-feeds/{feedId}` | get_2 | DATA_FEED_READ | No declared path/query/body input | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| INGESTION-07 | `PUT /api/data-feeds/{feedId}` | update_2 | DATA_FEED_UPDATE | X-Correlation-Id (header): string<br>application/json: DataFeedUpdateRequest {feedName: string required, feedType: string, fileFormat: string, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| INGESTION-27 | `GET /api/data-feeds/dashboard` | dashboard_1 | DATA_FEED_READ | reportingPeriod (query): string/date | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| INGESTION-21 | `GET /api/data-submissions` | list_2 | DATA_SUBMISSION_READ | sourceSystemId (query): integer/int64<br>feedId (query): integer/int64<br>status (query): string<br>reportingPeriod (query): string/date<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-18 | `POST /api/data-submissions` | upload | DATA_SUBMISSION_CREATE | sourceSystemId (query required): integer/int64<br>feedId (query required): integer/int64<br>reportingPeriod (query required): string/date<br>X-Correlation-Id (header): string<br>multipart/form-data: object {file: string/binary required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-22 | `DELETE /api/data-submissions/{submissionId}` | delete_2 | DATA_SUBMISSION_DELETE | submissionId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-20 | `GET /api/data-submissions/{submissionId}` | get_4 | DATA_SUBMISSION_READ | submissionId (path required): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-34 | `POST /api/data-submissions/{submissionId}/archive` | archive | SUBMISSION_ARCHIVE | submissionId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-29 | `GET /api/data-submissions/{submissionId}/download` | download | SUBMISSION_DOWNLOAD | submissionId (path required): integer/int64 | 200: string/binary | Read operation; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-30 | `GET /api/data-submissions/{submissionId}/errors` | errors | DATA_SUBMISSION_READ | submissionId (path required): integer/int64<br>page (query): integer/int32<br>size (query): integer/int32 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-23 | `POST /api/data-submissions/{submissionId}/reprocess` | reprocess | SUBMISSION_REPROCESS | submissionId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-33 | `POST /api/data-submissions/{submissionId}/retry` | retry | SUBMISSION_RETRY | submissionId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-24 | `POST /api/data-submissions/{submissionId}/submit` | submit | SUBMISSION_SUBMIT | submissionId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-19 | `POST /api/data-submissions/{submissionId}/validate` | validate | SUBMISSION_VALIDATE | submissionId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: ValidateSubmissionRequest {validationType: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-31 | `POST /api/data-submissions/bulk-upload` | bulk | DATA_SUBMISSION_CREATE | sourceSystemId (query required): integer/int64<br>feedId (query required): integer/int64<br>reportingPeriod (query required): string/date<br>X-Correlation-Id (header): string<br>multipart/form-data: object {files: array required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-28 | `GET /api/data-submissions/dashboard` | dashboard | DATA_SUBMISSION_READ | reportingPeriod (query): string/date<br>feedId (query): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-32 | `GET /api/ingestion/statistics` | statistics | INGESTION_READ | fromDate (query): string/date-time<br>toDate (query): string/date-time | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| INGESTION-26 | `GET /api/ingestion-schedule-runs` | list_4 | INGESTION_SCHEDULE_READ | scheduleId (query): integer/int64<br>status (query): string<br>fromDate (query): string/date-time<br>toDate (query): string/date-time<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| INGESTION-25 | `GET /api/ingestion-schedule-runs/{runId}` | get_3 | INGESTION_SCHEDULE_READ | runId (path required): integer/int64 | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| INGESTION-14 | `GET /api/ingestion-schedules` | list_1 | INGESTION_SCHEDULE_READ | feedId (query): integer/int64<br>status (query): string<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| INGESTION-11 | `POST /api/ingestion-schedules` | create_1 | INGESTION_SCHEDULE_CREATE | X-Correlation-Id (header): string<br>application/json: IngestionScheduleRequest {scheduleName: string required, feedId: integer/int64, frequency: string required, executionTime: string required, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| INGESTION-13 | `GET /api/ingestion-schedules/{scheduleId}` | get_1 | INGESTION_SCHEDULE_READ | No declared path/query/body input | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| INGESTION-12 | `PUT /api/ingestion-schedules/{scheduleId}` | update_1 | INGESTION_SCHEDULE_UPDATE | X-Correlation-Id (header): string<br>application/json: IngestionScheduleUpdateRequest {frequency: string required, executionTime: string required, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| INGESTION-15 | `POST /api/ingestion-schedules/{scheduleId}/execute` | execute | SCHEDULE_EXECUTE | X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Upload UNVERIFIED; scanner/connector and complete parser integrations unavailable |
| INGESTION-16 | `PATCH /api/ingestion-schedules/{scheduleId}/pause` | pause | SCHEDULE_PAUSE | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| INGESTION-17 | `PATCH /api/ingestion-schedules/{scheduleId}/resume` | resume | SCHEDULE_RESUME | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| INGESTION-04 | `GET /api/source-systems` | list | SOURCE_SYSTEM_READ | status (query): string<br>sourceType (query): string<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| INGESTION-01 | `POST /api/source-systems` | create | SOURCE_SYSTEM_CREATE | X-Correlation-Id (header): string<br>application/json: SourceSystemRequest {sourceSystemCode: string required, sourceSystemName: string required, sourceType: string, description: string, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| INGESTION-05 | `DELETE /api/source-systems/{sourceSystemId}` | delete | SOURCE_SYSTEM_DELETE | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| INGESTION-03 | `GET /api/source-systems/{sourceSystemId}` | get | SOURCE_SYSTEM_READ | No declared path/query/body input | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| INGESTION-02 | `PUT /api/source-systems/{sourceSystemId}` | update | SOURCE_SYSTEM_UPDATE | X-Correlation-Id (header): string<br>application/json: SourceSystemUpdateRequest {sourceSystemName: string required, sourceType: string, description: string, status: string required} | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| INGESTION-35 | `GET /api/source-systems/{sourceSystemId}/feeds` | feeds | DATA_FEED_READ | No declared path/query/body input | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |

## reconciliation-service

| API ID | Method and path | OpenAPI summary | Gateway permission | Inputs | Declared responses | State / blocker note |
|---|---|---|---|---|---|---|
| RECONCILIATION-33 | `POST /api/approval-cases` | create_3 | APPROVAL_UPDATE | X-Correlation-Id (header): string<br>application/json: CreateApprovalCaseRequest {investigationId: integer/int64 required, remarks: string} | 200: ApiResponseApprovalCaseEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-34 | `POST /api/approval-cases/{approvalId}/approve` | approve | APPROVAL_UPDATE | approvalId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: ApproveCaseRequest {remarks: string} | 200: ApiResponseApprovalCaseEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-35 | `POST /api/approval-cases/{approvalId}/reject` | reject | APPROVAL_UPDATE | approvalId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: RejectCaseRequest {remarks: string required} | 200: ApiResponseApprovalCaseEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-36 | `GET /api/dq/dashboard` | dqDashboard | DQ_READ | X-Correlation-Id (header): string | 200: ApiResponseDashboardResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-03 | `GET /api/dq/files` | listFiles | DQ_READ | X-Correlation-Id (header): string | 200: ApiResponseFilesEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-01 | `POST /api/dq/files` | createFile | DQ_UPDATE | X-Correlation-Id (header): string<br>application/json: CreateFileRequest {originalFileName: string required, checksum: string required} | 200: ApiResponseFileEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-02 | `GET /api/dq/files/{fileId}` | getFile | DQ_READ | fileId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseFileEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-14 | `GET /api/dq/issues` | listIssues | DQ_READ | X-Correlation-Id (header): string | 200: ApiResponseIssuesEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-12 | `POST /api/dq/issues` | createIssue | DQ_UPDATE | X-Correlation-Id (header): string<br>application/json: CreateIssueRequest {validationRunId: integer/int64 required, issueCode: string required, description: string required, assignedUserId: integer/int64} | 200: ApiResponseIssueEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-13 | `GET /api/dq/issues/{issueId}` | getIssue | DQ_READ | issueId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseIssueEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-15 | `POST /api/dq/issues/{issueId}/resolve` | resolveIssue | DQ_UPDATE | issueId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: ResolveIssueRequest {resolutionNote: string} | 200: ApiResponseIssueEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-17 | `GET /api/dq/reporting-readiness` | reportingReadiness | DQ_READ | X-Correlation-Id (header): string | 200: ApiResponseReadinessResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-16 | `POST /api/dq/revalidations` | revalidate | DQ_UPDATE | X-Correlation-Id (header): string<br>application/json: RevalidationRequest {issueId: integer/int64 required} | 200: ApiResponseRevalidationResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-18 | `GET /api/dq/validated-risk-inputs` | validatedRiskInputs | DQ_READ | X-Correlation-Id (header): string | 200: ApiResponseValidatedRiskInputsResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; No approved matching policy/eligible source; executions BLOCKED |
| RECONCILIATION-11 | `GET /api/dq/validation-failures` | listFailures | DQ_READ | X-Correlation-Id (header): string | 200: ApiResponseFailuresEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-10 | `GET /api/dq/validation-results` | listResults | DQ_READ | X-Correlation-Id (header): string | 200: ApiResponseResultsEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-07 | `GET /api/dq/validation-rules` | listRules | DQ_READ | X-Correlation-Id (header): string | 200: ApiResponseRulesEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-04 | `POST /api/dq/validation-rules` | createRule | DQ_UPDATE | X-Correlation-Id (header): string<br>application/json: CreateRuleRequest {ruleCode: string required, ruleName: string required, ruleDefinition: string required} | 200: ApiResponseRuleEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-06 | `GET /api/dq/validation-rules/{ruleId}` | getRule | DQ_READ | ruleId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseRuleEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-05 | `PUT /api/dq/validation-rules/{ruleId}` | updateRule | DQ_UPDATE | ruleId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: UpdateRuleRequest {ruleDefinition: string required, status: string required} | 200: ApiResponseRuleEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-08 | `POST /api/dq/validation-runs` | executeValidation | DQ_UPDATE | X-Correlation-Id (header): string<br>application/json: CreateRunRequest {dataQualityFileId: integer/int64 required, ruleVersion: string} | 200: ApiResponseRunEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-09 | `GET /api/dq/validation-runs/{runId}` | getRun | DQ_READ | runId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseRunEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-28 | `GET /api/exceptions` | list_2 | EXCEPTION_READ | status (query): string<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string<br>X-Correlation-Id (header): string | 200: ApiResponseBusinessExceptionsEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-26 | `POST /api/exceptions` | create_2 | EXCEPTION_CREATE | X-Correlation-Id (header): string<br>application/json: CreateBusinessExceptionRequest {categoryId: integer/int64 required, rootCauseId: integer/int64, description: string required} | 200: ApiResponseBusinessExceptionEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-27 | `GET /api/exceptions/{exceptionId}` | get_3 | EXCEPTION_READ | exceptionId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseBusinessExceptionEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-38 | `GET /api/exceptions/dashboard` | exceptions | EXCEPTION_READ | X-Correlation-Id (header): string | 200: ApiResponseExceptionDashboardResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-24 | `GET /api/exceptions/master` | listCategories | EXCEPTION_READ | X-Correlation-Id (header): string | 200: ApiResponseExceptionMastersEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-31 | `GET /api/investigations` | list_1 | INVESTIGATION_READ | status (query): string<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string<br>X-Correlation-Id (header): string | 200: ApiResponseInvestigationsEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-29 | `POST /api/investigations` | create_1 | INVESTIGATION_UPDATE | X-Correlation-Id (header): string<br>application/json: CreateInvestigationRequest {exceptionId: integer/int64 required, assignedUserId: integer/int64 required} | 200: ApiResponseInvestigationEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-30 | `GET /api/investigations/{caseId}` | get_2 | INVESTIGATION_READ | caseId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseInvestigationEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-32 | `POST /api/investigations/{caseId}/findings` | submitFindings | INVESTIGATION_UPDATE | caseId (path required): integer/int64<br>X-Correlation-Id (header): string<br>application/json: InvestigationFindingsRequest {findings: string required} | 200: ApiResponseInvestigationFindingsResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-21 | `GET /api/reconciliation` | list | RECONCILIATION_READ | status (query): string<br>reportingPeriod (query): string/date<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string<br>X-Correlation-Id (header): string | 200: ApiResponseReconciliationsEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; No approved matching policy/eligible source; executions BLOCKED |
| RECONCILIATION-19 | `POST /api/reconciliation` | execute | RECONCILIATION_EXECUTE | X-Correlation-Id (header): string<br>application/json: ExecuteReconciliationRequest {reportingPeriod: string/date required, sourceReference: string required, items: array required} | 200: ApiResponseReconciliationEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; No approved matching policy/eligible source; executions BLOCKED |
| RECONCILIATION-20 | `GET /api/reconciliation/{reconciliationId}` | get_1 | RECONCILIATION_READ | reconciliationId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseReconciliationEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; No approved matching policy/eligible source; executions BLOCKED |
| RECONCILIATION-37 | `GET /api/reconciliation/dashboard` | reconciliation | RECONCILIATION_READ | X-Correlation-Id (header): string | 200: ApiResponseReconciliationDashboardResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; No approved matching policy/eligible source; executions BLOCKED |
| RECONCILIATION-25 | `GET /api/root-causes/master` | listRootCauses | ROOT_CAUSE_READ | X-Correlation-Id (header): string | 200: ApiResponseRootCausesEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| RECONCILIATION-22 | `POST /api/variance-analysis` | create | VARIANCE_ANALYSIS_EXECUTE | X-Correlation-Id (header): string<br>application/json: CreateVarianceRequest {reconciliationRunId: integer/int64 required, analysisReference: string required, varianceAmount: number required, explanation: string required} | 200: ApiResponseVarianceEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| RECONCILIATION-23 | `GET /api/variance-analysis/{varianceId}` | get | VARIANCE_ANALYSIS_READ | varianceId (path required): integer/int64<br>X-Correlation-Id (header): string | 200: ApiResponseVarianceEnvelope {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |

## calculation-service

| API ID | Method and path | OpenAPI summary | Gateway permission | Inputs | Declared responses | State / blocker note |
|---|---|---|---|---|---|---|
| CALCULATION-07 | `GET /api/calculations` | list | CALCULATION_READ | reportingPeriod (query): string/date<br>calculationType (query): string<br>status (query): string<br>page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseCalculationListResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-06 | `GET /api/calculations/{calculationId}` | get | CALCULATION_READ | calculationId (path required): integer/int64 | 200: ApiResponseCalculationDetailsResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-25 | `POST /api/calculations/{calculationId}/approve` | approve | CALCULATION_APPROVE | calculationId (path required): integer/int64<br>application/json: CalculationApprovalRequest {approvalRemarks: string, reason: string} | 200: ApiResponseCalculationApprovalResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-17 | `GET /api/calculations/{calculationId}/audit` | audit | CALCULATION_READ | calculationId (path required): integer/int64 | 200: ApiResponseCalculationAuditResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-10 | `POST /api/calculations/{calculationId}/cancel` | cancel | CALCULATION_EXECUTE | calculationId (path required): integer/int64<br>application/json: CancelCalculationRequest {reason: string} | 200: ApiResponseCalculationLifecycleResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-27 | `POST /api/calculations/{calculationId}/lock` | lock | CALCULATION_EXECUTE | calculationId (path required): integer/int64<br>application/json: CalculationLockRequest {lockRemarks: string, reason: string} | 200: ApiResponseCalculationLockResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-09 | `POST /api/calculations/{calculationId}/recalculate` | recalculate | CALCULATION_EXECUTE | calculationId (path required): integer/int64<br>application/json: RecalculationRequest {reason: string} | 200: ApiResponseCalculationLifecycleResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-26 | `POST /api/calculations/{calculationId}/reject` | reject | CALCULATION_APPROVE | calculationId (path required): integer/int64<br>application/json: CalculationRejectionRequest {rejectionReason: string, reason: string} | 200: ApiResponseCalculationRejectionResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-24 | `POST /api/calculations/{calculationId}/retry` | retry | CALCULATION_EXECUTE | calculationId (path required): integer/int64<br>application/json: RetryCalculationRequest {retryReason: string} | 200: ApiResponseCalculationLifecycleResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-08 | `GET /api/calculations/{calculationId}/status` | status | CALCULATION_READ | calculationId (path required): integer/int64 | 200: ApiResponseCalculationStatusResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-28 | `POST /api/calculations/{calculationId}/unlock` | unlock | CALCULATION_EXECUTE | calculationId (path required): integer/int64<br>application/json: CalculationUnlockRequest {unlockReason: string, reason: string} | 200: ApiResponseCalculationUnlockResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-02 | `POST /api/calculations/capital` | capital | CALCULATION_EXECUTE | application/json: CapitalCalculationRequest {reportingPeriod: string/date required, bankId: integer/int64 required, calculationType: string required} | 200: ApiResponseCapitalCalculationResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-13 | `GET /api/calculations/capital/summary` | capitalSummary | CALCULATION_READ | No declared path/query/body input | 200: ApiResponseCapitalSummaryResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-18 | `POST /api/calculations/compare` | compare | CALCULATION_EXECUTE | application/json: CompareCalculationRequest {calculationRunIds: array, leftCalculationId: integer/int64, rightCalculationId: integer/int64} | 200: ApiResponseCalculationComparisonResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-19 | `GET /api/calculations/dashboard` | dashboard | CALCULATION_READ | No declared path/query/body input | 200: ApiResponseCalculationDashboardResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-31 | `GET /api/calculations/dependencies` | dependencies | CALCULATION_READ | reportingPeriod (query required): string/date | 200: ApiResponseCalculationDependencyResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-05 | `POST /api/calculations/execute` | execute | CALCULATION_EXECUTE | application/json: FullCalculationRequest {reportingPeriod: string/date required, bankId: integer/int64 required, modules: array required} | 200: ApiResponseCalculationExecutionResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-20 | `POST /api/calculations/export` | export | CALCULATION_EXECUTE | application/json: CalculationExportRequest {exportFormat: string, format: string, reportingPeriod: string/date, moduleType: string, calculationId: integer/int64} | 200: ApiResponseCalculationExportResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-23 | `GET /api/calculations/failed` | failed | CALCULATION_READ | page (query): integer/int32<br>size (query): integer/int32<br>sortBy (query): string<br>sortDirection (query): string | 200: ApiResponseFailedCalculationsResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-22 | `GET /api/calculations/history` | history | CALCULATION_READ | No declared path/query/body input | 200: ApiResponseCalculationHistoryResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-04 | `POST /api/calculations/leverage` | leverage | CALCULATION_EXECUTE | application/json: LeverageCalculationRequest {reportingPeriod: string/date required, bankId: integer/int64 required} | 200: ApiResponseLeverageCalculationResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-15 | `GET /api/calculations/leverage/summary` | leverageSummary | CALCULATION_READ | No declared path/query/body input | 200: ApiResponseLeverageSummaryResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-03 | `POST /api/calculations/liquidity` | liquidity | CALCULATION_EXECUTE | application/json: LiquidityCalculationRequest {reportingPeriod: string/date required, bankId: integer/int64 required, scenarioType: string required} | 200: ApiResponseLiquidityCalculationResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-14 | `GET /api/calculations/liquidity/summary` | liquiditySummary | CALCULATION_READ | No declared path/query/body input | 200: ApiResponseLiquiditySummaryResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-01 | `POST /api/calculations/rwa` | rwa | CALCULATION_EXECUTE | application/json: RwaCalculationRequest {reportingPeriod: string/date required, bankId: integer/int64 required, calculationType: string required, executionMode: string required} | 200: ApiResponseRwaCalculationResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-12 | `GET /api/calculations/rwa/exposures` | rwaExposures | CALCULATION_READ | No declared path/query/body input | 200: ApiResponseRwaExposureListResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-11 | `GET /api/calculations/rwa/summary` | rwaSummary | CALCULATION_READ | No declared path/query/body input | 200: ApiResponseRwaSummaryResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-29 | `POST /api/calculations/snapshot` | create | CALCULATION_EXECUTE | application/json: CalculationSnapshotRequest {reportingPeriod: string/date, moduleType: string, calculationId: integer/int64} | 200: ApiResponseCalculationSnapshotResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-30 | `GET /api/calculations/snapshot/{snapshotId}` | get_1 | CALCULATION_READ | snapshotId (path required): integer/int64 | 200: ApiResponseCalculationSnapshotFileResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-21 | `GET /api/calculations/statistics` | statistics | CALCULATION_READ | fromDate (query): string/date<br>toDate (query): string/date | 200: ApiResponseProcessingStatisticsResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; Dependencies ineligible; executions BLOCKED, no financial results |
| CALCULATION-16 | `POST /api/calculations/validate-inputs` | validate | CALCULATION_EXECUTE | application/json: CalculationInputValidationRequest {reportingPeriod: string/date required, bankId: integer/int64 required, moduleType: string required} | 200: ApiResponseCalculationInputValidationResponse {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; Dependencies ineligible; executions BLOCKED, no financial results |

## reporting-service

| API ID | Method and path | OpenAPI summary | Gateway permission | Inputs | Declared responses | State / blocker note |
|---|---|---|---|---|---|---|
| LIVE-ADD-REPORTING-12 | `GET /api/reporting/dashboard` | r36 | REPORT_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-04 | `GET /api/report-requests` | r4 | REPORT_REQUEST_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-01 | `POST /api/report-requests` | r1 | REPORT_REQUEST_CREATE | X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-03 | `GET /api/report-requests/{requestId}` | r3 | REPORT_REQUEST_READ | requestId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-02 | `PUT /api/report-requests/{requestId}` | r2 | REPORT_REQUEST_UPDATE | requestId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-05 | `POST /api/report-requests/{requestId}/cancel` | r5 | REPORT_REQUEST_CANCEL | requestId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-15 | `GET /api/reports` | r15 | REPORT_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-14 | `GET /api/reports/{reportId}` | r14 | REPORT_READ | reportId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-17 | `POST /api/reports/{reportId}/approve` | r17 | REPORT_APPROVE | reportId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-41 | `POST /api/reports/{reportId}/archive` | r41 | REPORT_ARCHIVE | reportId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-16 | `GET /api/reports/{reportId}/details` | r16 | REPORT_READ | reportId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-21 | `GET /api/reports/{reportId}/download` | r21 | REPORT_READ | reportId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-20 | `POST /api/reports/{reportId}/export` | r20 | REPORT_EXPORT | reportId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-13 | `POST /api/reports/{reportId}/regenerate` | r13 | REPORT_GENERATE | reportId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-18 | `POST /api/reports/{reportId}/reject` | r18 | REPORT_APPROVE | reportId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-19 | `POST /api/reports/{reportId}/submit` | r19 | REPORT_SUBMIT | reportId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-22 | `POST /api/reports/{reportId}/supporting-documents` | r22 | DOCUMENT_CREATE | reportId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| LIVE-ADD-REPORTING-11 | `GET /api/reports/audit` | r39 | AUDIT_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-12 | `POST /api/reports/generate` | r12 | REPORT_GENERATE | X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| REPORTING-38 | `GET /api/reports/submission-status` | r38 | REPORT_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| LIVE-ADD-REPORTING-08 | `POST /api/report-template-copies` | r40 | REPORT_TEMPLATE_CREATE | X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-09 | `GET /api/report-templates` | r9 | REPORT_TEMPLATE_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-06 | `POST /api/report-templates` | r6 | REPORT_TEMPLATE_CREATE | X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-08 | `GET /api/report-templates/{templateId}` | r8 | REPORT_TEMPLATE_READ | templateId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-07 | `PUT /api/report-templates/{templateId}` | r7 | REPORT_TEMPLATE_UPDATE | templateId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-11 | `GET /api/report-templates/{templateId}/versions` | r11 | REPORT_TEMPLATE_READ | templateId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-10 | `POST /api/report-template-versions` | r10 | REPORT_TEMPLATE_CREATE | X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-25 | `DELETE /api/supporting-documents/{documentId}` | r25 | DOCUMENT_DELETE | documentId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| REPORTING-23 | `GET /api/supporting-documents/{documentId}` | r23 | DOCUMENT_READ | documentId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-24 | `GET /api/supporting-documents/{documentId}/download` | r24 | DOCUMENT_READ | documentId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| REPORTING-28 | `GET /api/workflows` | r28 | WORKFLOW_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| REPORTING-26 | `POST /api/workflows` | r26 | WORKFLOW_CREATE | X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| REPORTING-27 | `GET /api/workflows/{workflowId}` | r27 | WORKFLOW_READ | workflowId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| LIVE-ADD-REPORTING-10 | `GET /api/workflows/{workflowId}/approval-history` | r34 | WORKFLOW_READ | workflowId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| REPORTING-31 | `POST /api/workflows/{workflowId}/approve` | r31 | Stage-specific REPORT_* permission; Reporting checks exact stage and role | workflowId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| REPORTING-29 | `POST /api/workflows/{workflowId}/assign` | r29 | WORKFLOW_ASSIGN | workflowId (path required): string<br>X-Correlation-Id (header): string<br>application/json: `{"assignedEmployeeId":"EMP1006"}` (optional individual assignment; stage role is fixed) | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Senior Manager coordinator only; Identity verifies employee active status, role, permission and bank scope |
| REPORTING-33 | `GET /api/workflows/{workflowId}/assignments` | r33 | WORKFLOW_READ | workflowId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| LIVE-ADD-REPORTING-01 | `GET /api/workflows/{workflowId}/queries` | listQueries | WORKFLOW_READ | workflowId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| LIVE-ADD-REPORTING-02 | `POST /api/workflows/{workflowId}/queries` | raiseQuery | REPORT_REGULATORY_REVIEW | workflowId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| LIVE-ADD-REPORTING-07 | `POST /api/workflows/{workflowId}/queries/{queryId}/accept` | acceptQuery | REPORT_REGULATORY_REVIEW | workflowId (path required): string<br>queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| LIVE-ADD-REPORTING-06 | `POST /api/workflows/{workflowId}/queries/{queryId}/assign` | assignQuery | QUERY_UPDATE | workflowId (path required): string<br>queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: `{"assignedRole":"Risk Analyst","assignedEmployeeId":"EMP1006"}` | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Senior Manager coordinator only; Identity verifies employee active status, role, permission and bank scope before assignment |
| LIVE-ADD-REPORTING-09 | `GET /api/workflows/{workflowId}/queries/{queryId}/history` | queryHistory | WORKFLOW_READ | workflowId (path required): string<br>queryId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| LIVE-ADD-REPORTING-05 | `POST /api/workflows/{workflowId}/queries/{queryId}/reopen` | reopenQuery | REPORT_REGULATORY_REVIEW | workflowId (path required): string<br>queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| LIVE-ADD-REPORTING-04 | `POST /api/workflows/{workflowId}/queries/{queryId}/resolve` | resolveQuery | QUERY_UPDATE | workflowId (path required): string<br>queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| LIVE-ADD-REPORTING-03 | `POST /api/workflows/{workflowId}/queries/{queryId}/responses` | respondToQuery | Delegated correction permission; Reporting checks assignee eligibility | workflowId (path required): string<br>queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| REPORTING-30 | `POST /api/workflows/{workflowId}/reassign` | r30 | WORKFLOW_ASSIGN | workflowId (path required): string<br>X-Correlation-Id (header): string<br>application/json: `{"assignedEmployeeId":"EMP1006"}` (optional individual assignment; stage role is fixed) | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Senior Manager coordinator only; Identity verifies employee active status, role, permission and bank scope |
| REPORTING-32 | `POST /api/workflows/{workflowId}/reject` | r32 | Stage-specific REPORT_* permission; Reporting checks exact stage and role | workflowId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| REPORTING-37 | `GET /api/workflows/dashboard` | r37 | WORKFLOW_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation; No approved snapshot/renderer or business workflow fixtures; fail-closed |
| REPORTING-35 | `GET /api/workflow-stage-masters` | r35 | WORKFLOW_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |

## notification-service

| API ID | Method and path | OpenAPI summary | Gateway permission | Inputs | Declared responses | State / blocker note |
|---|---|---|---|---|---|---|
| LIVE-ADD-NOTIFICATION-01 | `POST /api/notifications/send` | p31 | UNMAPPED — verify current Gateway matcher before testing | X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data; No delivery provider; do not claim delivery |
| NOTIFICATION-23 | `GET /api/queries` | p23 | QUERY_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-01 | `POST /api/queries` | p1 | QUERY_UPDATE | X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-04 | `DELETE /api/queries/{queryId}` | p4 | QUERY_DELETE | queryId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-02 | `GET /api/queries/{queryId}` | p2 | QUERY_READ | queryId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-03 | `PUT /api/queries/{queryId}` | p3 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-07 | `POST /api/queries/{queryId}/accept` | p7 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-05 | `POST /api/queries/{queryId}/assign` | p5 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-19 | `GET /api/queries/{queryId}/attachments` | p19 | QUERY_READ | queryId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-20 | `POST /api/queries/{queryId}/attachments` | p20 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-21 | `GET /api/queries/{queryId}/attachments/{attachmentId}` | p21 | QUERY_READ | queryId (path required): string<br>attachmentId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-11 | `POST /api/queries/{queryId}/clarification` | p11 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-12 | `POST /api/queries/{queryId}/clarification-response` | p12 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-16 | `POST /api/queries/{queryId}/close` | p16 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-13 | `POST /api/queries/{queryId}/escalate` | p13 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-18 | `GET /api/queries/{queryId}/history` | p18 | QUERY_READ | queryId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-14 | `POST /api/queries/{queryId}/hold` | p14 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-06 | `POST /api/queries/{queryId}/reassign` | p6 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-08 | `POST /api/queries/{queryId}/reject` | p8 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-17 | `POST /api/queries/{queryId}/reopen` | p17 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-10 | `GET /api/queries/{queryId}/responses` | p10 | QUERY_READ | queryId (path required): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-09 | `POST /api/queries/{queryId}/responses` | p9 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-15 | `POST /api/queries/{queryId}/resume` | p15 | QUERY_UPDATE | queryId (path required): string<br>X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| LIVE-ADD-NOTIFICATION-02 | `GET /api/queries/aging` | p32 | QUERY_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-24 | `GET /api/queries/assigned` | p24 | QUERY_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-28 | `POST /api/queries/bulk-assign` | p28 | QUERY_UPDATE | X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-25 | `GET /api/queries/closed` | p25 | QUERY_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-22 | `GET /api/queries/dashboard` | p22 | QUERY_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-30 | `POST /api/queries/export` | p30 | QUERY_UPDATE | X-Correlation-Id (header): string<br>application/json: object | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | State-changing/action; require approved test data |
| NOTIFICATION-27 | `GET /api/queries/metrics` | p27 | QUERY_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-26 | `GET /api/queries/overdue` | p26 | QUERY_READ | X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |
| NOTIFICATION-29 | `GET /api/queries/search` | p29 | QUERY_READ | term (query): string<br>status (query): string<br>X-Correlation-Id (header): string | 200: ApiResponseObject {success: boolean, message: string, code: string, data: object, errors: object, status: integer/int32, path: string, method: string, traceId: string, timestamp: string/date-time} | Read operation |

## Historical API positions absent from current OpenAPI

| Historical ID | Method and path | Current status |
|---|---|---|
| REPORTING-34 | `GET /api/workflows/{workflowId}/approvals` | Not published in current live OpenAPI; do not test as a current route |
| REPORTING-36 | `GET /api/reports/dashboard` | Not published in current live OpenAPI; do not test as a current route |
| REPORTING-39 | `GET /api/reports/{reportId}/audit-history` | Not published in current live OpenAPI; do not test as a current route |
| REPORTING-40 | `POST /api/report-templates/{templateId}/copy` | Not published in current live OpenAPI; do not test as a current route |
| NOTIFICATION-31 | `POST /api/queries/{queryId}/notify` | Not published in current live OpenAPI; do not test as a current route |
| NOTIFICATION-32 | `GET /api/queries/aging-report` | Not published in current live OpenAPI; do not test as a current route |

## Safe use

- Copy IDs only from actual authorized responses in this environment.
- The Gateway permission does not replace downstream role, stage, maker-checker, bank or eligibility enforcement.
- An HTTP success envelope does not prove a business operation succeeded. Inspect domain status, eligibility, reason and persisted records.
- Do not invoke POST/PUT/PATCH/DELETE actions without an approved test environment and explicit test data. GET can still expose protected data.



--------

SELECT current_database(), current_user,
       inet_server_addr()::text, inet_server_port();

SELECT r.name AS role_name, p.code, p.status
FROM identity_schema.role_permissions rp
JOIN identity_schema.roles r ON r.id = rp.role_id
JOIN identity_schema.permissions p ON p.id = rp.permission_id
WHERE r.name IN ('ADMIN', 'Super Admin')
  AND p.code = 'USER_ACCESS_CODE_MANAGE';



  ------

  -- Additive OTP storage and authorization migration for an existing Identity schema.
BEGIN;

CREATE TABLE IF NOT EXISTS identity_schema.user_access_codes (
    id BIGSERIAL PRIMARY KEY,
    batch_id UUID NOT NULL,
    user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    code_hash VARCHAR(60) NOT NULL,
    purpose VARCHAR(30) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at TIMESTAMPTZ,
    failed_attempts INTEGER NOT NULL DEFAULT 0,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT REFERENCES identity_schema.users(id) ON DELETE SET NULL,
    CONSTRAINT chk_user_access_code_purpose
        CHECK (purpose IN ('LOGIN', 'PASSWORD_RESET')),
    CONSTRAINT chk_user_access_code_failed_attempts
        CHECK (failed_attempts >= 0)
);

CREATE TABLE IF NOT EXISTS identity_schema.otp_attempt_rate_limits (
    subject_hash VARCHAR(64) NOT NULL,
    purpose VARCHAR(30) NOT NULL,
    window_started_at TIMESTAMPTZ NOT NULL,
    request_count INTEGER NOT NULL,
    PRIMARY KEY (subject_hash, purpose),
    CONSTRAINT chk_otp_rate_limit_purpose
        CHECK (purpose IN ('LOGIN', 'PASSWORD_RESET')),
    CONSTRAINT chk_otp_rate_limit_request_count CHECK (request_count > 0)
);

CREATE INDEX IF NOT EXISTS idx_user_access_codes_user_purpose_state
    ON identity_schema.user_access_codes(user_id, purpose, expires_at);
CREATE INDEX IF NOT EXISTS idx_user_access_codes_batch
    ON identity_schema.user_access_codes(batch_id);

INSERT INTO identity_schema.permissions(code, name, description)
VALUES (
    'USER_ACCESS_CODE_MANAGE',
    'Manage employee access-code batches',
    'Generate, inspect, and revoke employee OTP batches'
)
ON CONFLICT (code) DO NOTHING;

INSERT INTO identity_schema.role_permissions(role_id, permission_id)
SELECT role.id, permission.id
FROM identity_schema.roles AS role
JOIN identity_schema.permissions AS permission
  ON permission.code = 'USER_ACCESS_CODE_MANAGE'
WHERE role.name IN ('ADMIN', 'Super Admin')
ON CONFLICT DO NOTHING;

COMMIT;