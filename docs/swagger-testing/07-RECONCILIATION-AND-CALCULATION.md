# 07 — Reconciliation and calculation

The respective schemas and APIs are available, but no eligible business inputs are seeded.
Read-only dependency/status operations are the supported current tests.

## Reconciliation

- Reconciliation execution requires an approved matching policy and eligible dataset source.
- Those inputs and supporting records are unavailable; attempted runs persist as `BLOCKED`.
- `GET /api/dq/validated-risk-inputs` (historical API 4.18) is source-confirmed to return
  `BLOCKED` because the validated-input contract and reconciliation approval evidence are missing.
- No matching, variance or exception records are seeded.

Do not treat an HTTP success envelope or a persisted run record as a successful reconciliation.
Check the domain status and `reason` field.

## Calculation

- Start with `GET /api/calculations/dependencies` using a bank scope actually assigned to the
  authenticated employee.
- Current dependencies report `eligible=false`; the ingestion eligibility and calculation policy
  providers are unavailable.
- Execution may create a `BLOCKED` run record; it does not calculate Basel IV capital, leverage,
  liquidity or RWA results.
- No calculations, snapshots, results or approvals are seeded.

Do not send fabricated financial inputs or approve/execute calculations to create fixture data.
Use only owner-approved source records and the exact DTO in the live OpenAPI document if those
prerequisites become available.

## Expected test result

An API-level response can be transport-successful while its domain outcome is blocked. Record the
HTTP status, domain status, reason, trace ID and any generated run ID. A `BLOCKED` outcome is the
correct fail-closed behavior under current prerequisites, not evidence that a calculation succeeded.

