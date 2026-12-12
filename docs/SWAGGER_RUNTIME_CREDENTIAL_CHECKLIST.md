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

Approved service-specific database credentials:

| Service | Username | Password |
|---|---|---|
| Identity | `IDENTITY_DB_USERNAME=` | `IDENTITY_DB_PASSWORD=` |
| Configuration | `CONFIGURATION_DB_USERNAME=` | `CONFIGURATION_DB_PASSWORD=` |
| Ingestion | `INGESTION_DB_USERNAME=` | `INGESTION_DB_PASSWORD=` |
| Reconciliation | `RECONCILIATION_DB_USERNAME=` | `RECONCILIATION_DB_PASSWORD=` |
| Calculation | `CALCULATION_DB_USERNAME=` | `CALCULATION_DB_PASSWORD=` |
| Reporting | `REPORTING_DB_USERNAME=` | `REPORTING_DB_PASSWORD=` |
| Notification | `NOTIFICATION_DB_USERNAME=` | `NOTIFICATION_DB_PASSWORD=` |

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

Do not provide or execute a database mutation script unless explicitly approved.

## 2. Eureka

```text
EUREKA_HOST=
EUREKA_PORT=8761
EUREKA_URL=
EUREKA_USERNAME=
EUREKA_PASSWORD=
EUREKA_PREFER_IP=false
```

Example URL:

```text
EUREKA_URL=http://localhost:8761/eureka/
```

## 3. JWT authentication

```text
JWT_SECRET=
JWT_EXPIRATION=900000
JWT_REFRESH_EXPIRATION=604800000
JWT_ISSUER=
JWT_AUDIENCE=
PASSWORD_RESET_EXPIRATION=900000
SESSION_ABSOLUTE_LIFETIME=28800000
```

`JWT_SECRET` must be a cryptographically secure Base64-encoded secret of at least 32 bytes.

Generate one locally:

```powershell
openssl rand -base64 32
```

## 4. Gateway-to-service internal signing keys

Generate one different Base64 key for every relationship:

```text
GATEWAY_TO_IDENTITY_SIGNING_KEY=
GATEWAY_TO_CONFIGURATION_SIGNING_KEY=
GATEWAY_TO_INGESTION_SIGNING_KEY=
GATEWAY_TO_CALCULATION_SIGNING_KEY=
GATEWAY_TO_RECONCILIATION_SIGNING_KEY=
GATEWAY_TO_REPORTING_SIGNING_KEY=
GATEWAY_TO_NOTIFICATION_SIGNING_KEY=
```

Generate each configured relationship key independently:

```powershell
openssl rand -base64 32
```

`JWT_SECRET` must never be reused as an internal signing key.
`GATEWAY_TO_CALCULATION_SIGNING_KEY` must not be reused for Calculation's
outbound Reconciliation calls.

## 5. Caller-to-target signing keys

Calculation's Reconciliation API 4.18 dependency requires this separate key
when exercising `GET /api/calculations/dependencies`:

```text
IDENTITY_TO_CONFIGURATION_SIGNING_KEY=
INGESTION_TO_CONFIGURATION_SIGNING_KEY=
RECONCILIATION_TO_INGESTION_SIGNING_KEY=
RECONCILIATION_TO_CONFIGURATION_SIGNING_KEY=
CALCULATION_TO_RECONCILIATION_SIGNING_KEY=
CALCULATION_TO_CONFIGURATION_SIGNING_KEY=
REPORTING_TO_CALCULATION_SIGNING_KEY=
REPORTING_TO_RECONCILIATION_SIGNING_KEY=
REPORTING_TO_CONFIGURATION_SIGNING_KEY=
REPORTING_TO_NOTIFICATION_SIGNING_KEY=
NOTIFICATION_TO_REPORTING_SIGNING_KEY=
NOTIFICATION_TO_CONFIGURATION_SIGNING_KEY=
```

The authenticated user must have `DQ_READ`, and
`GET /api/calculations/dependencies` requires a single authorized bank scope
for Reconciliation API 4.18.

## 6. Initial identity data

Provide:

- Initial administrator username or email
- Initial administrator temporary password
- Initial administrator role
- Bank IDs or bank codes assigned to the administrator
- Bank names and country/currency metadata
- Required standard roles
- Required role-to-permission mappings
- Required user-to-bank mappings
- Password policy values
- Password-reset delivery approval

Do not provide real production passwords in chat or source files.

## 7. Service ports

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

## 8. Swagger and CORS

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

## 9. Optional runtime settings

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

## 10. Business approval details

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

## 11. Secure submission format

Send only non-secret summaries in chat:

```text
PostgreSQL host:
PostgreSQL port:
Database name:
Database access confirmed:
psql/driver available:

Eureka URL:
Eureka credentials configured:

JWT issuer:
JWT audience:
JWT secret stored in secure .env:

Gateway signing keys configured:
Caller-target signing keys configured:

Initial administrator configured:
Initial banks/roles configured:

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
