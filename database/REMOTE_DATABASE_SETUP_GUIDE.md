# BaselTrack Remote Database Setup Guide

This runbook prepares a remote development database from a company laptop that has Eclipse SQL Scrapbook, Java 21, and Maven, but does not have PostgreSQL or `psql` installed.

Do not run the bootstrap against a production database. Do not place passwords in SQL files, command-line arguments, logs, or source control. The repository's existing local-only bootstrap remains unchanged.

## What was checked

- The remote schema file is consolidated from all 25 SQL includes in the current `database/initialize-baseltrack.sql` entrypoint, preserving their order and excluding `psql` directives; it also contains the seven JPA auditing migration bodies.
- A static comparison found DDL for all 85 current Java entity tables.
- The current initializer includes the seven additive JPA auditing migrations; existing unknown audit metadata remains `NULL`.
- Reporting workflow tables, current workflow columns, and their indexes are already present in the current Reporting table/index SQL. The proposal migration is not replayed because the current baseline contains its resulting structure; the five stage permissions are included through the current Identity reference-data SQL.
- The database README contains an older historical count of 80 tables. The current entity/table comparison uses 85.
- Employee provisioning uses a new JDBC-only bootstrap. The existing local seeder and local-only script are not changed or invoked.

## Files prepared

| File | Purpose | Run it? |
|---|---|---|
| [`initialize-baseltrack-remote.sql`](./initialize-baseltrack-remote.sql) | Consolidated schemas, tables, current migrations, JPA auditing columns, indexes, and mandatory reference data in one PostgreSQL transaction. | Run once in Eclipse against the intended development database. |
| [`verify-baseltrack-remote.sql`](./verify-baseltrack-remote.sql) | Read-only inventory and checks for schemas, tables, columns, indexes, constraints, grants, application permissions, demo employees/banks, and mappings. | Run in Eclipse after initialization and after authorized provisioning. |
| [`initialize-development-access-remote.sql`](./initialize-development-access-remote.sql) | Fail-closed notice: direct SQL account provisioning is disabled because SQL Scrapbook must not handle cleartext passwords or supplied hashes. | **Do not run.** Use the JDBC command below. |
| [`initialize-development-access-remote.ps1`](../scripts/initialize-development-access-remote.ps1) | Loads the private runtime environment and runs the separate Identity JDBC bootstrap in dry-run or explicit apply mode. | Run in PowerShell from the project root. |
| [`RemoteDevelopmentAccessBootstrap.java`](../identity-service/src/main/java/com/baseltrack/config/RemoteDevelopmentAccessBootstrap.java) | Validates the target and fixture, uses JDBC and the existing BCrypt encoder, and commits or rolls back atomically. | Invoked by the PowerShell script; do not run manually. |

PostgreSQL role creation and grants remain separate from schema initialization. The files [`02-create-database-roles.sql`](./02-create-database-roles.sql), [`03-grant-schema-permissions.sql`](./03-grant-schema-permissions.sql), and [`04-grant-local-shared-account.sql`](./04-grant-local-shared-account.sql) are not included in the remote initializer. The first contains placeholder passwords, the third is local shared-account setup, and the current application uses one `DB_USERNAME`/`DB_PASSWORD` across all seven database-backed services. Ensure the accounts used by Eclipse and the application already have the required privileges; ask the DBA only if a required grant is missing.

## Before starting

