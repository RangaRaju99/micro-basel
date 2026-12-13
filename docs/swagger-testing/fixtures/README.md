# Swagger test fixtures

These are shapes only. They contain no real passwords, tokens, employee data or business values.
Replace placeholders only in the private Swagger UI or an approved local test runner; never commit
real values.

- `login-request.example.json`: login body; use a privately supplied development password.
- `refresh-token.example.json`: refresh body placeholder.
- `logout-request.example.json`: use a session ID returned by the authorized session-list API.
- `structural-only-smoke.csv`: generic synthetic CSV for parser-shape checks only. It is not a
  Basel IV submission, approved feed layout, or malware-cleared file.

No real Basel IV, reconciliation, calculation, report, or notification fixtures are supplied
because approved business source data and schemas are unavailable.

