# Test Defect Remediation Report

## Defects corrected

- Reconciliation `/api/approval-cases/{approvalId}/approve` and `/reject` routes were entering the create-approval branch. Decision handling now runs before creation.
- A calculation test signature defect was corrected.
- The reconciliation approval test now supplies the required context.

## Remediation remains

- Many controller/service implementations still lack direct behavioral tests.
- MockMvc and WebTestClient coverage is sparse.
- Database repository integration tests remain blocked by live PostgreSQL availability.
- Local HTTP, Eureka, Feign, replay, outbox and distributed runtime tests remain unexecuted.
- No fabricated fallback or business result was used to inflate coverage.
