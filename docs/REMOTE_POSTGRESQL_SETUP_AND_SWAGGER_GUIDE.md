# BaselTrack Remote PostgreSQL Setup and Swagger Guide

This guide documents the existing repository workflow for preparing a company-hosted PostgreSQL database, starting BaselTrack locally against it, and reaching the login endpoint through Swagger.

For the simplified Eclipse/JDBC remote initialization and provisioning sequence, use the newer [`database/REMOTE_DATABASE_SETUP_GUIDE.md`](../database/REMOTE_DATABASE_SETUP_GUIDE.md). That guide supersedes the older remote-provisioning instructions in this document. The currently pinned employee proposal is local-only, so remote apply remains blocked until a separately approved target-specific proposal is reviewed.

## Important limitations

- The main SQL entrypoint is a `psql` script, not a plain SQL file that can be run verbatim in Eclipse SQL Scrapbook.
- The checked-in PowerShell database initializer and development-account bootstrap are restricted to a local database. Do not use them against a company database.
- The application does not create or migrate database objects at startup. Database-backed services use Hibernate `ddl-auto=validate`.
- The existing employee/bank bootstrap remains local-only. A separate remote JDBC workflow is documented in [`database/REMOTE_DATABASE_SETUP_GUIDE.md`](../database/REMOTE_DATABASE_SETUP_GUIDE.md); its current proposal intentionally blocks remote apply because it is local-only.
- The private `.env` inspected for this guide is local-targeted. Its secret values are intentionally not included here.

## 1. What the SQL files do

The main entrypoint is [`database/initialize-baseltrack.sql`](../database/initialize-baseltrack.sql). It creates schemas, tables, indexes, applies the migrations listed below, inserts reference data, and commits. It does **not** create the PostgreSQL database, PostgreSQL login roles, or database grants.

### Schema and table definitions

[`database/01-create-schemas.sql`](../database/01-create-schemas.sql) creates the seven application schemas. The table files create each service's tables and base constraints, including primary keys, foreign keys, and uniqueness constraints:

1. [`database/identity/01-create-tables.sql`](../database/identity/01-create-tables.sql)
2. [`database/configuration/01-create-tables.sql`](../database/configuration/01-create-tables.sql)
3. [`database/ingestion/01-create-tables.sql`](../database/ingestion/01-create-tables.sql)
4. [`database/reconciliation/01-create-tables.sql`](../database/reconciliation/01-create-tables.sql)
5. [`database/calculation/01-create-tables.sql`](../database/calculation/01-create-tables.sql)
6. [`database/reporting/01-create-tables.sql`](../database/reporting/01-create-tables.sql)
7. [`database/notification/01-create-tables.sql`](../database/notification/01-create-tables.sql)

Each service's `02-create-indexes.sql` file creates its base indexes. Some migrations also create indexes or change constraints.

### Migrations included by the entrypoint

The main entrypoint applies these migration files after creating the tables:

- [`database/identity/04-authentication-migration.sql`](../database/identity/04-authentication-migration.sql)
- [`database/identity/04-audit-outbox-delivery.sql`](../database/identity/04-audit-outbox-delivery.sql)
- [`database/calculation/03-calculation-batches.sql`](../database/calculation/03-calculation-batches.sql)
- [`database/calculation/04-calculation-history-audit-columns.sql`](../database/calculation/04-calculation-history-audit-columns.sql)
- [`database/reconciliation/03-approval-case-uniqueness.sql`](../database/reconciliation/03-approval-case-uniqueness.sql)
- [`database/reconciliation/04-investigation-optimistic-locking.sql`](../database/reconciliation/04-investigation-optimistic-locking.sql)

### Reference data and application RBAC

The entrypoint inserts Identity and Configuration reference data through:

