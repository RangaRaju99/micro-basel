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

Read-only inspection verified PostgreSQL connectivity. The explicitly approved initialization
and RBAC migration are already applied; read-only checks confirmed seven schemas, 80 tables, and
103 permission rows (101 active). Do not rerun initialization or migrations without separate
approval.

```powershell
.\scripts\initialize-baseltrack.ps1 -Approved
```

It creates schemas, tables, indexes, migrations, and reference catalog data in a single transaction.
It does not create database roles or grants. The current database has already been initialized.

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

Development seeding is opt-in and only runs with the `local` Spring profile. To seed the eleven
specified employee IDs, supply privately:

- `DEFAULT_EMPLOYEE_PASSWORD`, meeting the current password policy.
- `DEVELOPMENT_EMPLOYEES_JSON`, mapping each employee ID to its approved email and existing,
  active bank **codes** (not database IDs).
- `DEVELOPMENT_ROLE_PERMISSIONS_JSON`, mapping each non-Super-Admin role to existing permission codes.
- `DEVELOPMENT_USER_SEED_ENABLED=true` only when those mappings are approved.

The initializer never resets an existing account or replaces its role. It does not invent email,
bank, or permission assignments. It resolves bank codes to persisted active bank records and
validates all input mappings before creating accounts or roles. Super Admin receives all active
permissions only when the role is newly created; an existing Super Admin must already have every
active permission. Obtain explicit approval before granting this elevated access. Backend
maker-checker checks still apply.

The supplied common development password is shorter than the active 12-character minimum. Choose
a new private development-only password that is 12-128 characters and includes uppercase,
lowercase, a digit, and a special character. Do not reuse the value from the supplied reference.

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

The complete unapproved candidate for `DEVELOPMENT_ROLE_PERMISSIONS_JSON` is in the
[RBAC permission matrix](RBAC_PERMISSION_MATRIX.md). It uses existing permission codes, but several
codes combine approval with general write/execute operations. Do not copy it until an access owner
approves the exact list or approves a narrower permission-model change.

In `.env`, set each JSON object as a compact one-line value only after approval. The permission
catalog contains 103 codes (101 active); no bank-code assignments or role grants are approved yet.
The reference explicitly says not to invent bank assignments or permission codes. Do not enable
seeding if an employee's email, active bank code, role permissions, or development password is
unknown.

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

Eureka is healthy and ready on port 8761 (PID 2996). All eight applications are registered `UP`,
all health/readiness probes report `UP`, Gateway Swagger returns HTTP 200, and all seven proxied
OpenAPI documents return HTTP 200 with non-empty operation paths. The startup scripts reuse a
healthy Eureka instance and start business services sequentially, waiting for health, readiness,
and Eureka registration. Gateway starts last.

```powershell
.\scripts\start-eureka.ps1
.\scripts\start-business-services.ps1
```

The application seeder remains disabled. The local startup scripts force
`DEVELOPMENT_USER_SEED_ENABLED=false`, reject an enabled seed flag, and do not provide a seed
switch. Do not work around this guard: exact employee emails, active bank codes, and role grants
remain unapproved. A future seeding workflow requires explicit approval and a deliberate launcher
change.

The candidate codes `DEMO001` and `DEMO002` are review-only suggestions from the supplied
reference; neither bank exists in the database. Approve each bank's name/code and each employee's
bank scope before creating records. Do not replace the bank-code placeholders with guessed codes.

### Post-approval Swagger verification plan

After an access owner approves the mappings and a separately authorized seed workflow is run:

1. Log in using one approved development account and confirm the access token is returned without
   being written to application logs or source files.
2. Verify a permitted read through Gateway and confirm a user lacking that permission receives
   `403` for the same operation.
3. Verify bank-scoped reads allow only the approved bank IDs; a second bank must be denied.
4. Confirm client-supplied identity headers cannot change the user, role, permissions, or bank
   scope seen by a business service.
5. Refresh once, verify rotation invalidates the prior refresh token, then verify logout/revocation
   prevents subsequent access.
6. Verify expired access/session tokens fail closed and public Swagger/OpenAPI endpoints remain
   available without a bearer token.

Do not run this plan or create accounts until the employee/bank/role approvals exist. Supported
financial and regulatory operations remain blocked until their required approved business inputs
are also configured.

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
