# Flyway migration ownership and lifecycle

Each persistence microservice owns migrations in:

- `identity-service/src/main/resources/db/migration`
- `configuration-service/src/main/resources/db/migration`
- `ingestion-service/src/main/resources/db/migration`
- `calculation-service/src/main/resources/db/migration`
- `reconciliation-service/src/main/resources/db/migration`
- `reporting-service/src/main/resources/db/migration`
- `notification-service/src/main/resources/db/migration`

Migration ownership follows the module ownership matrix in
[TEAM_OWNERSHIP.md](../project/TEAM_OWNERSHIP.md).

## Rules

- Never edit an applied migration.
- Add a new numbered migration for each deployed schema change.
- Back up the database before applying an existing-schema baseline or
  destructive migration.
- Flyway records applied versions in each service-owned `flyway_schema_history`.
- Service startup uses `validate` in Stage and controlled migrations; it does
  not recreate existing application data.
- Review duplicate-data checks and backfills in migrations that alter existing
  records. Fail closed rather than silently changing ambiguous data.
