# Internal Signing Key Matrix

Only separate caller-to-target keys are used for configured inter-service communication. The
local loader derives each active key from `BASELTRACK_SECRET` with a distinct HKDF context label;
the master itself is never given to an application process.

| Caller | Target | Environment variable |
|---|---|---|
| API Gateway | Identity | `GATEWAY_TO_IDENTITY_SIGNING_KEY` |
| API Gateway | Configuration | `GATEWAY_TO_CONFIGURATION_SIGNING_KEY` |
| API Gateway | Ingestion | `GATEWAY_TO_INGESTION_SIGNING_KEY` |
| API Gateway | Calculation | `GATEWAY_TO_CALCULATION_SIGNING_KEY` |
| API Gateway | Reconciliation | `GATEWAY_TO_RECONCILIATION_SIGNING_KEY` |
| API Gateway | Reporting | `GATEWAY_TO_REPORTING_SIGNING_KEY` |
| API Gateway | Notification | `GATEWAY_TO_NOTIFICATION_SIGNING_KEY` |
| Identity | Configuration | `IDENTITY_TO_CONFIGURATION_SIGNING_KEY` |
| Calculation | Reconciliation | `CALCULATION_TO_RECONCILIATION_SIGNING_KEY` |

Only the nine rows above are currently configured. Other proposed caller/target relationships are
not injected until an implementation actually uses them. `JWT_SECRET` is never reused for these keys.

Calculation uses two distinct relationships:

- Inbound Gateway requests: `GATEWAY_TO_CALCULATION_SIGNING_KEY`.
- Outbound Reconciliation API 4.18 calls: `CALCULATION_TO_RECONCILIATION_SIGNING_KEY`.

The outbound key is read from
`calculation.internal-signing.reconciliation-secret` in Calculation's
`application.properties`. Missing or malformed values do not fall back to the
inbound key. Only the exact `reconciliation-service` Feign target can select
this key.
