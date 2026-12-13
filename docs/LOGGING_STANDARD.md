# Logging Standard

All nine services use SLF4J with Spring Boot's Logback implementation. Local runs write to
console and to a service-specific rolling application log. The `container` Spring profile writes
only to standard output so Podman can collect and rotate logs.

## Pattern

```text
UTC timestamp | level | application | traceId | thread | logger | message
```

The trace ID is sourced from MDC key `traceId`. The default log directory is `./logs`, and the
active file is `./logs/<application>/application.log` outside containers.

Gateway and servlet correlation filters log request completion once, including method, sanitized
path, status, duration, and trace ID. Feign request/response logging is implemented through a
safe client capability because Feign's built-in logger is disabled. It records caller, target,
method, normalized route, HTTP status, duration, and trace ID; it does not log query strings,
headers, request/response bodies, or identifier-like path segments. Resilience retries and circuit
breaker state transitions use structured event logs.

## Rolling policy

- Maximum file size: `LOG_MAX_FILE_SIZE`, default `10MB`
- Retention: `LOG_MAX_HISTORY`, default `30`
- Total archive cap: `LOG_TOTAL_SIZE_CAP`, default `500MB`
- Archived files use gzip compression.

## Levels

- `TRACE`: detailed diagnostics only.
- `DEBUG`: request and internal operation flow.
- `INFO`: application startup and important completed operations.
- `WARN`: recoverable failures and security anomalies.
- `ERROR`: unexpected failures with a sanitized diagnostic.

## Sensitive data

Passwords, tokens, signing secrets, signatures, database credentials, complete request/response
bodies, confidential financial records, and uploaded document contents must not be logged.
Do not enable Feign `FULL` logging or add raw exception messages from remote services.

## Troubleshooting

```powershell
Get-ChildItem .\logs -Recurse -Filter *.log |
    Select-String -SimpleMatch "req-a81f29"

Get-Content .\logs\identity-service\application.log -Tail 50 -Wait
```
