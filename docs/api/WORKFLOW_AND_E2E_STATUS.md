# BaselTrack workflow and end-to-end status

This guide describes what the current code actually does. A successful HTTP
response is not proof that regulated data was validated, calculated, approved,
or submitted. Read a response's domain status (`BLOCKED`, `UNVERIFIED`, or
`eligible=false`) before treating an operation as complete.

## Prerequisites and entry point

1. Configure PostgreSQL and start the services using the
   [database and startup runbook](../runbooks/DEVELOPMENT_DATABASE_AND_STARTUP.md).
   Each of the seven data services applies its own Flyway migrations; do not
   manually replay old SQL scripts.
2. Open Gateway Swagger at <http://localhost:8020/swagger-ui/index.html>.
   Use the current password/OTP instructions in
   [Authentication and OTP](AUTHENTICATION_AND_OTP.md).
3. Use an account that exists in the selected database and has the permission
   required by the operation. Fixture usernames in the detailed Swagger guide
   are development examples, not guarantees about another database.

All protected requests must go through the Gateway with the access token
obtained from Identity. The Gateway validates the token and session, checks
the route permission, and forwards signed trusted identity context. Do not
send or edit `X-User-Id`, `X-Roles`, `X-Permissions`, `X-Bank-Ids`, or internal
signature headers yourself. Service-level authorization and bank-scope checks
also apply; a role name alone does not grant access to every bank.

Send a unique `X-Correlation-Id` for each Swagger request. The Gateway accepts
1-128 characters from `[A-Za-z0-9._:-]`, generates an ID if none is supplied,
and rejects an invalid supplied value with HTTP 400. It returns the ID in the
response header and, for the standard API envelope, `traceId`. Use that value
to find corresponding logs; never include passwords, tokens, or sensitive
business data in the ID.

## What the current business path supports

| Stage | Current behavior | What this does not prove |
|---|---|---|
| Identity | Password/OTP authentication creates a session and access/refresh tokens. Refresh rotates tokens; logout revokes the session. | That an employee has the role, permission, or bank scope needed for a later operation. |
| Configuration | Configuration and reference-data APIs are available through the Configuration service. | That a configuration record is an approved ingestion, matching, or calculation policy consumed by downstream services. |
| Ingestion setup | Authorized users can create source-system and feed records. | That an external source connector is configured. Scheduled execution records `BLOCKED` with `EXTERNAL_SOURCE_CONNECTOR_UNAVAILABLE`. |
| File upload | `POST /api/data-submissions` validates basic file metadata, stores the file, and records the submission. A new upload is `RECEIVED`, `PENDING`, and `UNVERIFIED`. | Malware clearance, structural validity, or financial ingestion. |
| Ingestion validation and handoff | Structural validation requires a `CLEAN` malware-scan status. The submit operation changes the submission to `DQ_PENDING` / `AWAITING_DQ`. | No scanner sets `CLEAN`, and the handoff does not send the file to the Reconciliation service. Do not call validation or submit merely to advance a test. |
| Data quality | A DQ file created through the public API starts `QUARANTINED`. A run is recorded as `BLOCKED` with `VALIDATED_FILE_CONTENT_SOURCE_UNAVAILABLE`; validated risk inputs currently return `eligible=false`, `BLOCKED`. | A completed rule evaluation or eligible downstream risk input. A submission ID is not a DQ file ID. |
| Reconciliation | The execution API records a run as `BLOCKED` because an approved matching policy and eligible dataset source are unavailable. Submitted item values may be compared for the response, but are not accepted as regulatory evidence. | A completed reconciliation against approved source data or an approval-ready result. |
| Calculation | The dependency endpoint returns `eligible=false`; ingestion eligibility and calculation policy providers are unavailable. Calculation execution records blocked outcomes rather than financial results. | A genuine Basel IV calculation, result, or approval-ready run. |
| Reporting | Report generation requires approved template/snapshot references and still records `BLOCKED` because the approved renderer/content pipeline is unavailable. External regulatory filing is not configured. | A generated report file, a completed maker-checker workflow, or external submission. |
| Query and notification | Query state and notification metadata can be persisted. The notification response distinguishes `PERSISTED` from delivery. | Email/SMS or other external delivery; `externalDelivery` is `NOT_CONFIGURED`. |