- [`database/identity/03-initial-data.sql`](../database/identity/03-initial-data.sql) — base application roles, password policy, and permission codes.
- [`database/configuration/03-initial-data.sql`](../database/configuration/03-initial-data.sql) — Configuration module reference records.
- [`database/identity/05-narrow-rbac-permissions.sql`](../database/identity/05-narrow-rbac-permissions.sql)
- [`database/identity/06-report-stage-permissions.sql`](../database/identity/06-report-stage-permissions.sql)

These are application-level roles and permission records. They are distinct from PostgreSQL login roles and grants. The SQL initializer does not create employee records, banks, employee-to-role mappings, bank access, or all role-permission assignments.

### PostgreSQL roles and grants are separate

The following files are not included by the main initializer:

- [`database/02-create-database-roles.sql`](../database/02-create-database-roles.sql) — creates seven PostgreSQL service roles. Its password values are placeholders; a DBA must use the company-approved secret process rather than applying those placeholders.
- [`database/03-grant-schema-permissions.sql`](../database/03-grant-schema-permissions.sql) — grants schema, table, and sequence privileges to those roles. It refers to a database named `baseltrack`.
- [`database/04-grant-local-shared-account.sql`](../database/04-grant-local-shared-account.sql) — grants privileges to an already-created `baseltrack_app` role; it is documented as a local shared-account setup, not as the production security recommendation.

The current service configurations all use the same `DB_USERNAME` and `DB_PASSWORD` for their database connections. The service-specific PostgreSQL roles in the SQL files are not wired to separate credentials in the current `application.properties` configuration. Ask the company DBA which account model and grants are approved. If the company requires a separate database identity per service, that requirement is not currently supported by the checked-in configuration.

The files under [`database/proposals`](../database/proposals) are not part of the main initializer. Treat proposal files as proposals, not as required initialization scripts.

## 2. Exact schema initialization order

First, the company DBA must create an empty target database and provide an approved database owner/account. The repository SQL does not create the database itself.

The main entrypoint runs its included files in this order:

1. `database/01-create-schemas.sql`
2. The seven `01-create-tables.sql` files, in service order: Identity, Configuration, Ingestion, Reconciliation, Calculation, Reporting, Notification.
3. The six migration files listed above.
4. The seven `02-create-indexes.sql` files, in the same service order.
5. Identity initial data, Configuration initial data, narrow RBAC permissions, and report-stage permissions.
6. Commit.

When using the parent script, do not separately rerun its included files. When applying the child files manually, follow the order above, stop on the first error, and have the DBA review any partial application before retrying.

## 3. Running SQL from Eclipse SQL Scrapbook

You cannot run [`database/initialize-baseltrack.sql`](../database/initialize-baseltrack.sql) verbatim in SQL Scrapbook. It contains `psql` meta-commands such as `\set`, `\echo`, and `\ir`, which are not PostgreSQL SQL.

The included child files do not contain those `psql` meta-commands. They may be run individually through a PostgreSQL connection only if the Scrapbook supports the SQL constructs used by the files, including multi-statement scripts and `DO $$ ... $$` blocks, and can manage failures and transactions safely. Do not continue after an error or assume the database is fully initialized after a partial run.

If the Scrapbook cannot safely execute the complete ordered sequence, ask an authorized DBA or approved migration runner to apply the main entrypoint. For a DBA with `psql`, from the repository root the command form is:

```powershell
psql.exe -X --no-psqlrc -v ON_ERROR_STOP=1 -h <DB_HOST> -p <DB_PORT> -U <DB_OWNER> -d <DB_NAME> -f .\database\initialize-baseltrack.sql
```

The password is not included in the command; use the company's approved credential prompt or secret mechanism.

## 4. What runs automatically versus manually

### Manual database work

- Create the remote database and approved PostgreSQL account(s).
- Apply the schema, table, migration, index, and reference-data SQL.
- Apply PostgreSQL grants separately.
- Provision approved employees, banks, application roles, permissions, and access mappings through an authorized process.
- Update the private `.env` with the remote connection settings.

### Application startup

