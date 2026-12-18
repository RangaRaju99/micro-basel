# Basel IV Calculation Service

**Module owner:** Naveen.

The Calculation Service executes Basel IV calculation workflows and stores
calculation batches, results, and history in `calculation_schema`.

**Responsibilities:**

- Processes calculation requests using configured BaselTrack inputs.
- Tracks calculation batches and their lifecycle.
- Persists calculation results and history for downstream reconciliation and
  reporting.
- Applies service-level authorization to trusted internal requests.

See the [ownership matrix](../project/TEAM_OWNERSHIP.md) and
[database guide](../database/DATABASE_SETUP.md).
