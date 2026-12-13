# BaselTrack Backend Completion Report

**Report date:** 2026-12-13

## Verification summary

| Area | Current result |
|---|---|
| Full-reactor tests | 2,456 passed |
| Failures | 0 |
| Errors | 0 |
| Skips | 0 |
| Line coverage | 46.33% |
| Branch coverage | 29.43% |
| Instruction coverage | 36.66% |
| Required line coverage | 95%; not achieved |
| Required branch coverage | 91%; not achieved |
| Eureka applications | 8/8 UP |
| Affected services | Identity, Calculation, Reporting, Notification healthy |
| Public Gateway profile | EMP1001 profile returned 200 |
| Calculation dependencies | Reconciliation BLOCKED; Ingestion/policy UNAVAILABLE |
| Internal unsigned requests | 401 |

## Implemented in this completion pass

### Identity

- Added typed `EmployeeEligibilityRequest`.
- Added typed `EmployeeEligibilityResponse`.
- Added hidden `POST /internal/employees/eligibility`.
- Eligibility verifies employee existence, active status, role, permission and bank scope.
- Identity HMAC signer now supports dedicated Reporting and Notification caller keys.
- Existing JWT and Gateway HMAC behavior remains separate.

### Calculation

- Added hidden signed snapshot metadata endpoint.
- Added Reporting-to-Calculation target key support.
- Preserved bank/resource authorization and snapshot metadata semantics.
- Existing Calculation snapshot creation remains evidence-controlled.

### Reporting

- Added typed Calculation snapshot client/provider.
- Added typed Identity eligibility client/provider.
- Reporting generation remains fail-closed unless snapshot, template content and renderer evidence exist.
- Existing report and workflow state changes remain intact.

### Notification

- Added typed internal `POST /internal/notifications/events`.
- Events require a recipient user or role.
- Event persistence is idempotent by related entity and event ID.
- Delivery status remains `NOT_CONFIGURED`; no external delivery is claimed.
- Public `/api/notifications/send` remains denied by Gateway.

## Fresh inter-service status

| Relationship | Status |
|---|---|
| Gateway -> Identity | Live session/profile verification working |
| Calculation -> Reconciliation | Live transport; provider result BLOCKED |
| Identity -> Configuration | Implemented; live acknowledgment not separately verified |
| Reporting -> Calculation | Provider implemented; live HTTP verification pending |
| Reporting -> Identity | Provider implemented; live HTTP verification pending |
| Notification -> Identity | Provider implemented; live HTTP verification pending |

## Actual blockers

- 95% line coverage and 91% branch coverage are not achieved.
- No isolated PostgreSQL test database authorization or test profile has been used.
- No approved matching/tolerance policy exists.
- No approved Calculation policy, formula catalog or validated input dataset exists.
- No approved Calculation snapshot-to-Reporting content contract is complete.
- No approved Report template content or local renderer provider is configured.
- No malware scanning provider exists.
- No external notification delivery provider exists.
- External filing remains unavailable.

## Runtime verification

The following runtime checks passed:

- Eureka 8761 UP
- Gateway 8080 UP
- Identity 8081 UP
- Calculation 8084 UP
- Reporting 8086 UP
- Notification 8087 UP
- All eight Eureka clients registered UP
- EMP1001 Gateway profile 200
- Unsigned Identity eligibility: 401
- Unsigned Calculation snapshot: 401
- Unsigned Notification event: 401
- EMP1006 Calculation dependencies: BLOCKED/UNAVAILABLE

Browser Swagger verification remains unavailable in the direct tool run.
