# Swagger Runtime Credential Checklist

Provide these values privately in `.env`, Jenkins credentials, or a secret manager.
Do not place real passwords or secret keys in source control or in chat.

## 1. PostgreSQL database

Required values:

```text
DB_HOST=
DB_PORT=
DB_NAME=
DB_USERNAME=
DB_PASSWORD=
DB_URL=
```

Example format:

```text
DB_URL=jdbc:postgresql://<host>:5432/baseltrack
```

The current local `.env` configures one account for all seven services. The account verified by
the readiness check is the PostgreSQL `postgres` superuser; using it for long-running applications
is a local-only risk and must be explicitly confirmed before startup. Do not edit the existing
`.env` to make the change--update private credentials locally if the account decision differs.

Required database state:

- PostgreSQL is reachable from this development machine.
- The remote database is not shared with unapproved destructive operations.
- The following schemas exist:
  - `identity_schema`
  - `configuration_schema`
  - `ingestion_schema`
  - `reconciliation_schema`
  - `calculation_schema`
  - `reporting_schema`
  - `notification_schema`
- Tables and entity mappings match the prepared SQL scripts.
- Read-only verification is approved before schema or seed execution.

Read-only inspection verified PostgreSQL connectivity. The current local database has seven
schemas, 83 application tables, 108 permission rows (106 active), the Reporting workflow schema,
16 active roles, 11 active development users, two banks and seven Configuration modules. Do not
rerun initialization or migrations against this database.

The initializer is for an explicitly approved fresh/local setup only; it is not part of Swagger
testing and must not be rerun against the current initialized database.

For a fresh, explicitly approved setup, the initializer creates schemas, tables, indexes,
migrations and reference catalog data in a transaction; it does not create database roles or
grants. The current database is already initialized.

## 2. Eureka

```text
EUREKA_HOST=
EUREKA_PORT=8761
EUREKA_URL=
EUREKA_PREFER_IP=false
```

Example URL:

```text
EUREKA_URL=http://localhost:8761/eureka/
```

Local Eureka security is disabled by default. Credentials are only needed if the optional
`EUREKA_SECURITY_ENABLED=true` mode is explicitly selected.

## 3. JWT authentication

```text
BASELTRACK_SECRET=
JWT_EXPIRATION=900000
JWT_REFRESH_EXPIRATION=604800000
JWT_ISSUER=
JWT_AUDIENCE=
PASSWORD_RESET_EXPIRATION=900000
SESSION_ABSOLUTE_LIFETIME=28800000
```

`BASELTRACK_SECRET` must be a cryptographically secure Base64 value with at least 32 decoded
bytes. The PowerShell loader derives the HS256 `JWT_SECRET` and distinct internal signing keys
using HKDF-SHA256. The master is never exported to Java; only Identity and API Gateway receive
the derived JWT key.

Generate one locally:

```powershell
openssl rand -base64 32
```

No individual signing keys need to be manually provided. The loader derives only active
relationships. Calculation-to-Reconciliation uses the distinct
`CALCULATION_TO_RECONCILIATION_SIGNING_KEY`.

The authenticated user must have `DQ_READ`, and
`GET /api/calculations/dependencies` requires a single authorized bank scope
for Reconciliation API 4.18.

## 4. Initial identity data

The current local database already contains the approved eleven development identities, two banks,
their roles, permission mappings and bank scopes. Do not run the seed workflow again against this
database. The following settings apply only to a separately approved new local database.

Development seeding is opt-in and only runs with the `local` Spring profile. For a new environment,
supply privately:

- `DEFAULT_EMPLOYEE_PASSWORD`, meeting the current password policy.
- `DEVELOPMENT_EMPLOYEES_JSON`, mapping each employee ID to its approved email and active bank
  **codes** (not database IDs). A code must already exist or be included in the separately approved
  `DEVELOPMENT_BANKS_JSON` fixtures.
- `DEVELOPMENT_BANKS_JSON`, containing only exact bank fixtures approved for that new environment.
- `DEVELOPMENT_ROLE_PERMISSIONS_JSON`, mapping each non-Super-Admin role to existing permission codes.
- `DEVELOPMENT_USER_SEED_ENABLED=true` only when those mappings are approved.

