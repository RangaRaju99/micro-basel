# Notification Service API Matrix

The 32 route positions below are the historical inventory. Current live OpenAPI publishes 32
operations: 30 historical method/path pairs remain live, two historical paths are absent, and two
operations are live-only. See the
[current inventory reconciliation](OPENAPI_242_CONTRACT_MATRIX.md) and
[complete live API reference](swagger-testing/05-COMPLETE-API-TESTING-REFERENCE.md).

The live-only operations are `POST /api/notifications/send` and `GET /api/queries/aging`.
Historical `POST /api/queries/{queryId}/notify` and `GET /api/queries/aging-report` are not
published. `POST /api/notifications/send` currently has no Gateway permission mapping and is
denied by the Gateway's default-deny matcher; an external delivery provider is also unavailable.

| API | Method | Endpoint | Status |
|---|---|---|---|
| 7.1 | POST | `/api/queries` | Implemented locally |
| 7.2 | GET | `/api/queries/{queryId}` | Implemented locally |
| 7.3 | PUT | `/api/queries/{queryId}` | Implemented locally |
| 7.4 | DELETE | `/api/queries/{queryId}` | Implemented locally |
| 7.5 | POST | `/api/queries/{queryId}/assign` | Implemented locally |
| 7.6 | POST | `/api/queries/{queryId}/reassign` | Implemented locally |
| 7.7 | POST | `/api/queries/{queryId}/accept` | Implemented locally |
| 7.8 | POST | `/api/queries/{queryId}/reject` | Implemented locally |
| 7.9 | POST | `/api/queries/{queryId}/responses` | Implemented locally |
| 7.10 | GET | `/api/queries/{queryId}/responses` | Implemented locally |
| 7.11 | POST | `/api/queries/{queryId}/clarification` | Implemented locally |
| 7.12 | POST | `/api/queries/{queryId}/clarification-response` | Implemented locally |
| 7.13 | POST | `/api/queries/{queryId}/escalate` | Implemented locally |
| 7.14 | POST | `/api/queries/{queryId}/hold` | Implemented locally |
| 7.15 | POST | `/api/queries/{queryId}/resume` | Implemented locally |
| 7.16 | POST | `/api/queries/{queryId}/close` | Implemented locally |
| 7.17 | POST | `/api/queries/{queryId}/reopen` | Implemented locally |
| 7.18 | GET | `/api/queries/{queryId}/history` | Implemented locally |
| 7.19 | GET | `/api/queries/{queryId}/attachments` | Implemented locally |
| 7.20 | POST | `/api/queries/{queryId}/attachments` | Quarantined metadata |
| 7.21 | GET | `/api/queries/{queryId}/attachments/{attachmentId}` | Blocked download |
| 7.22 | GET | `/api/queries/dashboard` | Implemented locally |
| 7.23 | GET | `/api/queries` | Implemented locally |
| 7.24 | GET | `/api/queries/assigned` | Implemented locally |
| 7.25 | GET | `/api/queries/closed` | Implemented locally |
| 7.26 | GET | `/api/queries/overdue` | Implemented locally |
| 7.27 | GET | `/api/queries/metrics` | Implemented locally |
| 7.28 | POST | `/api/queries/bulk-assign` | Implemented locally |
| 7.29 | GET | `/api/queries/search` | Implemented locally |
| 7.30 | POST | `/api/queries/export` | CSV local export |
| 7.31 | POST | `/api/notifications/send` | Persisted only |
| 7.32 | GET | `/api/queries/aging` | Implemented locally |