The seven database-backed services use `spring.jpa.hibernate.ddl-auto=validate`. They validate existing database mappings; they do not create or update the database schema. Startup does not create employee accounts or run the SQL initializer.

The `load-env.ps1` helper is used by the startup scripts to load the private environment and prepare the service environment. It does not initialize PostgreSQL.

## 5. PowerShell scripts after database initialization

Run application commands in PowerShell from the repository root. Do not run them from an individual service directory.

### Optional read-only readiness check

[`scripts/check-db-readiness.ps1`](../scripts/check-db-readiness.ps1) checks database readiness without intending to modify application data, but it requires `psql`. If `psql` is unavailable, use the verification SQL files in Eclipse or ask the DBA to perform the check.

The repository includes these read-only checks:

- [`database/verification/verify-schemas.sql`](../database/verification/verify-schemas.sql)
- [`database/verification/verify-tables.sql`](../database/verification/verify-tables.sql)
- [`database/verification/verify-indexes.sql`](../database/verification/verify-indexes.sql)
- [`database/verification/verify-constraints.sql`](../database/verification/verify-constraints.sql)
- [`database/verification/verify-permissions.sql`](../database/verification/verify-permissions.sql)

### Start the local application against the remote database

After the DBA has initialized the database and the private `.env` is configured, run these from the repository root:

```powershell
.\scripts\start-eureka.ps1 -EnvFile .env
.\scripts\start-business-services.ps1 -EnvFile .env
```

The first command starts the local Eureka service registry. The second starts Identity, Configuration, Ingestion, Reconciliation, Calculation, Reporting, Notification, and then the API Gateway, with health and registration checks. The services connect to PostgreSQL over JDBC; these application-start commands do not require the `psql` executable.

### Scripts not suitable for remote initialization or provisioning

- [`scripts/initialize-baseltrack.ps1`](../scripts/initialize-baseltrack.ps1) requires `psql` and rejects targets other than `localhost:5432/baseltrack`. The `-Approved` switch does not remove that restriction.
- [`scripts/initialize-development-access.ps1`](../scripts/initialize-development-access.ps1) requires `psql`, performs a local-only preflight, and rejects a non-local target. Do not use it against a company database.

## 6. `.env` settings for a company database

The database settings to update in the private `.env` are:

```dotenv
DB_HOST=<company database host>
DB_PORT=<company database port>
DB_NAME=<company database name>
DB_URL=jdbc:postgresql://<company database host>:<company database port>/<company database name>
DB_USERNAME=<company-approved application account>
DB_PASSWORD=<company-provided secret>
```

`DB_URL` must match `DB_HOST`, `DB_PORT`, and `DB_NAME`. If the company requires TLS, a CA certificate, or additional JDBC URL options, obtain the exact settings from the company DBA; do not guess them.

At the time this guide was prepared, the private `.env` was local-targeted. Its credentials and secret values are deliberately not reproduced here. The tracked [`.env.example`](../.env.example) contains placeholders; [`.gitignore`](../.gitignore) excludes `.env`. Keep the actual `.env` and all credentials out of Git and chat.

Before switching, obtain from the company DBA/IT team:

- Database hostname, port, and database name.
- VPN, network allowlist, firewall, and TLS requirements.
- The approved application account and its required privileges for all seven schemas.
- Confirmation that the target database is empty or otherwise approved for this initialization.
- The company-approved method for creating employee identities and bank access.

## 7. Employees, banks, roles, and permissions

The local development bootstrap consists of [`DevelopmentEmployeeSeeder.java`](../identity-service/src/main/java/com/baseltrack/config/DevelopmentEmployeeSeeder.java) and [`scripts/initialize-development-access.ps1`](../scripts/initialize-development-access.ps1). The Java seeder is restricted to the `local` profile; the PowerShell wrapper requires `psql` and enforces a local database target. It uses an approved development proposal and a configured default password to create development employees, banks, role assignments, permissions, and bank-access mappings.

