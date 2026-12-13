# 09 — Notifications and external integrations

The Notification API is available through Gateway, but no notification, query or delivery fixtures
are seeded. Email/SMS/push providers and external regulatory filing are not configured.

## What can be verified

- Confirm Notification health and OpenAPI reachability.
- Use authorized read endpoints only if test records already exist.
- A notification API accepting a request does not prove that a message was delivered.
- `POST /api/notifications/send` is present in OpenAPI but has no Gateway permission mapping and
  is denied by Gateway default-deny. Do not try to bypass this; an external delivery provider is
  also unavailable.
- Notification `/api/queries/**` endpoints are distinct from Reporting workflow queries; see
  [08 — Reporting and workflow queries](08-REPORTING-WORKFLOW-AND-QUERIES.md).

## Expected outcome

Provider-dependent delivery must remain unavailable or fail closed until the provider is approved
and configured. Do not use real employee/customer addresses, trigger an external notification, or
report a sent/delivered status without delivery-provider evidence.

## Other unavailable integrations

- Ingestion source connector and malware-scanning provider
- Reporting-to-Calculation approved snapshot contract and renderer
- Reporting-to-Identity eligibility contract for individual assignment
- External regulator filing provider

Do not emulate these by adding undocumented headers, database rows, or success-shaped responses.

