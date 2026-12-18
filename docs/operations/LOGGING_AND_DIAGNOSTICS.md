# BaselTrack application logging

## Scope and design

All nine Spring Boot applications use their existing SLF4J/Logback stack: Eureka,
API Gateway, Identity, Configuration, Ingestion, Calculation, Reconciliation,
Reporting, and Notification. Lombok `@Slf4j` is available to application modules
and is used by application entry points, HTTP correlation filters, exception
handlers, and scheduled processing.

Each service writes to its console and one `stdout.log` file. Logback truncates
that file when the application starts, so it contains only the latest execution.
No rolling, dated, archived, or separate stderr files are created. In Compose,
the file is under the configured `LOG_DIR` inside that service's container;
Podman captures console output by service. The direct-JVM helper writes it to
`logs/<service>/stdout.log` in the workspace.

Use the public `Logs` action for bounded Podman output and `Diagnostics` for
recent warnings/errors, health status, ports, and network information.

The former `process.json` was launcher metadata (PID, port, health state, and log
paths) used by the direct-JVM restart helper to identify its process. It was
not required by Java, Spring Boot, or Compose. The helper now verifies the
service's listening port and Java command line directly, so no process
sidecar file is written.

The common console pattern includes a UTC timestamp, level, service, correlation
ID, authenticated employee/user ID when present, scheduled job ID when present,
thread, logger, and message. Exception logs retain their stack trace. Jenkins captures pipeline output;
Stage containers expose console output through Podman. No external logging
service is required.

Log levels remain `INFO` by default and can be overridden with `ROOT_LOG_LEVEL`,
`APP_LOG_LEVEL`, and `SPRING_LOG_LEVEL`. Avoid enabling DEBUG or TRACE globally in
production.

## HTTP correlation and identity context

The existing HTTP filters in the gateway and each servlet service validate
`X-Correlation-Id` against a bounded character set and length, generate a UUID
when it is absent, set it on the response, and clear/restore MDC context after
request completion. Requests with malformed supplied IDs are rejected with HTTP
400. Request logs include a sanitized route rather than query strings or full
resource paths. Health checks, Swagger, API docs, and favicon requests are omitted
from application request start/completion logs.

Servlet services add the employee/user ID to MDC only after validating the signed
internal request and constructing the trusted `GatewayPrincipal`. Both the ID and
correlation ID are restored or removed in `finally` blocks. The API Gateway uses
reactive context for the correlation ID; it does not depend on thread-local MDC
surviving reactive thread changes.

OpenFeign retains the existing trusted-header signing interceptor, including
correlation propagation, and uses a safe Feign capability to record destination,
HTTP method, sanitized path, status, duration, and correlation ID. It does not log
request/response bodies, authorization headers, tokens, secrets, or payloads.

## Exceptions and scheduled work

Global exception handlers log unexpected exceptions with their stack traces and
continue returning the existing API response without exposing exception details
to clients. Expected validation and business failures preserve their existing
status and response behavior.

The existing ingestion schedule runner, notification reminder job, audit outbox
dispatcher, and OTP rate-limit cleanup each set a generated job/correlation ID
and `SYSTEM` identity in MDC, log a bounded start/completion summary, report
unexpected job failures, and restore the prior MDC state in `finally`.

## Actuator and sensitive data

Existing Actuator dependencies and endpoint allowlists are retained. The exposed
endpoints remain `health`, `info`, and `metrics`; environment/configuration
endpoints and log-download endpoints are not exposed. Existing security rules
control details and access. No external logging or monitoring infrastructure is
required.

Never log passwords, OTPs, JWTs, refresh tokens, authorization headers, signing
keys, API keys, complete entities/DTOs, or confidential banking data. Prefer
parameterized messages and stable identifiers only when they are required for
diagnosis.

## Local and Jenkins configuration

The `.env.example` keeps logging at INFO and sets `LOG_DIR` to a writable
temporary container path. The Jenkins Stage Secret File is separate, and
container output is available through the scoped Podman operations.

## Verification

Correlation filter tests cover validated correlation propagation, response
headers, MDC visibility during servlet request processing, and cleanup. The
identity service's trusted-header filter tests cover authenticated principal
construction and are extended to verify employee MDC population and cleanup.
Service-specific Feign logging reuses the established safe call metadata format.
