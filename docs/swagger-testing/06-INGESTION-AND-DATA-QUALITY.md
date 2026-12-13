# 06 — Ingestion and data quality

## Current prerequisites

The database has no source systems, feeds, schedules, submissions, ingestion records, or DQ runs.
An upload needs real `sourceSystemId`, `feedId`, and a `reportingPeriod`; get those IDs from
approved setup responses. Do not fabricate them.

## Upload contract

`POST /api/data-submissions` is multipart form data. The controller expects:

- `sourceSystemId`: positive integer
- `feedId`: positive integer
- `reportingPeriod`: ISO date (`YYYY-MM-DD`)
- `file`: uploaded file
- optional `fileMetadata`

The application accepts CSV for its structural parser and has a 25 MB file limit. Do not upload
real financial records or unapproved data. The sample in
[`fixtures/structural-only-smoke.csv`](fixtures/structural-only-smoke.csv) contains generic
synthetic values only; it is not an approved Basel IV layout or valid business submission.

## Expected status and blocker

The current upload path stores submissions as `malwareScanStatus=UNVERIFIED`. Validation requires
`CLEAN`, but there is no configured malware scanner or API that can mark a file clean. Therefore
an upload is **not** an end-to-end ingestion success and must not be described as validated,
eligible, or safe.

CSV parsing is structural only. XLSX, XML and JSON parser integration is unavailable. Scheduled
execution remains `BLOCKED` because an external source connector is missing. Do not try to bypass
these gates by changing database rows or sending undocumented fields.

## Read-only checks

Use `GET /api/data-submissions`, `GET /api/ingestion/...`, or the DQ read routes only when the
account is authorized and there is a record to inspect. A zero-result response is expected before
approved test data is created. `GET /api/dq/validated-risk-inputs` belongs to Reconciliation API
4.18 and is always `BLOCKED` until its approved contract and validation evidence exist.

## Mutation checklist

Before any authorized upload/validation test, record the target bank, approved source/feed IDs,
period, exact fixture checksum, expected status, cleanup owner and test authorization. Upload,
validate, submit, retry, reprocess, archive and delete operations alter state; do not run them
against production or shared data.