The initializer never resets an existing account or replaces its role. It does not invent email,
bank, or permission assignments. It resolves bank codes to persisted active bank records and
validates all input mappings before creating accounts or roles. Super Admin receives all active
permissions only when the role is newly created; an existing Super Admin must already have every
active permission. Obtain explicit approval before granting this elevated access. Backend
maker-checker checks still apply.

Choose a private development-only password that is 12-128 characters and includes uppercase,
lowercase, a digit, and a special character.

The following is a **shape-only template**, not approved access data. Replace every placeholder
with privately approved values. Emails use the reserved `.invalid` domain so they cannot be
mistaken for working delivery addresses. Use one-line JSON values in `.env`; the placeholders
below will fail validation until replaced with real approved local data.

`DEVELOPMENT_EMPLOYEES_JSON` value:

```json
{
  "EMP1001": {"email": "emp1001@example.invalid", "bankCodes": ["REPLACE_WITH_ACTIVE_BANK_CODE"]},
  "EMP1002": {"email": "emp1002@example.invalid", "bankCodes": ["REPLACE_WITH_ACTIVE_BANK_CODE"]},
  "EMP1003": {"email": "emp1003@example.invalid", "bankCodes": ["REPLACE_WITH_ACTIVE_BANK_CODE"]},
  "EMP1004": {"email": "emp1004@example.invalid", "bankCodes": ["REPLACE_WITH_ACTIVE_BANK_CODE"]},
  "EMP1005": {"email": "emp1005@example.invalid", "bankCodes": ["REPLACE_WITH_ACTIVE_BANK_CODE"]},
  "EMP1006": {"email": "emp1006@example.invalid", "bankCodes": ["REPLACE_WITH_ACTIVE_BANK_CODE"]},
  "EMP1007": {"email": "emp1007@example.invalid", "bankCodes": ["REPLACE_WITH_ACTIVE_BANK_CODE"]},
  "EMP1008": {"email": "emp1008@example.invalid", "bankCodes": ["REPLACE_WITH_ACTIVE_BANK_CODE"]},
  "EMP1009": {"email": "emp1009@example.invalid", "bankCodes": ["REPLACE_WITH_ACTIVE_BANK_CODE"]},
  "EMP1010": {"email": "emp1010@example.invalid", "bankCodes": ["REPLACE_WITH_ACTIVE_BANK_CODE"]},
  "EMP1011": {"email": "emp1011@example.invalid", "bankCodes": ["REPLACE_WITH_ACTIVE_BANK_CODE"]}
}
```

The owner-approved development mappings are recorded in
`docs/proposals/development-access-proposal.json` and are provisioned in the current database. The
workflow implementation includes these five stage-specific permissions:
`REPORT_RISK_REVIEW`, `REPORT_FINANCE_REVIEW`, `REPORT_COMPLIANCE_APPROVE`,
`REPORT_MANAGEMENT_APPROVE`, and `REPORT_REGULATORY_REVIEW`. They are enforced by both Gateway and
Reporting. The current database has 108 permission rows (106 active) and 83 tables, including the
workflow schema and query/history tables.

For a new environment, configure JSON values privately only after separate provisioning
authorization and a passing read-only preflight. Do not edit the current `.env` or enable seeding
for this Swagger guide.

Do not provide real production passwords in chat or source files.

## 5. Service ports

```text
EUREKA_PORT=8761
GATEWAY_PORT=8080
IDENTITY_SERVICE_PORT=8081
CONFIGURATION_SERVICE_PORT=8082
INGESTION_SERVICE_PORT=8083
CALCULATION_SERVICE_PORT=8084
RECONCILIATION_SERVICE_PORT=8085
REPORTING_SERVICE_PORT=8086
NOTIFICATION_SERVICE_PORT=8087
```

## 6. Swagger and CORS

```text
SWAGGER_ENABLED=true
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:4200
```

Expected Swagger URL:

```text
http://localhost:8080/swagger-ui.html
```

or:

```text
http://localhost:8080/swagger-ui/index.html
```

