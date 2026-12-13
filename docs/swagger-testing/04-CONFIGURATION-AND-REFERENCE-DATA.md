# 04 — Configuration and reference data

The Configuration service currently has seven modules. There are no Code Master rows and no
approved project-wide list of code types or values. Do not invent regulatory codes or configuration
values to make downstream workflows appear eligible.

## Safe read checks

With an account holding the appropriate permission, use:

- `GET /api/modules` to inspect current module IDs, codes and status.
- `GET /api/configurations` (or the specific list/read operation in Swagger) to inspect existing
  configuration records.
- `GET /api/code-masters` to confirm whether approved code-master records exist.
- `GET /api/lookups/...` only for documented lookup routes and authorized values.

Use response IDs in later authorized calls. Do not rely on IDs in a different local database.

## Mutations and auditability

Create/update/delete/upload endpoints change persisted configuration and may affect every service
that consumes it. Use them only with an approved test case, known expected values, an authorized
operator, and a cleanup/reversal plan. Do not upload unapproved CSV/XLSX files or bulk-create
financial/regulatory reference values.

When a test is approved, verify the record by a subsequent authorized `GET` and, where applicable,
inspect its audit history. Do not include secrets or employee private data in configuration
payloads.

## Current expected boundaries

- Seven modules exist; configuration records and Code Masters are not seeded as business fixtures.
- Missing code values are not proof of database failure; source/owner approval is required.
- Do not infer Basel IV, reconciliation or report eligibility solely from the presence of a module
  or a successful configuration response.

