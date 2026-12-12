# Exception Handling Standard

All business services use `@RestControllerAdvice` and the shared local `ResponseUtil`. API Gateway
uses reactive `ErrorWebExceptionHandler`, `ServerAuthenticationEntryPoint`, and
`ServerAccessDeniedHandler`.

## Exception hierarchy

- `ResourceNotFoundException`
- `DuplicateResourceException`
- `InvalidRequestException`
- `InvalidStateException`
- `DataConflictException`
- `DownstreamServiceException`
- `BankAccessDeniedException`
- File exceptions in ingestion, reporting, and notification services.
- Calculation exceptions in calculation service.
- `ReconciliationException` in reconciliation service.
- Report/workflow exceptions in reporting service.
- Query-state exception in notification service.

## Response behavior

Handlers return `ApiResponse<Void>` with `success=false`, `data=null`, matching HTTP/status values,
safe messages, exact field errors where applicable, and request trace context. Unexpected
exceptions are logged by the application later in Phase 6 but never expose internals to clients.

## Security and database failures

Authentication errors use 401, access denial uses 403, database integrity conflicts use 409,
optimistic locking uses 409, and database availability failures use 503. Servlet security handlers
serialize the same envelope and use `Cache-Control: no-store`.

## Feign failures

Feign error decoders translate 404, 409, and 5xx responses to safe `DownstreamServiceException`
instances. No downstream body or sensitive detail is exposed.
