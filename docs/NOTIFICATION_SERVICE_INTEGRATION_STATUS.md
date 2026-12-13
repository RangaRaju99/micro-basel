# Notification Service Integration Status

## Current implementation update

- A hidden `POST /internal/notifications/events` contract is implemented.
- It accepts typed `InternalNotificationEventRequest`.
- It persists an in-database notification record.
- Duplicate event IDs are idempotent for `NOTIFICATION + eventId`.
- External delivery status is `NOT_CONFIGURED`.
- The public `/api/notifications/send` route remains Gateway default-denied.
- SMTP remains disabled unless separately configured.

| Source | Target | Operation | Status |
|---|---|---|---|
| Reporting | Notification | Report event receipt | Pending actual Phase 14 handoff |
| Notification | Reporting | Report reference verification | Pending live Feign contract |
| Notification | Identity | User/role/bank verification | Pending live signed request |
| Notification | Configuration | SLA/query policy lookup | Pending policy keys |
| Notification | Configuration | Audit event delivery | Pending audit contract delivery |

No external SMTP, SMS or push gateway is configured. Notification availability is database-backed and external delivery status remains `NOT_CONFIGURED`.
