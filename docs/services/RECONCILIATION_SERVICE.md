# Data Quality & Reconciliation Service

**Module owners:** Yogapriya, Sathish.

The Reconciliation Service compares submitted and calculated data, tracks
variances and exceptions, and manages investigation and approval records in
`reconciliation_schema`.

**Responsibilities:**

- Runs reconciliation and variance-analysis operations.
- Tracks exceptions, investigation progress, and approvals.
- Preserves audit and concurrency information for reconciliation changes.
- Applies service-level authorization to trusted internal requests.

See the [ownership matrix](../project/TEAM_OWNERSHIP.md) and
[database guide](../database/DATABASE_SETUP.md).
