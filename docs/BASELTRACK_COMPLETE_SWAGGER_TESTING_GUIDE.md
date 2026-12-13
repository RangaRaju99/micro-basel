# BaselTrack Complete Swagger Testing Guide

This is the entry point for safe manual API testing in the local development environment.
It describes current source, live Gateway OpenAPI documents, and the current local database;
it does not claim that blocked financial or regulatory integrations are operational.

## Current verified starting point

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Gateway: `http://localhost:8080`
- OpenAPI service documents: `/{service}/v3/api-docs`
- Current published operations: **250** across seven services.
- Database: seven service schemas, 83 application tables, 11 active development users,
  two active demo banks, 108 permission rows (106 active), and seven Configuration modules.
- Business fixtures, including ingestion submissions, calculations, reconciliations, reports,
  workflow records, and notifications, are not seeded.
- All service health/readiness endpoints and the seven proxied OpenAPI documents were verified
  healthy in the current local runtime. The user must check their own runtime before testing.

## Before using Swagger

1. Read [startup and access](swagger-testing/01-STARTUP-AND-ACCESS.md). The startup scripts
   reuse healthy services; do not stop or restart them just to test Swagger.
2. Read [security and RBAC](swagger-testing/03-RBAC-AND-SECURITY.md). Use only provisioned,
   privately obtained credentials. Never paste passwords or tokens into chat, files, or logs.
3. Use the fixture templates in [fixtures](swagger-testing/fixtures/README.md); they are
   placeholders, not approved business records.
4. Do not send identity or internal-signing headers from Swagger. Gateway derives and signs the
   authenticated identity and bank scope.
5. Do not create, upload, approve, delete, submit, or execute business records unless the local
   environment and that specific test data are approved for mutation.

## Sequential walkthrough

1. Check Eureka, Gateway and business-service readiness using the health URLs in
   [startup and access](swagger-testing/01-STARTUP-AND-ACCESS.md).
2. Open Swagger UI and select **identity-service**. Sign in with a provisioned employee ID and
   a private development password. Copy the `accessToken` from the response without logging it.
3. In **Authorize**, paste only the token value; Swagger adds the Bearer prefix.
4. Start with read-only checks: `GET /api/profile`, `GET /api/roles` (where authorized),
   `GET /api/modules`, service dashboards and other `GET` operations. Obtain IDs from actual API
   responses; never assume IDs from another database.
5. Exercise role-denial and bank-scope tests only with accounts that have the documented
   permissions/scopes. Expected denial is `403`; do not spoof trusted identity headers.
6. Follow the supported flow and its hard stops in the [service walkthrough](swagger-testing/06-INGESTION-AND-DATA-QUALITY.md),
   [calculation/reconciliation guide](swagger-testing/07-RECONCILIATION-AND-CALCULATION.md),
   and [reporting guide](swagger-testing/08-REPORTING-WORKFLOW-AND-QUERIES.md).
7. Record request method/path, correlation ID, status, response code/message, and generated IDs.
   Redact tokens, passwords, personal data and internal signing material.
8. Use [database verification](swagger-testing/10-TROUBLESHOOTING-AND-DATABASE-CHECKS.md) to
   confirm only the expected rows changed. Its SQL is read-only and ends with `ROLLBACK`.

## Retest centralized Swagger bearer authorization

1. Select **identity-service** and call `POST /api/auth/login` using an approved employee ID and
   the privately held development password. Do not copy the password or either token into chat,
   files or logs.
2. Copy only `accessToken` into **Authorize**. Expand `GET /api/profile`, select **Try it out**,
   then **Execute**. Confirm the generated cURL contains
   `Authorization: Bearer <accessToken>` and the valid-token response is HTTP 200.
3. Confirm the cURL does not contain `X-User-Id`, `X-Bank-Ids`, roles, permissions or internal
   signing headers. `X-Correlation-Id` may appear for tracing.
4. Remove authorization and repeat `GET /api/profile`; it should return HTTP 401. Invalid,
   expired and revoked tokens should also return 401.
