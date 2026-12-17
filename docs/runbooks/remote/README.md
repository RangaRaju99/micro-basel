# Remote development database setup and startup

This runbook covers a remote PostgreSQL database accessed from this computer.
It does not authorize production access or create a remote database account.
Obtain the database endpoint, account, TLS requirements, and schema/grant
authorization from the DBA first.

## One-time setup for a new remote development database

### 1. Ask the DBA to create and authorize the target

The DBA creates the empty database and grants the approved initializer account
permission to create the seven schemas and their objects. The application
currently uses one `DB_USERNAME`/`DB_PASSWORD` across all seven services; have
the DBA grant that account only the access it needs. Do not use the example
role-creation SQL with placeholder passwords.

### 2. Create a private remote environment file

Copy `.env.example` to `.env.remote`. This file is Git-ignored. Set
`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, and
`DB_URL=jdbc:postgresql://HOST:PORT/NAME` from the DBA. Preserve only the
approved JDBC TLS options. Keep `BASELTRACK_SECRET` valid and Base64-encoded
with at least 32 random bytes. Set an independently generated Base64
`SERVICE_SIGNING_SECRET` with at least 32 random bytes; the Gateway and all
business services must receive the same value. Never reuse the JWT secret.
Set `DEFAULT_EMPLOYEE_PASSWORD` only if approved development fixture accounts
are required. Keep normal user seeding disabled.

In PowerShell from the repository root:

```powershell
if (-not (Test-Path .env.remote)) { Copy-Item .env.example .env.remote }
```

Generate `SERVICE_SIGNING_SECRET` independently, for example with
`openssl rand -base64 32`. If `.env.remote` already exists, add the setting
without overwriting its existing credentials. If changing this secret on a
running stack, restart all services together so no instance continues using an
old signing key.

Never put credentials in the SQL script, command line, screenshots, or logs.

### 3. Confirm the connection in Eclipse SQL Scrapbook

In Eclipse, connect to the **approved remote development database** using the
DBA-provided connection profile. Run this read-only target check first:

```sql
SELECT current_database(), current_user,
       inet_server_addr(), inet_server_port();
```

Confirm the database, account, host, and port against the DBA approval. Stop
if any value differs.

### 4. Create schemas and tables once

In Eclipse SQL Scrapbook, with the confirmed connection selected, open
`database/initialize-baseltrack-remote.sql` and execute the **entire file** as
one PostgreSQL script/transaction. Do not select only part of the file. It
creates the seven schemas, tables, constraints, indexes, migrations, and
baseline reference data; it does not create employees, database roles, or
grants. It refuses to run if any BaselTrack schema already exists.

Stop on the first SQL error and roll back the failed transaction. For a
partially initialized or existing database, skip the baseline file and ask the
DBA/application owner which reviewed additive migration applies. Never rerun
the baseline to repair an existing database.

### 5. Verify the remote database

In Eclipse SQL Scrapbook, on the same connection, run the complete
`database/verify-baseltrack-remote.sql`. It is read-only. Check the schemas,
tables, indexes, constraints, and effective permissions. Run it as the actual
application account as well when verifying application grants.

### 6. Optional development employee fixture

Only for an approved isolated development database, set
`DEFAULT_EMPLOYEE_PASSWORD` in `.env.remote` and run the dry-run from
PowerShell at the repository root:

```powershell
.\scripts\remote\01-provision-development-access.ps1
```

Proceed only after a successful preflight and explicit approval:

```powershell
.\scripts\remote\01-provision-development-access.ps1 -Apply
```

Apply repeats the preflight and requires typing the exact target. It provisions
the synthetic `EMP1001`–`EMP1011` fixture and demo banks atomically, and refuses
conflicting or partial existing data. It does not reset existing employee
passwords. This is not a production provisioning workflow.

If real employees are already provisioned, skip this step. Use only their
approved credentials and permissions in Swagger.

## Normal startup using the remote database

This command runs the Java services **on this computer**, connecting them to
the remote database configured in `.env.remote`. Run it in PowerShell from the
repository root:

```powershell
.\scripts\remote\02-start-services.ps1
```

It rejects loopback database targets, starts/reuses local Eureka, then starts
the services with Gateway last. If your application is deployed on a remote
server instead, do not run this command; use the gateway URL and startup
procedure supplied by that environment's operator.

When services run on this computer, Swagger remains:

- <http://localhost:8080/swagger-ui/index.html>
- <http://localhost:8080/actuator/health>

Follow the same [Swagger authentication and OTP flow](../../api/AUTHENTICATION_AND_OTP.md).
The only difference is the employees and permissions available in the selected
database. Do not assume the synthetic fixture exists unless Step 6 completed.

## Existing remote database

Never run the baseline initializer against an existing database. Compare its
schema with the application version and apply only required, reviewed additive
migrations. The [database reference](../../../database/README.md) lists the
OTP and JPA auditing migrations and their purpose. Verify the resulting schema
and grants with the DBA before restarting services.
