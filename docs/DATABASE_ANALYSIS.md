# Database Analysis

## Existing architecture

The project expects one PostgreSQL database with seven service-owned schemas:

- `identity`
- `configuration`
- `ingestion`
- `reconciliation`
- `calculation`
- `reporting`
- `notification`

`database/init.sql` creates these schemas. Each business service sets `spring.jpa.properties.hibernate.default_schema` accordingly.

## Existing tables and entities

The only migration present in each business service creates `regulatory_records`. The entity is a generic audit-like record containing ID, resource type, operation, status, payload, created-by, and created-at. It is not sufficient for any documented business module.

| Service | Existing entity classes | Missing domain entities |
|---|---|---|
| identity | IdentityRecord, Login, Role, UserProfile, UserSession, PasswordPolicy, PasswordResetToken | User, Permission, Bank, UserBankAccess, refresh token, password history |
| configuration | ConfigurationRecord, RegulatoryRecord | CodeMaster, ModuleMaster, SystemConfiguration, ConfigurationHistory, AuditTrail |
| ingestion | IngestionRecord, RegulatoryRecord | SourceSystem, DataFeed, IngestionSchedule, DataSubmission, ScheduleRun, SubmissionError |
| reconciliation | ReconciliationRecord, RegulatoryRecord | ValidationRule, ValidationRun, ValidationResult, Issue, ReconciliationRun, Variance, Exception, Investigation, Approval |
| calculation | CalculationRecord, RegulatoryRecord | CalculationRun, CalculationResult, RWA/Capital/Liquidity/Leverage results, Snapshot, Approval |
| reporting | ReportRecord, RegulatoryRecord | ReportRequest, Template, TemplateVersion, RegulatoryReport, SupportingDocument, Workflow entities |
| notification | NotificationRecord, RegulatoryRecord | RegulatoryQuery, Assignment, Response, Clarification, Attachment, StatusHistory, Notification |

## Relationships and constraints

- No meaningful domain relationships are modeled.
- No foreign keys, unique constraints, indexes, check constraints, or optimistic locking are defined for domain data.
- `UserSession` and `PasswordResetToken` contain only an ID.
- `Login` and `Role` are placeholders.
- No cross-schema JPA relationships are present, which is appropriate, but no cross-service IDs/contracts are modeled.

## Configuration concerns

- `spring.jpa.hibernate.ddl-auto=update` can mutate a shared database and is unsafe for controlled environments.
- Database credentials have development fallbacks in source properties.
- No service-specific database roles or permissions are defined.
- No explicit SQL execution order exists beyond `database/init.sql`.
- No read-only database inspection was performed because no database credentials or approved connection were available.

## Required database work

Phase 3 must create schema-specific migrations with:

- Primary keys and foreign keys.
- Unique constraints for usernames, codes, keys, tokens, and business identifiers.
- Check constraints for status and numeric ranges.
- Indexes for common filters, foreign keys, timestamps, and status queries.
- UTC timestamps.
- `NUMERIC` fields for financial values.
- Optimistic locking where concurrent updates are possible.
- Safe seed data and explicit migration ordering.
- `validate` Hibernate mode after migrations are applied.

## Phase 3 implementation

- Seven schema-qualified SQL script groups are present.
- 62 domain tables and 44 indexes are defined in reviewed scripts.
- Domain entities and repositories now exist for all seven services.
- Cross-service references use scalar IDs only.
- Datasources use service-specific environment variables, UTC, Hikari limits, and Hibernate validation.
- Live PostgreSQL verification remains blocked by unavailable credentials and approval.

No database-changing commands were executed during this analysis.
