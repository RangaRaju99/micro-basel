# API Response Standard

Every business service and API Gateway-generated error uses `com.baseltrack.response.ApiResponse<T>`.

## Fields

| Field | Type | Meaning |
|---|---|---|
| `success` | boolean | Operation outcome |
| `message` | string | Safe human-readable result |
| `code` | string | Stable application code |
| `data` | generic | Business payload or `null` |
| `errors` | map | Field errors or `null` |
| `status` | integer | HTTP status |
| `path` | string | Public request path |
| `method` | string | HTTP method |
| `traceId` | string | `X-Correlation-Id` / MDC `traceId` |
| `timestamp` | ISO-8601 Instant | UTC response time |

## Success

```json
{
  "success": true,
  "message": "Resource retrieved",
  "code": "OPERATION_COMPLETED",
  "data": {},
  "errors": null,
  "status": 200,
  "path": "/api/resources",
  "method": "GET",
  "traceId": "req-123",
  "timestamp": "2026-12-11T16:30:00Z"
}
```

## Failure

Failure responses use `success=false`, `data=null`, matching HTTP/status fields, and no internal
exception details. Validation responses set `errors` to a deterministic field-to-message map.

## Native responses

HTTP 204, binary downloads, Swagger/OpenAPI, Actuator, and Eureka responses remain unwrapped.

## Gateway and Feign

Gateway-generated errors use the same envelope. Existing downstream envelopes are forwarded without
additional wrapping. Feign clients must continue to deserialize typed `ApiResponse<T>` values.
