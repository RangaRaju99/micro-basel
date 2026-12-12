# Trace ID Propagation

The single tracing convention is:

- HTTP header: `X-Correlation-Id`
- MDC key: `traceId`
- API response field: `traceId`

## Servlet services

The highest-priority `CorrelationIdFilter` validates or generates the trace ID, establishes MDC,
logs request start/completion and duration, sets the response header, and restores or clears MDC.

## API Gateway

The reactive filter validates or generates the trace ID, stores it in Reactor Context, adds it to
the downstream request, sets the response header, and logs completion asynchronously without
thread-local MDC leakage.

## Feign

Business service `FeignConfig` uses MDC `traceId`, removes duplicate correlation headers, and adds
the current trace ID to outgoing requests.

## Error responses

`ResponseUtil`, security handlers, and gateway error handling preserve the same trace ID in
`ApiResponse.traceId`. Invalid correlation IDs are replaced rather than trusted.
