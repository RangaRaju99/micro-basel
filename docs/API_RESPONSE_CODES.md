# API Response Codes

## Common codes

| Code | HTTP status | Meaning |
|---|---:|---|
| `OPERATION_COMPLETED` | 200/201 | Generic operation completed during the current baseline |
| `RESOURCE_NOT_FOUND` | 404 | Resource was not found |
| `VALIDATION_FAILED` | 400 | Request body validation failed |
| `AUTHENTICATION_REQUIRED` | 401 | Authentication is missing or invalid |
| `ACCESS_DENIED` | 403 | Authenticated caller lacks permission |
| `INVALID_REQUEST` | 400 | Gateway request is malformed |
| `ROUTE_NOT_FOUND` | 404 | Gateway route does not exist |
| `DOWNSTREAM_SERVICE_ERROR` | 502 | Downstream service is unavailable |
| `DOWNSTREAM_TIMEOUT` | 504 | Downstream service timed out |
| `INTERNAL_SERVER_ERROR` | 500 | Unexpected server failure |
| `DUPLICATE_RESOURCE` | 409 | Resource already exists |
| `INVALID_STATE` | 409 | Operation is not valid in the current state |
| `DATA_CONFLICT` | 409 | Persisted data conflicts with the request |
| `BANK_ACCESS_DENIED` | 403 | Caller cannot access the requested bank |
| `METHOD_VALIDATION_FAILED` | 400 | Method parameter validation failed |
| `CONSTRAINT_VIOLATION` | 400 | Constraint validation failed |
| `FILE_VALIDATION_FAILED` | 400 | Uploaded file failed validation |
| `FILE_SIZE_EXCEEDED` | 413 | Uploaded file exceeded the size limit |
| `CALCULATION_INPUT_INVALID` | 400 | Calculation input is invalid |
| `CALCULATION_DEPENDENCY_UNAVAILABLE` | 503 | Required calculation dependency is unavailable |
| `RECONCILIATION_FAILED` | 422 | Reconciliation processing failed |
| `REPORT_GENERATION_FAILED` | 422 | Report generation failed |

Service-specific business codes will be added when each domain API is implemented. The generic
`OPERATION_COMPLETED` code does not represent completion of the 242 business workflows.
