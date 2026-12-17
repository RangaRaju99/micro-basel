# Swagger login, OTP, and password recovery

This sequence is the same for local and remote-database runs when the Java
services are running on this computer. Use the Gateway Swagger UI:

<http://localhost:8080/swagger-ui/index.html>

For applications deployed elsewhere, substitute the approved Gateway base URL.
Select **identity-service** in Swagger. Supply a unique `X-Correlation-Id` on
each request. Do not send internal identity headers or put credentials/tokens
in URLs, logs, screenshots, or source files.

## A. Password login and authorize Swagger

Use an employee account that exists in the selected database:

**POST** `/api/auth/login`

```json
{
  "username": "EMP1001",
  "password": "<the approved employee password>"
}
```

For the optional development fixture, the password is the private
`DEFAULT_EMPLOYEE_PASSWORD` configured during provisioning. Use the actual
authorized username/password otherwise.

On success, copy `data.accessToken` from the response, click Swagger's
**Authorize**, and paste the raw token (without quotes or a `Bearer ` prefix).
Swagger adds the bearer header to protected calls. Never use a token copied
from an old session or shared in chat.

## B. Administrator issues one-time codes

This requires an authenticated administrator with
`USER_ACCESS_CODE_MANAGE`. The approved development fixture grants it to
`Super Admin`; a real account must have the permission assigned.

**POST** `/api/auth/admin/otp/generate`

Example: issue up to 100 login codes to one employee:

```json
{
  "employeeId": "EMP1002",
  "purpose": "LOGIN",
  "count": 100,
  "revokePreviousUnused": false
}
```

To issue reset codes, use `"purpose": "PASSWORD_RESET"`. Generate each
employee's batch separately, replacing `employeeId`. The maximum is 100 active,
unused codes per employee and purpose. Set `revokePreviousUnused` to `true`
only when you intend to invalidate that employee's earlier unused codes.

The response contains the plaintext codes **once**. Send them to the employee
only through an approved private channel; do not save or log the response.
Database storage contains hashes, not plaintext codes.

Optional status check (metadata/counts only; it never returns codes):

**GET** `/api/auth/admin/otp/status/EMP1002?purpose=LOGIN`

For cancellation, use **POST** `/api/auth/admin/otp/revoke`:

```json
{
  "employeeId": "EMP1002",
  "purpose": "LOGIN"
}
```

Both require the same administrator permission and bearer token.

## C. Employee login with an OTP

Use an unused, unexpired `LOGIN` code delivered to that employee:

**POST** `/api/auth/login/otp`

```json
{
  "employeeId": "EMP1002",
  "otp": "<the LOGIN code received securely>"
}
```

This is a public authentication endpoint: do not attach an administrator
bearer token. A successful response contains access and refresh tokens. The
LOGIN code is single-use.

## D. Forgot password and reset with a pre-issued code

Forgot-password does **not** create or send a code. The employee must already
have an unused `PASSWORD_RESET` code from an administrator (Section B). The
forgot endpoint is an unauthenticated instruction/response:

**POST** `/api/auth/forgot-password`

```json
{
  "employeeId": "EMP1002"
}
```

Then verify the code:

**POST** `/api/auth/forgot-password/verify`

```json
{
  "employeeId": "EMP1002",
  "otp": "<the PASSWORD_RESET code received securely>"
}
```

The verification response returns `data.authorizationToken`. Treat it as a
secret; it is a short-lived, single-use password-reset authorization—not a
login token. Optionally validate it with **POST**
`/api/auth/reset-password/validate`:

```json
{
  "token": "<authorizationToken from OTP verification>"
}
```

Complete the reset with **POST** `/api/auth/reset-password`:

```json
{
  "token": "<authorizationToken from OTP verification>",
  "newPassword": "<a new password that satisfies the current policy>",
  "confirmPassword": "<the same new password>"
}
```

After success, log in normally with the new password. The reset code and
authorization token cannot be reused. Password policy and any configured
account/session rules still apply. If the employee has no reset OTP, the
employee must contact an administrator through the approved identity-check
process; do not try the OTP verification endpoint with an unissued code.

## Common errors and setup checks

- `401 INVALID_CREDENTIALS`: check the employee ID and credential/code type,
  confirm the code was issued for that employee and purpose, and ensure it is
  unused and unexpired. Errors intentionally avoid revealing whether an
  employee exists.
- `403 ACCESS_DENIED`: authenticate as an admin with
  `USER_ACCESS_CODE_MANAGE`; check the role permission was seeded/migrated.
- `500` from OTP status: confirm the service is running the current Identity
  build and check its server trace/logs without sharing tokens or secrets.
- `400 INVALID_RESET_TOKEN`: submit the `authorizationToken` returned by
  password-reset OTP verification—not the OTP itself or a login token.
- Never call database initialization to fix an API/RBAC issue. For an older
  database, apply only the missing reviewed Identity migration once and verify
  it before restarting Identity.
