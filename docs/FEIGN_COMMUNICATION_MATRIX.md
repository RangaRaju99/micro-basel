# Feign Communication Matrix

## Fresh implementation status — 2026-12-13

| Relationship | Source status | HMAC | Tests | Live result |
|---|---|---|---|---|
| API Gateway -> Identity | Implemented | Target-specific | Gateway/Identity tests | Profile/session verification live |
| Calculation -> Reconciliation | Implemented | Caller-target key | Unit/provider tests | Transport live; result BLOCKED |
| Identity -> Configuration | Implemented | Caller-target key | Unit/outbox tests | Live acknowledgment not separately verified |
| Reporting -> Calculation snapshot | Implemented as typed provider | Reporting-to-Calculation key; internal route | 4 provider tests | HTTP live verification pending |
| Reporting -> Identity eligibility | Typed client/provider implemented | Reporting-to-Identity key | 3 provider tests | HTTP live verification pending |
| Notification -> Identity eligibility | Typed client/provider implemented | Notification-to-Identity key | 3 provider tests | HTTP live verification pending |
| Notification -> internal event receiver | Implemented | HMAC-filtered internal route | 2 persistence tests | Unit verified |

## Phase 21R2 status

- Generic configuration Feign clients were removed.
- Identity-to-Configuration audit delivery and Calculation-to-Reconciliation risk-input lookup are implemented business Feign relationships.
- Calculation-to-Reconciliation now uses the approved typed API 4.18 validated-risk-input contract.
- The Calculation dependency endpoint uses a target-specific HMAC key, trusted identity propagation, bounded retry, and a circuit breaker.
- Calculation-to-Ingestion and Calculation-to-Configuration calls remain unimplemented because no exact approved provider contract is configured.
- Gateway-to-Identity session verification uses WebClient and target-specific HMAC signing.
- Live HTTP, Eureka discovery, schema behavior, and distributed authorization were not verified.

| Calling service | Downstream service | Existing client | Required business dependency | Contract status | Security status | Required action |
|---|---|---|---|---|---|---|
| identity-service | configuration-service | `ConfigurationClient` | Audit delivery | Receiver and idempotency foundation implemented; live call unverified | Identity-to-Configuration key is target-specific and delivered to both parties | Verify live request and failure recovery |
| configuration-service | configuration-service | `ConfigurationClient` | None; self-call is unnecessary | Incorrect | Signed headers | Remove |
| ingestion-service | configuration-service | `ConfigurationClient` | Configuration/reference data | Unverified | Signed headers | Define exact lookup contract |
| reconciliation-service | ingestion/configuration | `ConfigurationClient` | Submitted data and configuration/rules | Unverified | Signed headers | Add required clients and endpoint contracts |
| calculation-service | reconciliation-service | `ReconciliationRiskInputClient` | Validated risk-input eligibility (API 4.18) | Approved typed contract; provider deliberately returns `BLOCKED` | Target-specific HMAC key is delivered to both caller and receiver; authenticated identity/permissions/bank scope propagated | Implemented; live call and `DQ_READ` authorization remain unverified |
| calculation-service | ingestion/configuration | None | Dataset eligibility and approved calculation policy/version | No exact provider contract available | No client or key used | Remain unavailable; do not infer endpoint shapes |
| reporting-service | calculation/reconciliation/configuration/identity | `ConfigurationClient` | Approved calculation outputs, readiness, configuration and identity | Unverified | Signed headers | Add exact clients and avoid cycles |
| notification-service | reporting/identity/configuration | `ConfigurationClient` | Report/query identity and configuration | Unverified | Signed headers | Add exact clients only if required |
| API Gateway | identity-service | `WebClient` | Session verification | Implemented; live call unverified | Gateway-to-Identity target-specific HMAC | Verify live session revocation and failure handling |

## Existing interceptor behavior

Business-service Feign interceptors:

- Read the authenticated principal.
- Add user, username, roles, permissions, banks, session, trace, caller, timestamp, nonce and signature.
- Remove untrusted identity headers before adding trusted values.
- Use a service-specific identity for scheduled/background calls.
- Select the caller-to-target key for the exact downstream Feign target.
- For Calculation's risk-input lookup, validates the requested bank against the
  authenticated principal, narrows the signed bank scope to that bank, and
  strips the private scope-selection header before transmission.

## Missing requirements

- Downstream services outside the Calculation-to-Reconciliation edge still need
  endpoint contract verification and target-specific runtime-key confirmation.
- Live timeout, retry, circuit-breaker and exception mapping have not been exercised.
- No complete service dependency graph has been live-verified.
- Mutation idempotency and internal-only route exposure still need review for
  future provider relationships.

## Recommended dependency graph

Other proposed relationships remain subject to domain analysis and approved contracts:

- Gateway -> Identity for session verification.
- Ingestion -> Configuration.
- Reconciliation -> Ingestion and Configuration.
- Calculation -> Reconciliation is implemented for API 4.18; Calculation -> Ingestion and Configuration remain pending.
- Reporting -> Calculation, Reconciliation, Configuration and Identity.
- Notification -> Reporting, Identity and Configuration.
- Identity -> Configuration only if audit/configuration is genuinely required.

## Earlier integration milestones

Phase 9 established reactive, signed Gateway-to-Identity session verification.
Phase 16 added the Identity-to-Configuration audit relationship. Phase 21R2
added Calculation-to-Reconciliation API 4.18; other caller-target provider
relationships remain pending approved contracts and runtime keys.

## Phase 7 discovery

Feign clients use Eureka service names and Spring Cloud LoadBalancer. Other
signed trusted-header and end-to-end provider behavior remains pending.
