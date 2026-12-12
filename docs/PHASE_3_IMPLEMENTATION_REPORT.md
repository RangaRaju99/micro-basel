# Phase 3 Implementation Report

## Database architecture

| Requirement | Expected | Actual | Status |
|---|---:|---:|---|
| PostgreSQL servers | 1 | 1 existing database design | Preserved |
| Application databases | 1 | 1 | Complete |
| Business schemas | 7 | 7 | Defined |
| Infrastructure schemas | 0 | 0 | Complete |
| Cross-schema repository access | 0 | 0 | Complete |
| Cross-service JPA relationships | 0 | 0 | Complete |
| SQL scripts | Complete | 26 reviewed scripts | Complete |
| Database credentials | Environment-based | Service-specific env placeholders | Complete |
| Destructive execution | None | None | Complete |

## Service persistence summary

| Service | Entities | Repositories | Tables defined | Indexes defined | Status |
|---|---:|---:|---:|---:|---|
| identity-service | 16 | 15 | 13 | 7 | Implemented; database unverified |
| configuration-service | 7 | 7 | 5 | 6 | Implemented; database unverified |
| ingestion-service | 8 | 8 | 6 | 6 | Implemented; database unverified |
| reconciliation-service | 16 | 16 | 14 | 8 | Implemented; database unverified |
| calculation-service | 11 | 11 | 9 | 5 | Implemented; database unverified |
| reporting-service | 11 | 11 | 9 | 6 | Implemented; database unverified |
| notification-service | 9 | 8 | 7 | 6 | Implemented; database unverified |

Entity/repository counts include existing generic records and repositories.

## Files and changes

- Added schema creation, role, and permission scripts.
- Added table, index, and initial-data scripts for all seven schemas.
- Added read-only verification scripts.
- Added 61 domain entity files and 60 domain repository interfaces.
- Replaced placeholder Identity entities for sessions, reset tokens, password policy, users, roles,
  profiles, and related persistence.
- Changed all business datasources to schema-qualified URLs, UTC Hibernate timezone,
  `validate`, `spring.sql.init.mode=never`, and Hikari limits.
- Added service-specific database environment placeholders.
- Added seven entity-level unit tests.

## Regression

| Metric | Phase 2 baseline | Phase 3 actual |
|---|---:|---:|
| Tests passed | 2,230 | 2,244 |
| Test failures | 0 | 0 |
| Test errors | 0 | 0 |
| Line coverage | 16.26% | 16.00% |
| Branch coverage | 15.53% | 15.53% |
| Maven compilation | Passed | Passed |
| Maven verification | Passed | Passed |

## Blockers and limitations

- No approved PostgreSQL credentials or connection were available.
- No live schema, table, constraint, index, permission, or query execution was verified.
- SQL scripts are implementation artifacts only and require administrator approval before execution.
- No Docker or Podman was used.
- No database-changing command was executed.
- Existing remote database discrepancies cannot be inspected without approved read-only access.
- Approved Basel calculation formulas remain outside this phase.
