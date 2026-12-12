# Gateway Authorization Matrix

The gateway uses permission-based deny-by-default authorization. `ROLE_ADMIN` is an explicit
administrative override; otherwise the current session's permission authorities must contain the
required operation permission. Unknown routes are denied. Public endpoints are limited to the five
documented authentication endpoints plus approved health/Swagger/CORS requests.
