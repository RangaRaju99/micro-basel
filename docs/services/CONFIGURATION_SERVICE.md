# Configuration & Audit Service

**Module owner:** Lakshmi.

The Configuration Service stores platform code masters, modules, system
configurations, configuration history, and audit trails in
`configuration_schema`.

**Responsibilities:**

- Provides managed configuration, lookup, and code-master operations.
- Records configuration history and exposes audit-trail queries.
- Supplies shared configuration and audit capabilities used across the
  platform.
- Applies authentication and authorization to its public and trusted internal
  endpoints.

The service owns the shared audit capability; each consuming microservice
remains responsible for its own audit integration and data changes. See the
[ownership matrix](../project/TEAM_OWNERSHIP.md) and
[database guide](../database/DATABASE_SETUP.md).
