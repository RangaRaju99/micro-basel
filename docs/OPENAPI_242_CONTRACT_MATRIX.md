# OpenAPI 242 Contract Matrix

OpenAPI is now enabled for all seven servlet business services and centralized through the API Gateway.

| Service | Expected business operations | Controller mapped | OpenAPI configured | Gateway routed | Contract/runtime status |
|---|---:|---:|---:|---:|---|
| Identity | 35 | 35 | Yes | Yes | Controller/DTO/schema partial verification |
| Configuration | 30 | 30 | Yes | Yes | Controller/DTO/schema partial verification |
| Ingestion | 35 | 35 | Yes | Yes | Controller/DTO/schema partial verification |
| Reconciliation | 38 | 38 | Yes | Yes | Controller/DTO/schema partial verification |
| Calculation | 31 | 31 | Yes | Yes | Controller/DTO/schema partial verification |
| Reporting | 41 | 41 | Yes | Yes | Controller/DTO/schema partial verification |
| Notification | 32 | 32 | Yes | Yes | 32 route positions; attachment/external delivery blocked |
| Total | 242 | 242 | 7 services | 7 services | Not all operationally verified |

Internal Identity session validation and Configuration audit receipt are hidden from public OpenAPI.
