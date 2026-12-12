# Phase 13 Implementation Report

## Status

All 31 Calculation Service route positions are implemented with typed controllers,
domain services, request/response contracts, repository-backed access, and
route-level authorization. Regulatory calculations remain fail-closed because
approved policies, policy versions, and financial input provenance are not
available. Reconciliation API 4.18 is now called through its approved typed
contract; that provider deliberately reports validated risk inputs as `BLOCKED`.

## Implemented behavior

- Replaced the generic controller and path-dispatching service with 14 typed
  controllers and dedicated domain services.
- Preserved all original method/path pairs and the Gateway's
  `CALCULATION_READ` / `CALCULATION_EXECUTE` permission requirements.
- Added typed request and response records, strict MapStruct mappings, domain
  status/module enums, and bank-scoped repository queries.
- Derives user and bank identity only from the verified Gateway principal.
  Run-state changes use the trusted actor, audit entries, optimistic/pessimistic
  locking, and maker-checker rules.
- Records RWA, capital, liquidity, leverage, and full-batch execution as
  `BLOCKED` rather than calculating with client-supplied or unapproved values.
  Liquidity scenario type is retained as explicitly unverified audit context.
- Approval, locking, summary eligibility, and snapshots require approved
  evidence; summary queries exclude locked runs without an approved decision.
- Input validation distinguishes missing evidence from active blockers.
- Export remains blocked without an approved export layout and result. Snapshot
  retrieval returns stored metadata only; it does not fabricate file bytes.
- Calculation calls Reconciliation API 4.18 using
  `CALCULATION_TO_RECONCILIATION_SIGNING_KEY`, separate from the inbound
  Gateway-to-Calculation key. The interceptor validates and narrows a requested
  bank scope, strips its private selection header, and signs the trusted
  identity, roles, permissions, session, and trace headers.
- The Reconciliation call has bounded timeouts, three attempts for transient
  errors, and a circuit breaker. It does not retry authorization failures or
  other non-transient client errors.
- Ingestion eligibility and approved policy/version providers remain
  unavailable because no approved exact contracts are configured.

## Verification

Latest targeted command:

```text
mvn -pl calculation-service -am clean test
```

Result: **308 Calculation tests passed; 0 failures, 0 errors, 0 skipped.**
The latest full-reactor `mvn clean verify` attempts reached Reconciliation but
failed with 20 test errors because generated MapStruct implementation classes
in `target/classes` contained Eclipse-style unresolved-compilation stubs while
a Red Hat Java Language Server was active. A clean
`mvn -pl reconciliation-service -am clean test` passed all 372 Reconciliation
tests immediately afterward. Full-reactor verification remains blocked by this
build-output conflict; no current aggregate coverage result is claimed.

No PostgreSQL scripts were executed, no service was launched, and no live
Reconciliation request was made. Prepared scripts
`database/calculation/03-calculation-batches.sql` and
`database/calculation/04-calculation-history-audit-columns.sql` remain
unapplied. PostgreSQL repository-query startup, Eureka discovery, and Swagger
runtime behavior remain unverified.

## Regulatory calculations and known blockers

| Module | Approved policy/formula | Runtime eligibility |
|---|---|---|
| RWA | Not supplied | Blocked |
| Capital | Not supplied | Blocked |
| Liquidity | Not supplied | Blocked |
| Leverage | Not supplied | Blocked |
| Full execution | Not supplied | Blocked |

No risk weights, capital requirements, liquidity factors, leverage thresholds,
output floors, exchange rates, or other regulatory parameters are invented.
To enable calculations, provide approved financial inputs with provenance,
approved module policy/version contracts, and the missing ingestion eligibility
contract. Do not remove fail-closed checks until those sources are verifiable.
