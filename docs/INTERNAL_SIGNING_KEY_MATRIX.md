# Internal Signing Key Matrix

Only separate caller-to-target keys are supported for inter-service communication.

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
| Ingestion | Configuration | `INGESTION_TO_CONFIGURATION_SIGNING_KEY` |
| Reconciliation | Ingestion | `RECONCILIATION_TO_INGESTION_SIGNING_KEY` |
| Reconciliation | Configuration | `RECONCILIATION_TO_CONFIGURATION_SIGNING_KEY` |
| Calculation | Reconciliation | `CALCULATION_TO_RECONCILIATION_SIGNING_KEY` |
| Calculation | Configuration | `CALCULATION_TO_CONFIGURATION_SIGNING_KEY` |
| Reporting | Calculation | `REPORTING_TO_CALCULATION_SIGNING_KEY` |
| Reporting | Reconciliation | `REPORTING_TO_RECONCILIATION_SIGNING_KEY` |
| Reporting | Configuration | `REPORTING_TO_CONFIGURATION_SIGNING_KEY` |
| Reporting | Notification | `REPORTING_TO_NOTIFICATION_SIGNING_KEY` |
| Notification | Reporting | `NOTIFICATION_TO_REPORTING_SIGNING_KEY` |
| Notification | Configuration | `NOTIFICATION_TO_CONFIGURATION_SIGNING_KEY` |

`JWT_SECRET` is never used for these keys.

Calculation uses two distinct relationships:

- Inbound Gateway requests: `GATEWAY_TO_CALCULATION_SIGNING_KEY`.
- Outbound Reconciliation API 4.18 calls: `CALCULATION_TO_RECONCILIATION_SIGNING_KEY`.

The outbound key is read from
`calculation.internal-signing.reconciliation-secret` in Calculation's
`application.properties`. Missing or malformed values do not fall back to the
inbound key. Only the exact `reconciliation-service` Feign target can select
this key.
