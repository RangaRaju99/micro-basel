# BaselTrack module ownership

This matrix is the source of truth for module ownership. Ownership identifies
the responsible team; it does not assert who authored an individual class.

| Module | Project component | Module owner(s) |
| --- | --- | --- |
| Identity & Access Service | `identity-service` | Raju, Charan, Subiksha |
| Configuration & Audit Service | `configuration-service` | Lakshmi |
| Data Ingestion Service | `ingestion-service` | Bhavya, Yogapriya |
| Data Quality & Reconciliation Service | `reconciliation-service` | Yogapriya, Sathish |
| Basel IV Calculation Service | `calculation-service` | Naveen |
| Regulatory Reporting & Workflow Service | `reporting-service` | Sohail, Yuvan, Raju, Lakshmi |
| Query & Notification Service | `notification-service` | Gowtham, Sankarrao, Subiksha |

## Shared platform responsibilities

The Configuration & Audit Service owns the shared configuration and audit
capability. Each service team remains responsible for using that capability
correctly in its own endpoints, events, entities, and migrations. Shared
components are not evidence of individual authorship.

The API Gateway and Eureka Server are infrastructure components and do not
have owners assigned in the provided matrix. This documentation does not
assign them an owner.

JavaDoc uses `Module` and `Module Owner(s)` to make the mapping visible at the
type boundary. `@author` is omitted unless a source author is independently
known.