The verified service-to-service dependencies are limited: Calculation calls
Reconciliation for validated-risk-input status; Reporting calls Calculation
for snapshot eligibility and Identity for employee eligibility; Notification
uses Identity for employee eligibility. These calls do not provide the missing
ingestion-to-DQ data handoff, scanner, approved calculation policy, report
renderer, or external delivery provider.

## Safe Swagger checkpoint

The detailed [Swagger API execution guide](SWAGGER_API_EXECUTION_GUIDE.md)
contains the current endpoint sequence, request schemas, and permission
notes. For a bounded integration check:

1. Confirm service health and registration using the deployment runbook.
2. Log in through Identity Swagger and authorize Gateway Swagger with the
   returned access token.
3. Use authorized read operations first. Only create disposable source/feed
   records or upload test data in an approved development database.
4. For an upload test, use a small, non-empty synthetic `.csv` file with
   `text/csv` content type and an authorized source, feed, bank, and reporting
   period. Do not use real customer or financial data. The API accepts files up
   to 25 MB; the upload only tests storage and submission metadata.
5. Retrieve the submission and confirm its returned state. Stop at
   `UNVERIFIED`; there is no configured malware scanner to make the file
   eligible for structural validation.
6. Read `GET /api/dq/validated-risk-inputs` and
   `GET /api/calculations/dependencies` to observe the current eligibility
   gates. Do not fabricate downstream IDs or report outcomes.

This is an API/routing and persistence checkpoint, **not** a completed
business end-to-end test. The complete desired chain is not currently
executable from Swagger because its required integrations and eligibility
evidence are absent.

## Automated test scope

The repository contains module-local unit, service-behavior, security, and API
contract tests. A repository search found no cross-service business
end-to-end suite or Testcontainers suite; the visible `@SpringBootTest`
contexts are for Eureka.

The PowerShell `SmokeTest` checks service health/readiness, database health,
Eureka registration, and Gateway-to-Identity routing using a deliberately
invalid login request that should fail validation. It does not authenticate a
user or execute the business workflow above. A Maven build/test pass and a
smoke-test pass therefore do not establish end-to-end regulatory processing.

To establish a true business E2E test, the missing scanner, approved
ingestion-to-DQ handoff, dataset and policy providers, calculation result
contract, report renderer, and any required external filing/notification
providers must first be implemented and configured with approved contracts.
Do not invent substitute endpoints or treat manually supplied values as
approved evidence.

## Source references

- [Ingestion state and connector behavior](../../ingestion-service/src/main/java/com/baseltrack/service/impl/IngestionServiceImpl.java)
- [DQ file, validation, and risk-input behavior](../../reconciliation-service/src/main/java/com/baseltrack/service/impl/DqValidationServiceImpl.java)
- [Reconciliation execution](../../reconciliation-service/src/main/java/com/baseltrack/service/impl/ReconciliationServiceImpl.java)
- [Calculation eligibility](../../calculation-service/src/main/java/com/baseltrack/service/impl/CalculationDependencyServiceImpl.java)
- [Calculation execution](../../calculation-service/src/main/java/com/baseltrack/service/impl/CalculationExecutionServiceImpl.java)
- [Report generation](../../reporting-service/src/main/java/com/baseltrack/service/impl/ReportServiceImpl.java)
- [Notification persistence and delivery status](../../notification-service/src/main/java/com/baseltrack/service/impl/NotificationServiceImpl.java)
- [Gateway authorization](../../api-gateway/src/main/java/com/baseltrack/security/GatewayAuthorizationManager.java)
- [Gateway correlation handling](../../api-gateway/src/main/java/com/baseltrack/filter/CorrelationIdFilter.java)
- [Smoke-test implementation](../../scripts/internal/smoke-test.ps1)