1. Use the remote development database and account that you are authorized to administer. Confirm the hostname, port, database name, and required grants.
2. Confirm VPN/network access and any required JDBC TLS/CA settings with the DBA. Do not guess SSL options.
3. Configure the private `.env` when authorized. The remote JDBC command reads the environment through the existing `load-env.ps1`; it does not edit `.env`.
   - Set `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, and `DB_PASSWORD` to the five values supplied by the DBA.
   - `DB_URL` is optional for this command. The runner builds the URL authority and database path from those five values; if an existing PostgreSQL `DB_URL` is present, its query options (for example TLS settings) are preserved. The private file is not changed.
   - Keep `DEVELOPMENT_USER_SEED_ENABLED=false`; the remote bootstrap does not enable the existing local seeder.
   - Set `DEFAULT_EMPLOYEE_PASSWORD` privately to a value that satisfies the password policy seeded in the database. Do not put it in a command or SQL file.
   - Keep the existing required BaselTrack runtime secret configured so `load-env.ps1` can prepare the Identity process environment.
4. Ensure Java 21 and Maven are available on the laptop. The packaged Identity service already contains the PostgreSQL JDBC driver; a local PostgreSQL server and `psql` are not required.

The development fixture is read from [`docs/proposals/development-access-proposal.json`](../docs/proposals/development-access-proposal.json). The remote runner verifies its pinned SHA-256 and uses its employee, bank, and role-permission fixture. It does not treat the proposal's historical local-only approval metadata as a remote authorization requirement or target restriction. The proposal contains synthetic `.invalid` emails. Its currency metadata is not persisted because the current Bank entity and table have no currency column.

## Step 1: Initialize schemas in Eclipse SQL Scrapbook

1. Connect Eclipse to the intended **empty development database**.
2. Before executing anything, check the active connection's hostname and database name against the DBA-provided target.
3. Open and execute the complete [`initialize-baseltrack-remote.sql`](./initialize-baseltrack-remote.sql) as one script. Do not execute only a selection of statements.
4. Stop at the first displayed SQL error. The file wraps all DDL and reference-data changes in `BEGIN`/`COMMIT`. PostgreSQL marks the transaction aborted after a statement error, so a later `COMMIT` cannot commit a partial initialization. Roll back the failed transaction in Eclipse before investigating or retrying.
5. Do not run PostgreSQL role/grant scripts as the application account. Have the DBA apply the required account setup separately when needed.

The consolidated file includes the Reporting workflow tables and their current columns, including workflow assignment history, workflow queries and history, report/workflow version fields, approval actor/outcome/trace fields, and the current workflow indexes. It does not include proposal-only files or `psql` `\set`, `\echo`, or `\ir` commands.

## Step 2: Verify the schema in Eclipse

Run [`verify-baseltrack-remote.sql`](./verify-baseltrack-remote.sql) against the same connection. It begins a read-only transaction and does not select password hashes. It checks the expected 85 tables, per-table column counts, critical business columns, all JPA audit columns, 69 expected indexes, required primary/unique/foreign-key constraints, and demo provisioning mappings. It also prints full column, index, and constraint definitions for inspection.

- The database identity and seven expected schemas.
- Expected table presence and per-schema counts. These checks use PostgreSQL catalogs so objects remain visible even if the connected role lacks application grants.
- The full current column inventory and explicit checks for expected per-table column counts, critical authentication/calculation/reconciliation/Reporting workflow columns, and auditing columns.
- Presence and owning table for each expected index; the actual index definitions are included in the output.
- Required primary keys, fixture-critical unique constraints, and all 57 expected foreign-key relationships.
- Exact active permission sets for the ten fixture roles, plus all active catalog permissions for Super Admin.
- PostgreSQL grants visible to the connected database role, plus effective schema, table, and sequence privileges calculated with PostgreSQL `has_*_privilege` functions.
- Active application permission records and role-permission mappings.
- Expected employee identities, roles, demo banks, and employee bank access. Missing development accounts are expected until Step 3 has completed.

For object and fixture verification, connect with a read-capable database account. To evaluate the application's effective grants, connect to the database as the same role configured in `DB_USERNAME` and run the effective-privilege queries in the SQL file; their result is for `current_user`, including inherited grants. The employee and permission data queries also require `SELECT`, so use another account with that access if the application role has not yet been granted read access. The SQL file does not create missing objects or grant privileges.

The verifier prints actual column types, complete index definitions, and constraint definitions, but its SQL pass/fail checks do not compare every column type, every index key/order/predicate, or every constraint action/check expression to an expected definition. The Identity bootstrap's Hibernate `ddl-auto=validate` checks mapped entity columns and types before provisioning; use the printed PostgreSQL definitions and the initializer for full index and constraint comparison. Effective privilege functions report the actual inherited/effective booleans for `current_user`; compare those results with the grant configuration for that application role.

For an already-initialized database, apply [`identity/07-user-access-codes.sql`](./identity/07-user-access-codes.sql) once before deploying the OTP-enabled Identity Service. It is an additive transaction: it creates the OTP and hashed rate-limit tables and indexes and adds the dedicated `USER_ACCESS_CODE_MANAGE` permission for existing `ADMIN` and `Super Admin` roles. Do not rerun the full schema initializer against an established database just for this change. Ensure the actual Identity runtime role has `SELECT`, `INSERT`, `UPDATE`, and `DELETE` on the two new tables plus sequence usage on the OTP table; [`03-grant-schema-permissions.sql`](./03-grant-schema-permissions.sql) shows the role-specific grant pattern.

For an already-initialized database, apply each service's JPA auditing migration once before deploying that service: [`identity/08-jpa-auditing.sql`](./identity/08-jpa-auditing.sql), [`configuration/04-jpa-auditing.sql`](./configuration/04-jpa-auditing.sql), [`ingestion/03-jpa-auditing.sql`](./ingestion/03-jpa-auditing.sql), [`calculation/05-jpa-auditing.sql`](./calculation/05-jpa-auditing.sql), [`reconciliation/05-jpa-auditing.sql`](./reconciliation/05-jpa-auditing.sql), [`reporting/03-jpa-auditing.sql`](./reporting/03-jpa-auditing.sql), and [`notification/03-jpa-auditing.sql`](./notification/03-jpa-auditing.sql). The scripts only add missing nullable audit columns; they do not assign historical actors or alter existing values. A fresh database receives the same columns through the consolidated initializer.

## Step 3: Run the remote employee bootstrap in dry-run mode

From the repository root in PowerShell, run this first. Dry-run is the default and performs a read-only JDBC preflight against the target derived from the five database values in `.env`:

```powershell
.\scripts\initialize-development-access-remote.ps1 -EnvFile .env
```

Local loopback targets such as `localhost` are blocked by default. If this `.env` intentionally targets a local development database, explicitly opt in for the dry-run:

```powershell
.\scripts\initialize-development-access-remote.ps1 -EnvFile .env -AllowLocalTarget
```

The runner validates `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, and `DB_PASSWORD`; it constructs `DB_URL` from those values while preserving query options from an existing PostgreSQL URL. It displays the selected host/port/database and performs a read-only JDBC preflight, including verification of the actual connected database, password policy, permissions, proposal shape, existing bank/role conflicts, and all eleven employee IDs. The proposal fingerprint is checked internally by both PowerShell and Java; no hash needs to be copied into a command. The Java bootstrap also rejects loopback and local-interface database hosts. No rows are inserted in dry-run mode.