5. Use **Select a definition** to switch among Identity, Configuration, Ingestion, Reconciliation,
   Calculation, Reporting and Notification. Protected operations use the same bearer authorization.
   The only public business operations are the five approved Identity authentication POST routes
   listed in [identity and sessions](swagger-testing/02-IDENTITY-AND-SESSIONS.md).
6. With the same valid token, verify read-only `GET /api/banks` and `GET /api/roles` as authorized.
   These requests must not require manually supplied trusted identity or HMAC headers.

## Route inventory and guide documents

The [complete API reference](swagger-testing/05-COMPLETE-API-TESTING-REFERENCE.md) is generated
from the seven live OpenAPI documents and the historical ID matrix. It lists each current
operation's inputs, response schemas/statuses, Gateway permission and state-change caution.
It also identifies six historical route positions no longer present in live OpenAPI.

| Document | Scope |
|---|---|
| [01 Startup and access](swagger-testing/01-STARTUP-AND-ACCESS.md) | Safe local startup, health and Swagger access |
| [02 Identity and sessions](swagger-testing/02-IDENTITY-AND-SESSIONS.md) | Login, refresh, logout, session checks |
| [03 RBAC and security](swagger-testing/03-RBAC-AND-SECURITY.md) | HS256, trusted headers, roles and bank scopes |
| [04 Configuration](swagger-testing/04-CONFIGURATION-AND-REFERENCE-DATA.md) | Modules, configurations, Code Masters and test boundaries |
| [05 Complete API reference](swagger-testing/05-COMPLETE-API-TESTING-REFERENCE.md) | All currently published operations |
| [06 Ingestion and data quality](swagger-testing/06-INGESTION-AND-DATA-QUALITY.md) | Upload lifecycle and malware/parser limitations |
| [07 Reconciliation and calculation](swagger-testing/07-RECONCILIATION-AND-CALCULATION.md) | Eligibility checks and blocked execution states |
| [08 Reporting and workflow queries](swagger-testing/08-REPORTING-WORKFLOW-AND-QUERIES.md) | Report gates, stage order and query distinction |
| [09 Notifications and integrations](swagger-testing/09-NOTIFICATIONS-AND-INTEGRATIONS.md) | Provider availability and expected delivery behavior |
| [10 Troubleshooting and database checks](swagger-testing/10-TROUBLESHOOTING-AND-DATABASE-CHECKS.md) | Common errors, read-only SQL and verification |

## Known blockers — do not treat as test failures

- Uploaded data remains `UNVERIFIED` until a malware scanner can mark it `CLEAN`; no such scanner
  or clean-marking API is available.
- Scheduled ingestion has no external source connector. CSV parsing is structural only; XLSX,
  XML and JSON parser integrations are unavailable.
- Reconciliation has no approved matching policy/eligible source dataset. API 4.18,
  `GET /api/dq/validated-risk-inputs`, reports `BLOCKED`.
- Calculation dependencies report `eligible=false`; execution records are `BLOCKED`, not Basel
  IV capital/liquidity/leverage results.
- Reporting generation requires an approved calculation snapshot, approved template content and
  a renderer. Current generation is fail-closed; no report/workflow fixtures exist.
- Workflow individual assignment/delegation awaits an approved Identity employee-eligibility
  contract. External filing, email and other notification providers are not configured.
- The Reporting workflow query API uses Reporting-owned workflow-query tables. The Notification
  `/api/queries/**` API is a separate resource and must not be used as if it were the same record.

## Reference material

- [Current database readiness](DATABASE_READINESS_REPORT.md)
- [Gateway authorization matrix](GATEWAY_AUTHORIZATION_MATRIX.md)
- [RBAC permission matrix](RBAC_PERMISSION_MATRIX.md)
- [Source/live API traceability comparison](OPENAPI_242_CONTRACT_MATRIX.md)
- [Original historical API traceability inventory](API_TRACEABILITY_MATRIX.md)

