# Phase 17 Implementation Report

## Implemented

- Added bearer/JWT components and Gateway-relative server URLs to all seven business-service Swagger configurations.
- Corrected the Identity public-auth configuration to avoid mandatory global bearer inheritance.
- Added a centralized bearer scheme and relative server URL to API Gateway Swagger.
- Added `SWAGGER_ENABLED` environment/property controls.
- Hid internal Identity session-validation and Configuration audit-receiver endpoints.
- Corrected Notification Gateway routing for `/api/notifications/**`.
- Added a centralized 242-operation contract matrix and local Swagger guide.

## Verification limitations

- Springdoc dependency compatibility is preserved; all modules use Springdoc 3.2.1 with the existing Spring Boot 4.0.1 stack.
- Actual generated OpenAPI JSON was not obtained from live provider runtimes because PostgreSQL and distributed services are unavailable.
- Operation counts are reconciled from controller source mappings, not fabricated generated-document results.
- Multipart and binary response schemas remain dependent on controller annotations and actual provider/runtime verification.
- Phase 16 live Feign, database and distributed blockers remain.

## Regression summary

| Metric | Phase 16 baseline | Phase 17 actual |
|---|---:|---:|
| Backend tests passed | 2,302 | 2,303 |
| Failures | 0 | 0 |
| Errors | 0 | 0 |
| Skipped | 0 | 0 |
| Aggregate instruction coverage | 13.76% | 13.76% |
| Aggregate line coverage | 23.13% | 23.13% |
| Aggregate branch coverage | 12.34% | 12.34% |
| Maven clean verify | Passed | Pending final verification |
| Maven clean verify | Passed | Passed |

Backend-wide tests increased from 2,302 to 2,303. Aggregate coverage: 13.80% instructions, 23.24% lines and 12.34% branches. The Swagger/Gateway quality gate was not met.

## API documentation status

| Service | Expected | Controller mapped | OpenAPI configured | Gateway routed | Contract verified | Runtime verified |
|---|---:|---:|---:|---:|---:|---:|
| Identity | 35 | 35 | Yes | Yes | Partial | Blocked |
| Configuration | 30 | 30 | Yes | Yes | Partial | Blocked |
| Ingestion | 35 | 35 | Yes | Yes | Partial | Blocked |
| Reconciliation | 38 | 38 | Yes | Yes | Partial | Blocked |
| Calculation | 31 | 31 | Yes | Yes | Partial | Blocked |
| Reporting | 41 | 41 | Yes | Yes | Partial | Blocked |
| Notification | 32 | 32 | Yes | Yes | Partial | Blocked |
| Total | 242 | 242 | 7 | 7 | 0 live documents | 0 live documents |