If preflight reports a conflict or missing permission/schema object, stop and resolve it with the DBA or application owner. Do not edit or delete existing data to force the bootstrap through.

## Step 4: Apply after a successful dry-run

When the dry-run reports that the fixture can be provisioned, run the apply command. It automatically repeats the dry-run, displays the target derived from `.env`, and asks you to type the exact `host:port/database` target before writing:

```powershell
.\scripts\initialize-development-access-remote.ps1 -EnvFile .env -Apply
```

For an intentionally local loopback database, include the explicit local-target opt-in as well:

```powershell
.\scripts\initialize-development-access-remote.ps1 -EnvFile .env -AllowLocalTarget -Apply
```

The target confirmation must exactly match the displayed `DB_HOST:DB_PORT/DB_NAME`. The local-target switch only permits loopback endpoints such as `localhost` and `127.0.0.1`; wildcard addresses remain refused. No company approval reference or proposal approval status is requested; the explicit `-Apply` switch and exact target confirmation are the operator safeguards. The employee password comes from `DEFAULT_EMPLOYEE_PASSWORD` in the private environment; it is never passed as a command-line argument. The JDBC bootstrap validates it with the stored Identity password policy and hashes it with the existing BCrypt `PasswordEncoder` (strength 12). It uses parameterized JDBC statements, writes users, banks, roles, permission mappings, user-role links, and bank-access links in one transaction, verifies the result before commit, and rolls back on any failure.

