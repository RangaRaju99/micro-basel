# Local setup: new PostgreSQL database to Swagger

Use this runbook when PostgreSQL and the BaselTrack Java services run on this
computer. All PowerShell commands below run from the repository root in
Windows PowerShell or the VS Code PowerShell terminal. SQL files named below
are run by `psql` or the database application as specified—not pasted into a
PowerShell prompt.

## One-time setup for a new local database

### 1. Configure private local settings

Copy `.env.example` to `.env` only if `.env` does not already exist. Keep `.env`
private; Git ignores it. Set the local database host, port, name, username,
password, JDBC URL, and a valid Base64 `BASELTRACK_SECRET` with at least 32
random bytes. Also set a separately generated Base64 `SERVICE_SIGNING_SECRET`
with at least 32 random bytes; the Gateway and all business services must use
the same value. If `.env` already exists, add this setting without overwriting
your existing credentials. Keep `DEVELOPMENT_USER_SEED_ENABLED=false`. If
changing this secret on a running stack, restart all services together so they
do not use mismatched signing keys.

In PowerShell from the repository root, copy the example only when needed:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

Generate `SERVICE_SIGNING_SECRET` independently, for example with
`openssl rand -base64 32`. Never reuse `BASELTRACK_SECRET` or `JWT_SECRET`.

The current application uses one database username/password for all seven
database-backed services. A local `postgres` superuser is convenient but is
highly privileged; never use it in a shared or production environment. For a
least-privilege app role, have the local database owner create the role and
grant the required schema access before application startup.

### 2. Create the PostgreSQL database

**Run in PowerShell**, from the repository root. This command connects to the
local PostgreSQL maintenance database as the local administrator; it prompts
for the password rather than putting it in the command:

```powershell
psql -U postgres -d postgres -W -c "CREATE DATABASE baseltrack;"
```

If `psql` is not on `PATH`, use its installed full path, for example:

```powershell
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -d postgres -W -c "CREATE DATABASE baseltrack;"
```

Run this only if the database does not already exist. `CREATE DATABASE` is not
part of the schema initializer and must be run while connected to a different
database (here, `postgres`).

### 3. Create schemas, tables, indexes, and baseline reference data

First confirm `.env` targets `localhost:5432/baseltrack`. Then **run in
PowerShell**:

```powershell
.\scripts\local\01-initialize-database.ps1 -Approved
```

This calls `psql` with `database/initialize-baseltrack.sql`. It creates the
seven service schemas, tables, constraints, indexes, migrations, and baseline
reference data in one transaction. It creates no employee accounts, database
roles, or grants. It refuses to run without `-Approved` and stops if any
BaselTrack schema already exists. If it reports an existing schema, do not
rerun or drop it; use an approved additive migration instead.

If using a separate runtime role, have the database owner create the
`baseltrack_app` role securely and set its password without putting it in a
command or SQL file. Then run this **in PowerShell** as the database owner:

```powershell
psql -U postgres -d baseltrack -W -f .\database\04-grant-local-shared-account.sql
```

The role must already exist. Update `.env` to the runtime account afterward.
If your local administrator is not named `postgres`, substitute that account
in the `psql` commands. Do not execute role SQL containing placeholder
passwords.

### 4. Verify the database

**Run in PowerShell:**

```powershell
.\scripts\local\02-verify-database.ps1
```

This is read-only. You can also run the read-only SQL checks under
`database/verification/` from a PostgreSQL query tool connected to
`baseltrack`.

### 5. Provision optional development employees

The baseline does not create employees. On an isolated local development
database only, configure `DEFAULT_EMPLOYEE_PASSWORD` in `.env`, then run this
**PowerShell dry-run**:

```powershell
.\scripts\local\03-provision-development-access.ps1
```

If preflight succeeds and you intend to create the approved synthetic fixture,
run:

```powershell
.\scripts\local\03-provision-development-access.ps1 -Apply
```

It repeats preflight and asks you to type the exact database target. It creates
the fixture users, banks, roles, and mappings atomically; it does not reset
passwords or overwrite conflicting records. The fixture uses `EMP1001` through
`EMP1011`; the password is the private value configured as
`DEFAULT_EMPLOYEE_PASSWORD`. Do not use this fixture in production.

If users already exist, skip this step. Do not enable the general development
seeder just to get Swagger credentials.

## Normal startup after setup

**Run in PowerShell each time you want to start/reuse the local application
stack:**

```powershell
.\scripts\local\04-start-services.ps1
```

The script reuses a healthy Eureka instance, starts/verifies the business
services in order, and starts Gateway last. It does not initialize PostgreSQL
or create users.

Open these in a browser on the same computer:

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- Eureka: <http://localhost:8761/>
- Gateway health: <http://localhost:8080/actuator/health>

Then follow the shared [Swagger authentication and OTP flow](../../api/AUTHENTICATION_AND_OTP.md).

## Existing local database

This repository's current local database was previously initialized. Do not
run the two database creation/initialization steps above for it. Verify only
when needed, then use the normal startup command. For later table changes,
apply only the specifically reviewed migration once.