This bootstrap is **not** the remote-company provisioning workflow. Do not point it at the company database or bypass its local-only guard. For the separate remote JDBC workflow and its target-specific proposal restriction, follow [`database/REMOTE_DATABASE_SETUP_GUIDE.md`](../database/REMOTE_DATABASE_SETUP_GUIDE.md). Use only a company-approved password process.

Until approved employee records and their required mappings exist in the remote Identity schema, a successful login cannot be assumed.

## 8. End-to-end sequence from an empty remote database to Swagger

1. **Get company approval and connection details.** Obtain the remote host, port, database name, TLS/network requirements, and approved database account/grants.
2. **Create the database.** The company DBA creates the empty PostgreSQL database; the repository initializer does not do this.
3. **Initialize the schemas.** The DBA or approved migration runner applies [`database/initialize-baseltrack.sql`](../database/initialize-baseltrack.sql), or an authorized operator applies its child files in the exact order documented above.
4. **Apply PostgreSQL roles and grants.** Have the DBA apply the approved role/grant approach separately. The existing per-service role scripts and shared-account grant script have limitations described above.
5. **Verify the database.** Run the read-only verification SQL in Eclipse, or use `check-db-readiness.ps1 -ReadOnly` on a machine with `psql`.
6. **Provision approved application users.** Follow [`database/REMOTE_DATABASE_SETUP_GUIDE.md`](../database/REMOTE_DATABASE_SETUP_GUIDE.md) for the remote JDBC preflight and provisioning restrictions. The local-only bootstrap described above must not be used against the company database.
7. **Configure `.env`.** Set the remote DB host/port/name/JDBC URL and approved credentials in the private, ignored `.env`. Keep all secrets private.
8. **Start the local registry and services.** From the repository root in PowerShell:

   ```powershell
   .\scripts\start-eureka.ps1 -EnvFile .env
   .\scripts\start-business-services.ps1 -EnvFile .env
   ```

9. **Check readiness.** The default readiness URLs are:

   - Eureka: `http://localhost:8761/actuator/health/readiness`
   - API Gateway: `http://localhost:8080/actuator/health/readiness`
   - Identity: `http://localhost:8081/actuator/health/readiness`

   Confirm the services are healthy and registered before proceeding.
10. **Log in through Swagger.** Open [`http://localhost:8080/swagger-ui/index.html`](http://localhost:8080/swagger-ui/index.html), select `identity-service`, and call `POST /api/auth/login`. The Gateway routes this endpoint to Identity. Include the required `X-Correlation-Id` header and use an approved, provisioned employee:

    ```json
    {
      "username": "<approved employee ID>",
      "password": "<company-approved password>"
    }
    ```

    Treat any returned access or refresh token as a secret. Do not paste it into logs, tickets, or chat.

The login controller is [`AuthController.java`](../identity-service/src/main/java/com/baseltrack/controller/AuthController.java), and Gateway routes and Swagger document aggregation are configured in [`api-gateway/application.properties`](../api-gateway/src/main/resources/application.properties).

## 9. One-time tasks versus daily startup

### One-time for a new remote database

- Create the database and approved PostgreSQL account(s).
- Apply schemas, tables, migrations, indexes, and reference data.
- Apply PostgreSQL grants under company policy.
- Provision authorized employee, bank, application-role, permission, and access-scope data.
- Configure and privately store the remote `.env`.

### Daily startup

From the repository root, start Eureka and then the business services using the two PowerShell commands above. Check readiness and service registration. Do not rerun the schema initializer or development employee bootstrap as part of daily startup.

## 10. Expected outcome and current blocker

The application can connect to a remote PostgreSQL database from the local machine if network access, TLS, credentials, grants, schema, and employee provisioning are all correct. The checked-in startup scripts do not need `psql`; the database initialization and readiness scripts do.

The main unresolved step for a company environment is **approved remote provisioning of real employees, roles, permissions, banks, and bank access**. The repository’s current employee bootstrap is local-only, so arrange an approved company DBA/Identity process before expecting Swagger login to succeed.