The operation preserves existing data:

- A complete matching fixture is treated as an already-completed no-op; passwords are never reset.
- A partial employee set, conflicting email/username, bank, role, permission mapping, or access mapping fails closed before writes.
- Exact existing banks and roles are reused; conflicting rows are never overwritten.
- Unique constraints provide a final duplicate safeguard if another writer races the bootstrap.

This is for an isolated development database only. The existing local seeder remains restricted to the `local` profile; the new bootstrap uses a distinct `remote-development-bootstrap` profile and requires its own apply switch and exact interactive target confirmation. A PostgreSQL transaction-scoped advisory lock serializes concurrent runs of this bootstrap; database unique constraints remain the final duplicate safeguard.

The PowerShell command builds the Identity JAR with `mvn -pl identity-service -am -DskipTests package` only when the artifact is missing or stale, then runs one non-web Identity Spring Boot context with Eureka, mail, outbox delivery, and the existing local seeder disabled. The dedicated profile closes the context and exits the JVM after a successful dry-run or apply; startup failures also exit nonzero. It does not start the full BaselTrack microservice stack or a web server. The Identity context still initializes and validates its Spring/JPA configuration; the scheduled outbox dispatcher returns immediately while disabled. If a stale Identity JAR is already in use by a Java process, the script refuses to rebuild it rather than risk a Windows file lock. Run provisioning before starting Identity. It does not install or invoke `psql`, start a PostgreSQL server, or change `.env`.

## Step 5: Verify the development fixture

After apply completes, run [`verify-baseltrack-remote.sql`](./verify-baseltrack-remote.sql) again in Eclipse. Confirm:

- All eleven expected employee IDs are active and each has its expected role.
- Both demo banks match the fixture and are active.
- Each employee has only the fixture's intended active bank scope.
- Each fixture role has the expected active permission mapping.
- No unexpected missing schemas, tables, critical columns, indexes, or constraints are reported.

If the JDBC process exits with an error, the transaction is rolled back. Review its sanitized output and rerun dry-run before considering another apply.

## Step 6: Start BaselTrack for Swagger

From the project root in PowerShell, start the local Eureka registry and then the business services:

```powershell
.\scripts\start-eureka.ps1 -EnvFile .env
.\scripts\start-business-services.ps1 -EnvFile .env
```

These are normal application startup commands and do not initialize schemas or seed employees. Check readiness:

- Eureka: `http://localhost:8761/actuator/health/readiness`
- Identity: `http://localhost:8081/actuator/health/readiness`
- API Gateway: `http://localhost:8080/actuator/health/readiness`

Open `http://localhost:8080/swagger-ui/index.html`, select `identity-service`, and call `POST /api/auth/login` with the required `X-Correlation-Id` header and a provisioned employee ID/password. Treat returned tokens as secrets.

## Once-only versus daily actions

**Once per new remote development database:** create/configure the database account and grants as required; run the remote schema SQL in Eclipse; verify it; run employee bootstrap dry-run; run the confirmed JDBC apply; verify again.

**For an existing database:** apply the Identity OTP migration if it has not already been applied, then apply the corresponding JPA auditing migration for each service before deploying the audited code; verify the schema afterward.

**Daily:** start Eureka, start business services, check readiness, and use Swagger as needed. Do not rerun schema initialization or employee provisioning during daily startup.