Current verification found Eureka ready, all eight applications registered `UP`, all health/readiness
probes healthy, and Gateway Swagger plus all seven proxied OpenAPI documents returning HTTP 200.
The current local database contains the applied workflow migrations and provisioned access.

```powershell
.\scripts\start-eureka.ps1
.\scripts\start-business-services.ps1
```

The startup scripts reuse healthy services and keep development seeding disabled. Do not run the
initializer or seeder against this provisioned database. The approved banks are `DEMO001` and
`DEMO002`; retrieve their environment-specific numeric IDs through an authorized API response.

Authentication, role denials, bank scope, refresh rotation and logout were verified. Business
workflow execution remains blocked by missing approved inputs and providers; see the
[complete Swagger guide](BASELTRACK_COMPLETE_SWAGGER_TESTING_GUIDE.md) and
[Phase 22 report](PHASE_22_IMPLEMENTATION_REPORT.md). Do not send internal identity headers or
perform state-changing business requests without explicit test authorization.

## 7. Optional runtime settings

```text
DB_POOL_MAX_SIZE=5
DB_POOL_MIN_IDLE=1
DB_CONNECTION_TIMEOUT=30000
INTERNAL_AUTH_TIMESTAMP_WINDOW_SECONDS=60
FEIGN_CONNECT_TIMEOUT_MS=3000
FEIGN_READ_TIMEOUT_MS=10000
OUTBOX_ENABLED=false
OUTBOX_POLL_INTERVAL_MS=5000
OUTBOX_BATCH_SIZE=50
SESSION_VERIFICATION_TIMEOUT_MS=3000
```

## 8. Business approval details

These are required for complete workflows, not merely Swagger startup:

- Approved source systems and feeds
- Approved feed file formats and layouts
- CSV, XML, JSON or XLSX schemas
- DQ validation rules
- Reconciliation matching keys
- Reconciliation tolerances
- RWA risk weights
- Capital requirements
- Liquidity formulas
- Leverage formulas
- Regulatory parameter versions
- Report template layouts
- Report line mappings
- Filing/submission mechanism
- Notification SLA deadlines
- Escalation hierarchy
- Query aging buckets
- Malware-scanning provider
- SMTP, SMS or push provider, if approved
- External reporting-filing endpoint
- Separate authorization to apply the database migrations and to provision local access.
- A private development-only password that satisfies the current policy.
- Approved financial policies, input provenance, filing, malware-scanning, and external-notification
  providers; related operations remain blocked until configured.

Missing business definitions must remain blocked rather than invented.

## 9. Secure submission format

Send only non-secret summaries in chat:

```text
PostgreSQL host:
PostgreSQL port:
Database name:
Database access confirmed:
psql/driver available:

Eureka URL:
Eureka local security explicitly enabled (yes/no):

JWT issuer:
JWT audience:
Base secret stored in private .env and derived keys loaded for Identity/Gateway:

Gateway inbound keys derived by loader:
Active caller-target keys derived by loader:

Development employee email/bank mappings configured privately:
Role-permission mappings approved and configured privately:

Swagger enabled:
CORS origins:

Approved source/feed definitions available:
Approved financial policies available:
Approved report templates available:
Approved SLA/escalation rules available:
Malware scanner available:
External filing provider available:
SMTP/SMS/push provider available:
```

## Current Reporting source gate

The current report-generation path does not trust or persist a client-supplied calculation ID and
remains blocked until an approved Calculation snapshot handoff and real renderer exist.
Exports/downloads do not return placeholder success responses. Internal submission is distinct
from external filing. Resolved queries require independent reviewer acceptance, and individual
assignment/delegation requires an approved Identity eligibility contract.

The workflow schema and stage-permission migrations are applied locally. Report generation and
individual assignment remain fail-closed because their approved Calculation snapshot and Identity
eligibility contracts are unavailable. No migrations, provisioning or service restarts are part of
Swagger testing. See [the approval packet](proposals/phase22-runtime-approval-packet.md) and the
current [API traceability disposition](API_TRACEABILITY_MATRIX.md#current-reporting-source-disposition).
