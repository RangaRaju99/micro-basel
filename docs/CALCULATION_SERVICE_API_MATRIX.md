# Calculation Service API Matrix

All 31 existing calculation routes are mapped once across 14 typed controllers.
Route-level authorization uses `CALCULATION_READ` for reads, `CALCULATION_EXECUTE` for execution
and other writes, and the separate `CALCULATION_APPROVE` permission for approve/reject actions.
The gateway validates JWTs; Calculation validates the signed trusted identity and enforces bank
scope.

## Route inventory

| API | Method and path | Controller | Behavior |
|---|---|---|---|
| 5.1 | `POST /api/calculations/rwa` | `CalculationExecutionController` | Persists a blocked RWA run; no unapproved financial value is calculated. |
| 5.2 | `POST /api/calculations/capital` | `CalculationExecutionController` | Persists a blocked capital run. |
| 5.3 | `POST /api/calculations/liquidity` | `CalculationExecutionController` | Persists a blocked liquidity run; scenario type is retained as unverified audit context. |
| 5.4 | `POST /api/calculations/leverage` | `CalculationExecutionController` | Persists a blocked leverage run. |
| 5.5 | `POST /api/calculations/execute` | `CalculationExecutionController` | Persists a batch and blocked per-module outcomes. |
| 5.6 | `GET /api/calculations/{calculationId}` | `CalculationResultController` | Returns bank-scoped details. |
| 5.7 | `GET /api/calculations` | `CalculationResultController` | Returns a database-paged, bank-scoped run list. |
| 5.8 | `GET /api/calculations/{calculationId}/status` | `CalculationResultController` | Returns bank-scoped run status. |
| 5.9 | `POST /api/calculations/{calculationId}/recalculate` | `CalculationLifecycleController` | Records a blocked recalculation attempt until approved inputs exist. |
| 5.10 | `POST /api/calculations/{calculationId}/cancel` | `CalculationLifecycleController` | Does not claim cancellation without an asynchronous executor. |
| 5.11 | `GET /api/calculations/rwa/summary` | `CalculationSummaryController` | Reads only locked runs with an approved decision. |
| 5.12 | `GET /api/calculations/rwa/exposures` | `CalculationSummaryController` | Reads only approved, locked run results. |
| 5.13 | `GET /api/calculations/capital/summary` | `CalculationSummaryController` | Reads only approved, locked run results. |
| 5.14 | `GET /api/calculations/liquidity/summary` | `CalculationSummaryController` | Reads only approved, locked run results. |
| 5.15 | `GET /api/calculations/leverage/summary` | `CalculationSummaryController` | Reads only approved, locked run results. |
| 5.16 | `POST /api/calculations/validate-inputs` | `CalculationInputValidationController` | Checks Reconciliation API 4.18 for the requested authorized bank and reports missing prerequisites separately from current blockers. |
| 5.17 | `GET /api/calculations/{calculationId}/audit` | `CalculationHistoryController` | Returns bank-scoped audit history. |
| 5.18 | `POST /api/calculations/compare` | `CalculationComparisonController` | Compares only authorized, eligible records; unavailable evidence remains blocked. |
| 5.19 | `GET /api/calculations/dashboard` | `CalculationDashboardController` | Returns bank-scoped run counts and module totals. |
| 5.20 | `POST /api/calculations/export` | `CalculationExportController` | Returns blocked until an approved export layout/result exists. |
| 5.21 | `GET /api/calculations/statistics` | `CalculationStatisticsController` | Returns database counts for the authorized bank scope. |
| 5.22 | `GET /api/calculations/history` | `CalculationHistoryController` | Returns bank-scoped history. |
| 5.23 | `GET /api/calculations/failed` | `CalculationStatisticsController` | Returns a bank-scoped, paged failed-run list. |
| 5.24 | `POST /api/calculations/{calculationId}/retry` | `CalculationLifecycleController` | Records a blocked retry until approved inputs exist. |
| 5.25 | `POST /api/calculations/{calculationId}/approve` | `CalculationApprovalController` | Enforces trusted maker-checker identity; approval remains blocked without approved-input evidence. |
| 5.26 | `POST /api/calculations/{calculationId}/reject` | `CalculationApprovalController` | Persists a trusted rejection and audit history. |
| 5.27 | `POST /api/calculations/{calculationId}/lock` | `CalculationLockController` | Requires an approved decision. |
| 5.28 | `POST /api/calculations/{calculationId}/unlock` | `CalculationLockController` | Fails closed until an approved unlock policy exists. |
| 5.29 | `POST /api/calculations/snapshot` | `CalculationSnapshotController` | Creates checksum metadata only for approved, locked evidence. |
| 5.30 | `GET /api/calculations/snapshot/{snapshotId}` | `CalculationSnapshotController` | Returns persisted metadata; no file bytes are fabricated. |
| 5.31 | `GET /api/calculations/dependencies` | `CalculationDependencyController` | Calls Reconciliation API 4.18 with signed, target-specific internal headers; overall eligibility remains blocked while ingestion/policy providers are unavailable. |

## Provider and security boundaries

- Calculation verifies inbound requests with `GATEWAY_TO_CALCULATION_SIGNING_KEY`.
- Calculation signs its Reconciliation Feign request with the separate
  `CALCULATION_TO_RECONCILIATION_SIGNING_KEY`. It never reuses `JWT_SECRET` or
  the Gateway-to-Calculation key for that outbound request.
- The Feign interceptor removes caller-supplied trusted identity headers, then
  signs and forwards the authenticated user, roles, permissions, bank scope,
  session, and correlation ID. Reconciliation continues enforcing `DQ_READ`;
  Calculation does not elevate the caller's permissions.
- Reconciliation API 4.18 currently responds `BLOCKED`. Its typed response is
  consumed and surfaced as returned; no financial values are synthesized.
- The dependency endpoint requires a single-bank authorized scope.
  Input-validation requests can use a requested bank within a larger user
  scope; Calculation validates it, narrows the signed bank scope to that bank,
  and strips the private scope-selection header before forwarding.
- The request uses bounded timeouts, three attempts for transient transport or
  server failures, and a circuit breaker. Authorization and other non-transient
  client errors are not retried.
- Ingestion eligibility and approved module policy/version still have no
  approved Calculation provider contract; they remain explicitly unavailable.
- `.env.example` contains placeholders only. Real keys belong in a private
  `.env` excluded from Git or an approved secret store.

## Verification state

`mvn -pl calculation-service -am clean test` previously passed 308 tests. Unit and contract
tests cover the 31 route mappings, blocked execution, bank-scoped operations,
Reconciliation response handling, retry behavior, authorization failures,
single-bank enforcement, and outbound/inbound signing-key separation.

PostgreSQL schema application, repository query execution against PostgreSQL,
Eureka discovery, live Feign calls, and Swagger runtime verification remain
unperformed. The prepared scripts
`database/calculation/03-calculation-batches.sql` and
`database/calculation/04-calculation-history-audit-columns.sql` have not been
executed.
